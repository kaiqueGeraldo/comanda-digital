"""Only injected by the disposable DR lab. Never part of the service image."""
import base64
import os
import sys
import tempfile
import time
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, "/opt/backup")
import backup as app


def encode(value):
    return base64.b64encode(value).decode()


def test():
    assert os.getuid() == 10001
    os.umask(0o077)
    env = os.environ
    signer = app.Ed25519PrivateKey.generate()
    bucket = "comanda-digital-backups-staging"
    env.update(BACKUP_ENVIRONMENT="staging", R2_BUCKET_NAME=bucket,
               R2_ACCESS_KEY_ID="synthetic", R2_SECRET_ACCESS_KEY="synthetic",
               BACKUP_SIGNING_KEY=encode(signer.private_bytes_raw()),
               BACKUP_VERIFY_KEY=encode(signer.public_key().public_bytes_raw()),
               BACKUP_ENCRYPTION_PASSPHRASE=encode(os.urandom(32)),
               HEALTHCHECKS_URL="https://hc-ping.com/" + str(app.uuid.uuid4()),
               BACKUP_DB_HOST="db.railway.internal", BACKUP_DB_NAME="comanda",
               R2_ENDPOINT="https://" + "a"*32 + ".r2.cloudflarestorage.com")
    real = app.boto3.client

    def local(service, **kwargs):
        kwargs["endpoint_url"] = "http://storage:5000"
        kwargs["region_name"] = "us-east-1"
        return real(service, **kwargs)

    with patch.object(app.boto3, "client", local), patch.object(app, "notify", return_value=True) as monitor:
        s3 = app.storage()
        for attempt in range(30):
            try:
                s3.create_bucket(Bucket=bucket)
                break
            except Exception:
                if attempt == 29:
                    raise
                time.sleep(1)
        with patch.dict(env, R2_ENDPOINT="http://storage:5000"):
            assert app.main([]) == 1
            monitor.assert_called_with(env["HEALTHCHECKS_URL"], True)
        with patch.dict(env, BACKUP_CA_BASE64=encode(b"wrong ca")):
            assert app.main([]) == 1
        with tempfile.TemporaryDirectory() as tmp:
            with app.psycopg.connect(**app.database(Path(tmp)), autocommit=True) as conn:
                conn.execute("SELECT pg_advisory_lock(10010717::bigint)")
                assert app.main([]) == 1
        assert s3.list_objects_v2(Bucket=bucket)["KeyCount"] == 0
        with patch.object(app, "storage", return_value=s3), \
                patch.object(s3, "put_object", side_effect=OSError) as upload:
            assert app.main([]) == 1
            upload.assert_called_once()
        print("config, TLS, lock and upload failures rejected")
        for _ in range(2):
            assert app.main([]) == 0
            monitor.assert_called_with(env["HEALTHCHECKS_URL"], False)
        keys = [o["Key"] for o in s3.list_objects_v2(Bucket=bucket)["Contents"]]
        assert len(keys) == 6
        runs = sorted({key.split("/")[1] for key in keys})
        assert len(runs) == 2
        del env["DATABASE_URL"], env["BACKUP_SIGNING_KEY"]
        args = ["fetch", runs[1], "/tmp/recovered"]
        with patch.dict(env, BACKUP_VERIFY_KEY=encode(os.urandom(32))):
            assert app.main(args) == 1
        with patch.dict(env, BACKUP_ENCRYPTION_PASSPHRASE=encode(os.urandom(32))):
            assert app.main(args) == 1
        for name in ("manifest.json.gpg", "receipt.sig"):
            first, second = ["staging/" + item + "/" + name for item in runs]
            saved = s3.get_object(Bucket=bucket, Key=second)["Body"].read()
            other = s3.get_object(Bucket=bucket, Key=first)["Body"].read()
            s3.put_object(Bucket=bucket, Key=second, Body=other)
            assert app.main(args) == 1
            s3.put_object(Bucket=bucket, Key=second, Body=saved)
        key = "staging/" + runs[1] + "/database.dump.gpg"
        data = bytearray(s3.get_object(Bucket=bucket, Key=key)["Body"].read())
        data[100] ^= 1
        s3.put_object(Bucket=bucket, Key=key, Body=bytes(data))
        assert app.main(args) == 1
        assert not Path(args[2]).exists()
        args[1] = runs[0]
        assert app.main(args) == 0
        assert app.main(args) == 1
        print("invalid signature, wrong passphrase, corruption and overwrite rejected")


test()
