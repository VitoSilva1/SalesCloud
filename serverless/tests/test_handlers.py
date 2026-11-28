import json
import os
import sys
import unittest
from unittest.mock import patch

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "publish-sale"))

from app import handler as publish_handler  # noqa: E402


class PublishHandlerTest(unittest.TestCase):
    @patch.dict(os.environ, {"QUEUE_URL": "https://sqs.us-east-1.amazonaws.com/123/sales"})
    @patch("app.sqs")
    def test_publishes_a_valid_sale_event(self, sqs):
        response = publish_handler({"body": json.dumps({"saleId": 42, "customerId": 7, "total": 12990})}, None)

        self.assertEqual(response["statusCode"], 202)
        sqs.send_message.assert_called_once()
        self.assertEqual(json.loads(sqs.send_message.call_args.kwargs["MessageBody"])["saleId"], 42)

    @patch.dict(os.environ, {"QUEUE_URL": "https://sqs.us-east-1.amazonaws.com/123/sales"})
    def test_rejects_invalid_json(self):
        response = publish_handler({"body": "not-json"}, None)

        self.assertEqual(response["statusCode"], 400)


if __name__ == "__main__":
    unittest.main()
