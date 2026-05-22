"""Convert raw FrameAction data to VPT-compatible JSONL format.

VPT data_loader.py expects JSONL lines with this structure:
{
  "keyboard": {"keys": ["key.keyboard.w", ...]},
  "mouse": {"x": float, "y": float, "dx": float, "dy": float,
            "buttons": [int, ...], "newButtons": [int, ...]},
  "hotbar": int,
  "isGuiOpen": bool
}

Camera math (from run_inverse_dynamics_model.py line 77, 103-104):
  CAMERA_SCALER = 360.0 / 2400.0
  camera_degrees = mouse_dx * CAMERA_SCALER
  So: mouse_dx = camera_degrees / CAMERA_SCALER
"""

CAMERA_SCALER = 360.0 / 2400.0

ACTION_TO_KEY = {
    "forward": "key.keyboard.w",
    "back": "key.keyboard.s",
    "left": "key.keyboard.a",
    "right": "key.keyboard.d",
    "jump": "key.keyboard.space",
    "sneak": "key.keyboard.left.shift",
    "sprint": "key.keyboard.left.control",
    "drop": "key.keyboard.q",
    "inventory": "key.keyboard.e",
}

HOTBAR_KEYS = {
    0: "key.keyboard.1",
    1: "key.keyboard.2",
    2: "key.keyboard.3",
    3: "key.keyboard.4",
    4: "key.keyboard.5",
    5: "key.keyboard.6",
    6: "key.keyboard.7",
    7: "key.keyboard.8",
    8: "key.keyboard.9",
}

SCREEN_CENTER_X = 320.0
SCREEN_CENTER_Y = 180.0


def to_vpt_jsonl(frame_action, prev_buttons):
    """Convert a FrameActionData to a VPT JSONL dict.

    Args:
        frame_action: FrameActionData from protocol parser
        prev_buttons: list of mouse button ints from previous tick

    Returns:
        (jsonl_dict, current_buttons)
    """
    keys = []
    actions = {
        "forward": frame_action.forward,
        "back": frame_action.back,
        "left": frame_action.left,
        "right": frame_action.right,
        "jump": frame_action.jump,
        "sneak": frame_action.sneak,
        "sprint": frame_action.sprint,
        "drop": frame_action.drop,
        "inventory": frame_action.inventory,
    }
    for action_name, pressed in actions.items():
        if pressed:
            keys.append(ACTION_TO_KEY[action_name])

    buttons = []
    if frame_action.attack:
        buttons.append(0)
    if frame_action.use:
        buttons.append(1)

    new_buttons = [b for b in buttons if b not in prev_buttons]

    mouse_dx = frame_action.yaw_delta / CAMERA_SCALER
    mouse_dy = frame_action.pitch_delta / CAMERA_SCALER

    if frame_action.is_gui_open:
        mouse_x = frame_action.mouse_x
        mouse_y = frame_action.mouse_y
    else:
        mouse_x = SCREEN_CENTER_X
        mouse_y = SCREEN_CENTER_Y

    jsonl_dict = {
        "keyboard": {"keys": keys},
        "mouse": {
            "x": mouse_x,
            "y": mouse_y,
            "dx": mouse_dx,
            "dy": mouse_dy,
            "buttons": buttons,
            "newButtons": new_buttons,
        },
        "hotbar": frame_action.hotbar,
        "isGuiOpen": frame_action.is_gui_open,
    }

    return jsonl_dict, buttons
