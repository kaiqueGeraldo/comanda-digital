"""One finite PostgreSQL 17 backup, or offline preparation for a separate restore."""
import base64
import hashlib
import http.client
import json
import os
import re
import subprocess
import sys
import tempfile
import time
import uuid
from contextlib import closing
from contextvars import ContextVar
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import unquote, urlsplit

import boto3
import psycopg
from botocore.config import Config
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey, Ed25519PublicKey


FILES = ("database.dump", "manifest.json")
stage = ContextVar("stage", default="config")
MAX_BYTES = 5_000_000_000  # Single PUT only
MONITOR = r"https://hc-ping\.com/([0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12})/?"
RUN_ID = r"[0-9]{8}T[0-9]{6}Z-[0-9a-f]{32}"


def check(condition):
    if not condition:
        raise ValueError("validation")


def required(name, pattern=None):
    value = os.environ.get(name, "")
    check(value.strip() and not any(c in value for c in "\r\n\0"))
    if pattern:
        check(re.fullmatch(pattern, value))
    return value


def now():
    return datetime.now(timezone.utc)


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def storage():
    endpoint = required("R2_ENDPOINT", r"https://[0-9a-f]{32}(?:\.(?:eu|fedramp))?\.r2\.cloudflarestorage\.com/?")
    return boto3.client(
        "s3", endpoint_url=endpoint, region_name="auto",
        aws_access_key_id=required("R2_ACCESS_KEY_ID"),
        aws_secret_access_key=required("R2_SECRET_ACCESS_KEY"),
        aws_session_token=required("R2_SESSION_TOKEN") if os.environ.get("R2_SESSION_TOKEN") else None,
        config=Config(signature_version="s3v4", s3={"addressing_style": "path"},
                      connect_timeout=10, read_timeout=60, retries={"max_attempts": 3},
                      request_checksum_calculation="when_required",
                      response_checksum_validation="when_required"))


def database(work):
    db = urlsplit(required("DATABASE_URL"))
    check(db.scheme in ("postgres", "postgresql") and not db.query and not db.fragment)
    host = required("BACKUP_DB_HOST", r"[a-z0-9][a-z0-9-]*\.railway\.internal")
    name = required("BACKUP_DB_NAME", r"[a-zA-Z_][a-zA-Z_0-9]*")
    check(db.hostname == host and db.path == "/" + name)
    user = unquote(db.username or "")
    password = unquote(db.password or "")
    check(re.fullmatch(r"[a-zA-Z_][a-zA-Z_0-9]*", user))
    check(password and not any(c in password for c in "\r\n\0"))
    port = db.port or 5432
    ca = work / "ca.pem"
    ca.write_bytes(base64.b64decode(required("BACKUP_CA_BASE64"), validate=True))
    auth = work / "pgpass"
    escaped = password.replace("\\", "\\\\").replace(":", "\\:")
    auth.write_text(f"{host}:{port}:{name}:{user}:{escaped}\n")
    auth.chmod(0o600)
    return dict(host=host, port=port, dbname=name, user=user, passfile=str(auth),
                sslmode="verify-full", sslrootcert=str(ca), gssencmode="disable",
                keepalives=1, keepalives_idle=30, keepalives_interval=10, keepalives_count=3,
                connect_timeout=15, application_name="comanda-backup")


def run(args, work, secret=None, **extra):
    env = dict(PATH=os.environ["PATH"], HOME=str(work), LANG="C.UTF-8",
               POWERSHELL_TELEMETRY_OPTOUT="1", **extra)
    subprocess.run(args, input=secret, env=env, check=True, timeout=1800,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)


