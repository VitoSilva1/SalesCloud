#!/usr/bin/env bash
set -euo pipefail

: "${AWS_REGION:?Set AWS_REGION from the active AWS Academy lab}"
: "${STACK_NAME:?Set STACK_NAME, for example salescloud-ep3}"
command -v sam >/dev/null || { echo "AWS SAM CLI is required" >&2; exit 1; }

sam validate --template-file serverless/template.yaml
sam build --template-file serverless/template.yaml
sam deploy \
  --template-file .aws-sam/build/template.yaml \
  --stack-name "$STACK_NAME" \
  --region "$AWS_REGION" \
  --resolve-s3 \
  --capabilities CAPABILITY_IAM \
  --no-confirm-changeset \
  --no-fail-on-empty-changeset
