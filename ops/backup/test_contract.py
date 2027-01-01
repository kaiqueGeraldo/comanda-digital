"""Offline contract checks, executed in the built image without a network."""
import os
import sys
import tempfile
import tomllib
import unittest
from io import StringIO
from pathlib import Path
from unittest.mock import MagicMock, patch
from uuid import uuid4

sys.path.insert(0, "/opt/backup")
import backup


class Contract(unittest.TestCase):
    def test_capture_uses_local_time_before_export(self):
        events = []
        local_time = backup.now()
        conn = MagicMock()

        def execute(sql):
            events.append(sql)
            cursor = MagicMock()
            cursor.fetchone.return_value = ("0001-0002-1",)
            return cursor

        conn.execute.side_effect = execute
        with tempfile.TemporaryDirectory() as tmp, patch.object(backup, "run") as run, \
                patch.object(backup, "now", side_effect=lambda: events.append("clock") or local_time):
            auth = Path(tmp) / "pass"
            auth.touch()
            db = dict(host="db", port=5432, dbname="comanda", user="reader",
                      passfile=str(auth), sslrootcert="ca.pem")
            backup.capture(conn, db, Path(tmp), "staging", "0"*40)
            self.assertEqual(events[-2:], ["clock", "SELECT pg_export_snapshot()"])
            args = run.call_args.args[0]
            self.assertEqual(args[args.index("-SnapshotUtc")+1], local_time.isoformat())
            self.assertFalse(auth.exists())

    def test_forbidden_application_secrets(self):
        for name in ("JWT_SECRET", "ADMIN_EMAIL", "ADMIN_PASSWORD"):
            with self.subTest(name=name), patch.dict(os.environ, {name: ""}, clear=True), \
                    patch.object(backup, "required") as required:
                with self.assertRaises(ValueError):
                    backup.execute([])
                required.assert_not_called()

    def test_token_and_safe_error(self):
        with patch.dict(os.environ, R2_SESSION_TOKEN="", R2_ACCESS_KEY_ID="synthetic",
                        R2_SECRET_ACCESS_KEY="synthetic",
                        R2_ENDPOINT="https://" + "a"*32 + ".r2.cloudflarestorage.com"), \
                patch.object(backup.boto3, "client") as client:
            backup.storage()
            self.assertIsNone(client.call_args.kwargs["aws_session_token"])
            for value in ("bad\nvalue", "bad\rvalue"):
                os.environ["R2_SESSION_TOKEN"] = value
                with self.assertRaises(ValueError):
                    backup.storage()
        with patch.object(backup, "execute", side_effect=ValueError("sensitive")), \
                patch("sys.stderr", new_callable=StringIO) as err:
            self.assertEqual(backup.main(["fetch"]), 1)
            self.assertEqual(err.getvalue(), "backup_error stage=config type=ValueError\n")

    def test_schedule(self):
        with open("/config.toml", "rb") as file:
            service = tomllib.load(file)
        self.assertEqual(service["deploy"]["cronSchedule"], "0 * * * *")
        self.assertEqual(service["deploy"]["restartPolicyType"], "NEVER")
        self.assertEqual(service["build"]["dockerfilePath"], "ops/backup/Dockerfile")

    def test_monitor(self):
        identifier = str(uuid4())
        target = "https://hc-ping.com/" + identifier
        with patch.object(backup.http.client, "HTTPSConnection") as connection, \
                patch.object(backup.time, "sleep"):
            request = connection.return_value.request
            response = connection.return_value.getresponse.return_value
            response.status = 200
            for failed in (True, False):
                self.assertTrue(backup.notify(target, failed))
                path = "/" + identifier + ("/fail" if failed else "")
                request.assert_called_with("POST", path, body=b"")
            response.status = 302
            self.assertFalse(backup.notify(target, False))
            self.assertEqual(request.call_count, 5)
            for call in connection.call_args_list:
                self.assertEqual(call.args, ("hc-ping.com",))

    def test_delivery_failure(self):
        with patch.dict(os.environ, HEALTHCHECKS_URL="https://hc-ping.com/" + str(uuid4())), \
                patch.object(backup, "execute") as execute, \
                patch.object(backup, "notify", return_value=False):
            self.assertEqual(backup.main([]), 1)
            execute.assert_called_once_with([])

    def test_identity(self):
        with tempfile.TemporaryDirectory() as work, patch.dict(
                os.environ, BACKUP_DB_NAME="comanda", BACKUP_DB_HOST="db.railway.internal",
                BACKUP_CA_BASE64="YWJj"):
            for destination in ("db.example.org/comanda", "other.railway.internal/comanda",
                                "db.railway.internal/other", "db.railway.internal/comanda?sslmode=disable"):
                os.environ["DATABASE_URL"] = "postgresql://reader:synthetic@" + destination
                with self.assertRaises(ValueError):
                    backup.database(Path(work))
            self.assertEqual(list(Path(work).iterdir()), [])


unittest.main()
