import os
import logging
from datetime import datetime

from .video_writer import VideoWriter
from .action_writer import ActionWriter
from ..vpt_compat.converter import to_vpt_jsonl

logger = logging.getLogger("data-recorder")

TICKS_PER_CHUNK = 6000  # 5 minutes at 20 ticks/sec


class ChunkManager:
    """Manages auto-chunking of recordings into 5-minute segments."""

    def __init__(self, output_dir, width=640, height=360):
        self.output_dir = output_dir
        self.width = width
        self.height = height

        self.session_id = datetime.now().strftime("%Y%m%d_%H%M%S")
        self.chunk_index = 0
        self.tick_in_chunk = 0

        self.video_writer = None
        self.action_writer = None
        self.prev_buttons = []

        os.makedirs(output_dir, exist_ok=True)

    def _open_chunk(self):
        base = f"{self.session_id}_chunk{self.chunk_index:04d}"
        video_path = os.path.join(self.output_dir, base + ".mp4")
        action_path = os.path.join(self.output_dir, base + ".jsonl")

        self.video_writer = VideoWriter(video_path, self.width, self.height)
        self.action_writer = ActionWriter(action_path)
        self.tick_in_chunk = 0
        logger.info("Opened chunk %d: %s", self.chunk_index, base)

    def _close_chunk(self):
        if self.video_writer:
            self.video_writer.close()
            self.video_writer = None
        if self.action_writer:
            self.action_writer.close()
            self.action_writer = None

    def process_tick(self, frame_action):
        """Process one tick of frame+action data."""
        if self.video_writer is None:
            self._open_chunk()

        action_dict, self.prev_buttons = to_vpt_jsonl(frame_action, self.prev_buttons)

        self.video_writer.write_frame(frame_action.rgb_data)
        self.action_writer.write_action(action_dict)
        self.tick_in_chunk += 1

        if self.tick_in_chunk >= TICKS_PER_CHUNK:
            self._close_chunk()
            self.chunk_index += 1

    def finalize(self):
        """Close any open chunk."""
        self._close_chunk()
        logger.info("Recording finalized: %d chunks", self.chunk_index + 1)
