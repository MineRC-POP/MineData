import json
import logging

logger = logging.getLogger("data-recorder")


class ActionWriter:
    """Writes VPT-compatible JSONL action files."""

    def __init__(self, path):
        self.path = path
        self.file = open(path, "w", encoding="utf-8")
        self.line_count = 0
        logger.info("Opened action file: %s", path)

    def write_action(self, action_dict):
        """Write one action dict as a JSON line."""
        self.file.write(json.dumps(action_dict, ensure_ascii=False) + "\n")
        self.line_count += 1

    def close(self):
        if self.file:
            self.file.close()
            self.file = None
            logger.info("Closed action file: %s (%d lines)", self.path, self.line_count)
