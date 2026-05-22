"""
VPT-compatible Minecraft data recorder - Python collector.

Connects to the Fabric recorder mod via TCP, receives frame+action data
each game tick, and writes VPT-compatible MP4+JSONL file pairs.

Usage:
    python -m collector.main --host 127.0.0.1 --port 34567 --output ./recordings
"""

import argparse
import logging
import signal
import sys
import time

from .recording.session import RecordingSession


def main():
    parser = argparse.ArgumentParser(
        description="VPT-compatible Minecraft gameplay data collector"
    )
    parser.add_argument("--host", default="127.0.0.1", help="Recorder mod host")
    parser.add_argument("--port", type=int, default=34567, help="Recorder mod port")
    parser.add_argument("--output", default="./recordings", help="Output directory")
    parser.add_argument("--verbose", action="store_true", help="Enable debug logging")
    args = parser.parse_args()

    logging.basicConfig(
        level=logging.DEBUG if args.verbose else logging.INFO,
        format="%(asctime)s [%(name)s] %(levelname)s: %(message)s",
        datefmt="%H:%M:%S",
    )
    logger = logging.getLogger("data-recorder")

    session = RecordingSession(args.host, args.port, args.output)

    def signal_handler(sig, frame):
        logger.info("Interrupt received, stopping...")
        session.stop()
        sys.exit(0)

    signal.signal(signal.SIGINT, signal_handler)

    try:
        session.start()
        logger.info("Recording in progress. Press Ctrl+C to stop.")
        while session.is_running:
            time.sleep(1.0)
    except ConnectionRefusedError:
        logger.error("Could not connect to %s:%d. Is the mod running?", args.host, args.port)
        sys.exit(1)
    except Exception as e:
        logger.error("Error: %s", e)
        session.stop()
        sys.exit(1)

    session.stop()


if __name__ == "__main__":
    main()
