#!/usr/bin/env bash
set -euo pipefail

: "${AWS_REGION:?Set AWS_REGION}"
: "${SWARM_MANAGER_INSTANCE_ID:?Set SWARM_MANAGER_INSTANCE_ID}"
: "${ECR_REGISTRY:?Set ECR_REGISTRY}"
: "${IMAGE_TAG:?Set IMAGE_TAG}"
: "${STACK_ENV_FILE:?Set STACK_ENV_FILE on the manager or upload it before running}"

command -v aws >/dev/null || { echo "AWS CLI is required" >&2; exit 1; }

COMMAND_ID=$(aws ssm send-command \
  --region "$AWS_REGION" \
  --instance-ids "$SWARM_MANAGER_INSTANCE_ID" \
  --document-name AWS-RunShellScript \
  --parameters commands="cd /opt/salescloud && export ECR_REGISTRY='$ECR_REGISTRY' IMAGE_TAG='$IMAGE_TAG' STACK_ENV_FILE='$STACK_ENV_FILE' && ./infra/swarm/deploy.sh" \
  --query Command.CommandId \
  --output text)

echo "SSM command submitted: $COMMAND_ID"
