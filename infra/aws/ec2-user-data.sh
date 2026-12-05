#!/usr/bin/env bash
set -euxo pipefail

dnf install -y docker
systemctl enable --now docker
usermod -aG docker ec2-user
mkdir -p /opt/salescloud
chown ec2-user:ec2-user /opt/salescloud
