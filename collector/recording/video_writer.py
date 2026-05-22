import cv2
import logging

logger = logging.getLogger("data-recorder")


class VideoWriter:
    """Writes RGB frames to an MP4 file using OpenCV."""

    def __init__(self, path, width=640, height=360, fps=20):
        self.path = path
        self.width = width
        self.height = height
        fourcc = cv2.VideoWriter_fourcc(*"mp4v")
        self.writer = cv2.VideoWriter(path, fourcc, fps, (width, height))
        if not self.writer.isOpened():
            raise RuntimeError(f"Failed to open VideoWriter for {path}")
        self.frame_count = 0
        logger.info("Opened video: %s", path)

    def write_frame(self, rgb_frame):
        """Write an RGB numpy array (H, W, 3) as a video frame."""
        bgr = cv2.cvtColor(rgb_frame, cv2.COLOR_RGB2BGR)
        self.writer.write(bgr)
        self.frame_count += 1

    def close(self):
        if self.writer:
            self.writer.release()
            self.writer = None
            logger.info("Closed video: %s (%d frames)", self.path, self.frame_count)
