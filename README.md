# MineData

VPT-compatible Minecraft gameplay data recorder. Records human gameplay as paired MP4 video + JSONL action files, matching the format used by [OpenAI's Video Pre-Training (VPT)](https://github.com/openai/Video-Pre-Training).

## Architecture

The system has two components:

- **Fabric Mod** (`recorder-mod/`) — Runs inside Minecraft 1.21.1. Captures 640×360 RGB frames and player input state every game tick (20 Hz), then streams the data over TCP to the collector.
- **Python Collector** (`collector/`) — Connects to the mod, receives frame+action data, and writes VPT-compatible MP4+JSONL file pairs with automatic 5-minute chunking.

The player's input is **never blocked or modified** — the mod passively observes keyboard, mouse, camera rotation, hotbar selection, and GUI state.

## Output Format

Each recording session produces paired files:

```
recordings/
├── 20260522_143000_chunk0000.mp4     # 640×360, 20fps video
├── 20260522_143000_chunk0000.jsonl   # one JSON line per frame
├── 20260522_143000_chunk0001.mp4
├── 20260522_143000_chunk0001.jsonl
└── ...
```

JSONL format (compatible with VPT `data_loader.py`):

```json
{
  "keyboard": {"keys": ["key.keyboard.w", "key.keyboard.space"]},
  "mouse": {"x": 320, "y": 180, "dx": 33.33, "dy": -13.33, "buttons": [0], "newButtons": [0]},
  "hotbar": 0,
  "isGuiOpen": false
}
```

## Requirements

- Minecraft 1.21.1 with Fabric Loader
- Java 21
- Python 3.8+
- `opencv-python`, `numpy`

## Building the Mod

```bash
cd recorder-mod
./gradlew build
```

Output: `build/libs/data-recorder-1.0.0.jar` — place it in your `.minecraft/mods/` folder.

## Recording Data

1. Launch Minecraft with the mod installed, enter a world.

2. Start the Python collector:

```bash
pip install opencv-python numpy
python -m collector --output ./recordings
```

3. Play normally. The collector prints progress every 10 seconds.

4. Press `Ctrl+C` to stop. Files are automatically finalized.

## Protocol

The mod runs a TCP server on port **34567**. Packets use 4-byte big-endian length prefix framing.

| Direction | ID | Name | Description |
|-----------|----|------|-------------|
| Mod → Python | 0x00 | Heartbeat | Keep-alive |
| Mod → Python | 0x01 | FrameAction | RGB frame + 11 actions + hotbar + camera delta + GUI state |
| Python → Mod | 0x00 | Heartbeat | Keep-alive |
| Python → Mod | 0x01 | StartRecording | Begin data capture |
| Python → Mod | 0x02 | StopRecording | End data capture |

## Action Space

11 discrete actions matching VPT:

`attack`, `back`, `forward`, `jump`, `left`, `right`, `sneak`, `sprint`, `use`, `drop`, `inventory`

Plus: hotbar slot (0–8), camera yaw/pitch delta (degrees), mouse position, GUI open state.

## License

MIT
