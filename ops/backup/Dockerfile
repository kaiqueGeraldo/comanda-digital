FROM debian:trixie-slim AS shell
ARG TARGETARCH
RUN apt-get update && apt-get install -y --no-install-recommends ca-certificates curl
RUN set -eu; case "$TARGETARCH" in \
    amd64) arch=x64; hash=a65a8c81e51dbc4d4f492c737b0a0c635444107748bfb470b04819932dde79eb ;; \
    arm64) arch=arm64; hash=e406d329edfec0a7c14b97acfce69c58365a4c709c8b682f1b4f71c0988d8ea1 ;; \
    *) exit 1 ;; esac; \
    curl -fsSL --retry 3 "https://github.com/PowerShell/PowerShell/releases/download/v7.7.1/powershell-7.7.1-linux-$arch.tar.gz" -o /tmp/pwsh.tar.gz; \
    echo "$hash  /tmp/pwsh.tar.gz" | sha256sum -c -; \
    mkdir -p /opt/microsoft/powershell/7; \
    tar xzf /tmp/pwsh.tar.gz -C /opt/microsoft/powershell/7; \
    chmod +x /opt/microsoft/powershell/7/pwsh
FROM debian:trixie-slim
RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates libicu76 openssl postgresql-client-17 python3-boto3 python3-psycopg \
    python3-cryptography gpg gpg-agent && rm -rf /var/lib/apt/lists/*
COPY --from=shell /opt/microsoft/powershell/7 /opt/microsoft/powershell/7
ENV PATH="/opt/microsoft/powershell/7:/usr/bin:/bin" HOME=/tmp POWERSHELL_TELEMETRY_OPTOUT=1
WORKDIR /opt/backup
COPY scripts/postgres.ps1 scripts/backup-banco.ps1 ./
COPY ops/backup/backup.py ./
USER 10001:10001
RUN pwsh -NoProfile -NonInteractive -Command 'exit 0' && python3 -I -c "import boto3, psycopg"
ENTRYPOINT ["timeout","-k","15s","45m","python3","-I","-u","/opt/backup/backup.py"]
