import json
import logging

logger = logging.getLogger()
logger.setLevel(logging.INFO)


def handler(event, _context):
    failures = []
    for record in event.get("Records", []):
        try:
            payload = json.loads(record["body"])
            if payload.get("eventType") != "SALE_CREATED":
                raise ValueError("unsupported eventType")
            logger.info("Processed sale event saleId=%s customerId=%s total=%s", payload["saleId"], payload["customerId"], payload["total"])
        except (KeyError, TypeError, ValueError, json.JSONDecodeError) as exc:
            logger.error("Could not process SQS message id=%s: %s", record.get("messageId"), exc)
            failures.append({"itemIdentifier": record.get("messageId", "unknown")})
    return {"batchItemFailures": failures}