def capture(conn, db, work, environment, build):
    with conn.transaction():
        conn.execute("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ READ ONLY")
        t0 = now()
        snapshot = conn.execute("SELECT pg_export_snapshot()").fetchone()[0]
        run(["pwsh", "-NonInteractive", "-NoProfile", "-File", "/opt/backup/backup-banco.ps1",
             "-Native", "-Server", db["host"], "-Port", str(db["port"]), "-User", db["user"],
             "-Database", db["dbname"], "-EnvironmentName", environment, "-Build", build,
             "-PassFile", db["passfile"], "-Directory", str(work / "plain"),
             "-Snapshot", snapshot, "-SnapshotUtc", t0.astimezone(timezone.utc).isoformat()],
            work, CD_BACKUP_CA=db["sslrootcert"])
    Path(db["passfile"]).unlink()


def crypt(work, source, dest, password, decrypt=False):
    args = ["gpg", "--batch", "--pinentry-mode", "loopback", "--no-symkey-cache",
            "--passphrase-fd", "0", "--output", str(dest)]
    if decrypt:
        args += ["--decrypt"]
    else:
        args += ["--cipher-algo", "AES256", "--s2k-mode", "3", "--s2k-count", "65011712",
                 "--s2k-digest-algo", "SHA512", "--compress-algo", "none", "--symmetric"]
    run(args + [str(source)], work, password, GNUPGHOME=str(work))


def download(client, bucket, key, path, limit):
    response = client.get_object(Bucket=bucket, Key=key)
    with closing(response["Body"]) as body, path.open("xb") as output:
        check(0 < response["ContentLength"] <= limit)
        for chunk in body.iter_chunks(chunk_size=1024 * 1024):
            output.write(chunk)
        check(output.tell() == response["ContentLength"])


def verify(client, bucket, prefix, work, password, hashes):
    plain = work / "verified"
    plain.mkdir()
    for name in FILES:
        stage.set("download")
        encrypted = work / (name + ".gpg")
        download(client, bucket, prefix + encrypted.name, encrypted,
                 MAX_BYTES if name == "database.dump" else 65536)
        check(digest(encrypted) == hashes[name])
        stage.set("decrypt")
        crypt(work, encrypted, plain / name, password, decrypt=True)
        encrypted.unlink()
    stage.set("verify")
    manifest = json.loads((plain / "manifest.json").read_text(encoding="utf-8-sig"))
    dump = plain / "database.dump"
    check(manifest["format"] == 1 and manifest["environment"] == prefix.split("/")[0])
    # Format 1 uses PowerShell Get-FileHash's uppercase hex representation.
    check(manifest["bytes"] == dump.stat().st_size and manifest["sha256"] == digest(dump).upper())
    run(["pg_restore", "--exit-on-error", "--no-owner", "--no-privileges",
         "--file=/dev/null", str(dump)], work)
    return manifest


def publish(client, bucket, prefix, work, password, signer, conn):
    original = json.loads((work / "plain/manifest.json").read_text(encoding="utf-8-sig"))
    hashes = {}
    for name in FILES:
        stage.set("encrypt")
        plain = work / "plain" / name
        encrypted = work / (name + ".gpg")
        crypt(work, plain, encrypted, password)
        check(0 < encrypted.stat().st_size <= MAX_BYTES)
        hashes[name] = digest(encrypted)
        plain.unlink()
        stage.set("upload")
        with encrypted.open("rb") as body:
            client.put_object(Bucket=bucket, Key=prefix + encrypted.name, Body=body, IfNoneMatch="*")
        encrypted.unlink()
    restored = verify(client, bucket, prefix, work, password, hashes)
    check(restored == original)
    stage.set("receipt")
    # A lost session means we no longer hold the advisory lock.
    check(conn.execute("SELECT NOT pg_is_in_recovery()").fetchone()[0])
    record = dict(format=1, prefix=prefix, hashes=hashes, snapshot=original["snapshotUtc"],
                  verified=now().isoformat())
    payload = json.dumps(record, sort_keys=True).encode()
    receipt = signer.sign(payload) + payload
    client.put_object(Bucket=bucket, Key=prefix + "receipt.sig", Body=receipt, IfNoneMatch="*")
    path = work / "receipt"
    download(client, bucket, prefix + "receipt.sig", path, 8192)
    check(path.read_bytes() == receipt)
    return original


