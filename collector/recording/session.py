import threading
import logging

from ..network.client import RecorderClient
from ..network.protocol import PACKET_HEARTBEAT, PACKET_FRAME_ACTION, parse_frame_action
from .chunker import ChunkManager

logger = logging.getLogger("data-recorder")


class RecordingSession:
    """Manages the recording lifecycle: connect, receive, write, stop."""

    def __init__(self, host="127.0.0.1", port=34567, output_dir="./recordings"):
        self.client = RecorderClient(host, port)
        self.output_dir = output_dir
        self.chunker = None
        self._running = False
        self._receive_thread = None
        self._heartbeat_thread = None

    def start(self):
        self.client.connect()
        self.chunker = ChunkManager(self.output_dir)
        self._running = True

        self._heartbeat_thread = threading.Thread(target=self._heartbeat_loop, daemon=True)
        self._heartbeat_thread.start()

        self.client.send_start_recording()

        self._receive_thread = threading.Thread(target=self._receive_loop, daemon=True)
        self._receive_thread.start()

        logger.info("Recording session started")

    def _heartbeat_loop(self):
        import time
        while self._running:
            try:
                self.client.send_heartbeat()
            except Exception:
                break
            time.sleep(2.0)

    def _receive_loop(self):
        tick_count = 0
        while self._running:
            try:
                packet_id, payload = self.client.recv_packet()
            except ConnectionError:
                logger.warning("Connection lost")
                self._running = False
                break
            except Exception as e:
                logger.error("Receive error: %s", e)
                self._running = False
                break

            if packet_id == PACKET_HEARTBEAT:
                continue
            elif packet_id == PACKET_FRAME_ACTION:
                frame_action = parse_frame_action(payload)
                self.chunker.process_tick(frame_action)
                tick_count += 1
                if tick_count % 200 == 0:
                    logger.info("Recorded %d ticks (%.1f seconds)", tick_count, tick_count / 20.0)

    def stop(self):
        logger.info("Stopping recording session...")
        self._running = False

        try:
            self.client.send_stop_recording()
        except Exception:
            pass

        if self._receive_thread:
            self._receive_thread.join(timeout=5.0)
        if self._heartbeat_thread:
            self._heartbeat_thread.join(timeout=3.0)

        if self.chunker:
            self.chunker.finalize()

        self.client.close()
        logger.info("Recording session stopped")

    @property
    def is_running(self):
        return self._running
