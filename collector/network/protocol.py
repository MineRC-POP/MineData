import struct
import numpy as np

PACKET_HEARTBEAT = 0x00
PACKET_FRAME_ACTION = 0x01


class FrameActionData:
    """Parsed frame+action data from one game tick."""

    __slots__ = [
        "tick_number", "width", "height", "rgb_data",
        "attack", "back", "forward", "jump", "left", "right",
        "sneak", "sprint", "use", "drop", "inventory",
        "hotbar", "yaw_delta", "pitch_delta",
        "is_gui_open", "mouse_x", "mouse_y"
    ]

    def __init__(self):
        pass


def parse_frame_action(payload: bytes) -> FrameActionData:
    """Parse a FrameAction packet payload into structured data."""
    data = FrameActionData()
    offset = 0

    data.tick_number = struct.unpack_from(">i", payload, offset)[0]
    offset += 4

    data.width = struct.unpack_from(">i", payload, offset)[0]
    offset += 4

    data.height = struct.unpack_from(">i", payload, offset)[0]
    offset += 4

    pixel_count = data.width * data.height * 3
    raw_rgb = payload[offset:offset + pixel_count]
    offset += pixel_count

    image = np.frombuffer(raw_rgb, dtype=np.uint8).reshape(data.height, data.width, 3)
    data.rgb_data = np.flipud(image).copy()

    data.attack = payload[offset] != 0; offset += 1
    data.back = payload[offset] != 0; offset += 1
    data.forward = payload[offset] != 0; offset += 1
    data.jump = payload[offset] != 0; offset += 1
    data.left = payload[offset] != 0; offset += 1
    data.right = payload[offset] != 0; offset += 1
    data.sneak = payload[offset] != 0; offset += 1
    data.sprint = payload[offset] != 0; offset += 1
    data.use = payload[offset] != 0; offset += 1
    data.drop = payload[offset] != 0; offset += 1
    data.inventory = payload[offset] != 0; offset += 1

    data.hotbar = payload[offset]; offset += 1

    data.yaw_delta = struct.unpack_from(">f", payload, offset)[0]; offset += 4
    data.pitch_delta = struct.unpack_from(">f", payload, offset)[0]; offset += 4

    data.is_gui_open = payload[offset] != 0; offset += 1

    data.mouse_x = struct.unpack_from(">f", payload, offset)[0]; offset += 4
    data.mouse_y = struct.unpack_from(">f", payload, offset)[0]; offset += 4

    return data