def recover(client, bucket, prefix, work, password, public, output):
    check(not output.exists() and not output.is_symlink())
    path = work / "receipt"
    download(client, bucket, prefix + "receipt.sig", path, 8192)
    data = path.read_bytes()
    public.verify(data[:64], data[64:])
    record = json.loads(data[64:])
    check(record["format"] == 1 and record["prefix"] == prefix)
    manifest = verify(client, bucket, prefix, work, password, record["hashes"])
    check(record["snapshot"] == manifest["snapshotUtc"])
    (work / "verified").rename(output)


def execute(args):
    check(not any(name in os.environ for name in ("JWT_SECRET", "ADMIN_EMAIL", "ADMIN_PASSWORD")))
    environment = required("BACKUP_ENVIRONMENT", "staging|production")
    bucket = required("R2_BUCKET_NAME")
    check(bucket == "comanda-digital-backups-" + environment)
    password = required("BACKUP_ENCRYPTION_PASSPHRASE").encode()
    check(len(password) >= 32)
    client = storage()
    public = Ed25519PublicKey.from_public_bytes(
        base64.b64decode(required("BACKUP_VERIFY_KEY"), validate=True))
    if args:
        check(len(args) == 3 and args[0] == "fetch" and re.fullmatch(RUN_ID, args[1]))
        output = Path(args[2]).absolute()
        stage.set("fetch")
        with tempfile.TemporaryDirectory(dir=output.parent) as tmp:
            recover(client, bucket, environment + "/" + args[1] + "/", Path(tmp),
                    password, public, output)
        print("fetch_ok")
        return

    signer = Ed25519PrivateKey.from_private_bytes(
        base64.b64decode(required("BACKUP_SIGNING_KEY"), validate=True))
    check(signer.public_key().public_bytes_raw() == public.public_bytes_raw())
    build = required("BACKUP_BUILD", "[0-9a-f]{40}")
    run_id = now().strftime("%Y%m%dT%H%M%SZ-") + uuid.uuid4().hex
    started = time.monotonic()
    with tempfile.TemporaryDirectory() as tmp:
        work = Path(tmp)
        db = database(work)
        stage.set("connect")
        with psycopg.connect(**db, autocommit=True) as conn:
            stage.set("lock")
            valid, locked = conn.execute("""
                SELECT NOT pg_is_in_recovery() AND current_database() = %s
                       AND current_setting('server_version_num')::int BETWEEN 170000 AND 179999
                       AND NOT (SELECT rolsuper FROM pg_roles WHERE rolname=current_user),
                       pg_try_advisory_lock(10010717::bigint)
            """, (db["dbname"],)).fetchone()
            check(valid and locked)
            stage.set("capture")
            capture(conn, db, work, environment, build)
            stage.set("publish")
            result = publish(client, bucket, environment + "/" + run_id + "/", work, password, signer, conn)
    print(f"backup_ok id={run_id} bytes={result['bytes']} snapshot={result['snapshotUtc']} "
          f"seconds={time.monotonic()-started:.2f}")


def notify(target, failed):
    path = "/" + re.fullmatch(MONITOR, target)[1] + ("/fail" if failed else "")
    for delay in (0, 2, 5):
        time.sleep(delay)
        connection = http.client.HTTPSConnection("hc-ping.com", timeout=6)
        try:
            connection.request("POST", path, body=b"")
            if connection.getresponse().status == 200:
                return True
        except (OSError, http.client.HTTPException):
            pass
        finally:
            connection.close()
    return False


def main(args):
    stage.set("config")
    os.umask(0o077)
    target = None
    failed = False
    try:
        if not args:
            target = required("HEALTHCHECKS_URL", MONITOR)
        execute(args)
    except Exception as exc:
        failed = True
        print(f"backup_error stage={stage.get()} type={type(exc).__name__}", file=sys.stderr)
    if target and not notify(target, failed):
        print("monitor_error", file=sys.stderr)
        return 1
    return int(failed)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
