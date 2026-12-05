import json
import logging
import os
from datetime import datetime, timezone

try:
    import boto3

    sqs = boto3.client("sqs")
except ModuleNotFoundError:  # Local tests use a patched client.
    sqs = None

logger = logging.getLogger()
logger.setLevel(logging.INFO)


def _response(status_code, body):
    return {"statusCode": status_code, "headers": {"content-type": "application/json"}, "body": json.dumps(body)}


def handler(event, _context):
    try:
        body = event.get("body", event)
        payload = json.loads(body) if isinstance(body, str) else body
        if not isinstance(payload, dict) or payload.get("saleId") is None or payload.get("customerId") is None or payload.get("total") is None:
            raise ValueError("saleId, customerId and total are required")
    except (TypeError, ValueError, json.JSONDecodeError) as exc:
        return _response(400, {"error": str(exc)})

    queue_url = os.environ.get("QUEUE_URL", "").strip()
    if not queue_url or sqs is None:
        return _response(503, {"error": "QUEUE_URL is not configured"})

    message = {
        "eventType": "SALE_CREATED",
        "saleId": payload["saleId"],
        "customerId": payload["customerId"],
        "total": payload["total"],
        "occurredAt": datetime.now(timezone.utc).isoformat(),
    }
    sqs.send_message(QueueUrl=queue_url, MessageBody=json.dumps(message))
    logger.info("Published sale event saleId=%s", message["saleId"])
    return _response(202, {"accepted": True, "saleId": message["saleId"]})
