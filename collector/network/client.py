import socket
import struct
import logging

logger = logging.getLogger("data-recorder")


class RecorderClient:
    """TCP client that connects to the Fabric recorder mod."""

    def __init__(self, host="127.0.0.1", port=34567):
        self.host = host
        self.port = port
        self.sock = None

    def connect(self):
        self.sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        self.sock.connect((self.host, self.port))
        logger.info("Connected to %s:%d", self.host, self.port)

    def _recv_exactly(self, size):
        buf = b""
        while len(buf) < size:
            chunk = self.sock.recv(size - len(buf))
            if not chunk:
                raise ConnectionError("Connection closed by server")
            buf += chunk
        return buf

    def recv_packet(self):
        """Receive a length-prefixed packet. Returns (packet_id, payload_bytes)."""
        length_bytes = self._recv_exactly(4)
        length = struct.unpack(">i", length_bytes)[0]
        if length <= 0:
            return None, b""
        data = self._recv_exactly(length)
        packet_id = data[0]
        payload = data[1:]
        return packet_id, payload

    def _send_packet(self, packet_id, payload=b""):
        body = bytes([packet_id]) + payload
        header = struct.pack(">i", len(body))
        self.sock.sendall(header + body)

    def send_heartbeat(self):
        self._send_packet(0x00)

    def send_start_recording(self):
        self._send_packet(0x01)
        logger.info("Sent StartRecording")

    def send_stop_recording(self):
        self._send_packet(0x02)
        logger.info("Sent StopRecording")

    def close(self):
        if self.sock:
            self.sock.close()
            self.sock = None
