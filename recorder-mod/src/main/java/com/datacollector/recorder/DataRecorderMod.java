package com.datacollector.recorder;

import com.datacollector.recorder.grabber.FrameGrabber;
import com.datacollector.recorder.grabber.FrameGrabberFBO;
import com.datacollector.recorder.input.CameraDeltaTracker;
import com.datacollector.recorder.input.InputTracker;
import com.datacollector.recorder.network.RecorderServer;
import com.datacollector.recorder.protocol.packet.clientbound.FrameActionPacket;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicReference;

public class DataRecorderMod implements ClientModInitializer {

    public static final String MOD_ID = "data-recorder";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final int TARGET_WIDTH = 640;
    public static final int TARGET_HEIGHT = 360;
    public static final int PORT = 34567;

    private static DataRecorderMod instance;

    private FrameGrabber grabber;
    private final AtomicReference<byte[]> latestFrame = new AtomicReference<>();
    private final CameraDeltaTracker cameraDeltaTracker = new CameraDeltaTracker();
    private final RecordingState recordingState = new RecordingState();
    private RecorderServer server;

    public static DataRecorderMod getInstance() {
        return instance;
    }

    public RecordingState getRecordingState() {
        return recordingState;
    }

    @Override
    public void onInitializeClient() {
        instance = this;

        try {
            server = new RecorderServer(PORT);
            server.start();
            LOGGER.info("Data Recorder server started on port {}", PORT);
        } catch (Exception e) {
            LOGGER.error("Failed to start recorder server", e);
            return;
        }

        WorldRenderEvents.END.register(context -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.getWindow() == null) return;
            if (!recordingState.isRecording()) return;

            if (grabber == null) {
                grabber = new FrameGrabberFBO(mc.getFramebuffer(), TARGET_WIDTH, TARGET_HEIGHT);
            }

            ByteBuffer frame = grabber.readRawFrame();
            if (frame != null) {
                byte[] bytes = new byte[frame.remaining()];
                frame.get(bytes);
                latestFrame.set(bytes);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            onTickEnd();
        });
    }

    public void onTickEnd() {
        if (!recordingState.isRecording()) return;
        if (server == null || !server.hasClients()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        byte[] frameBytes = latestFrame.get();
        if (frameBytes == null) return;

        cameraDeltaTracker.update(mc.player.getYaw(), mc.player.getPitch());

        InputTracker.InputSnapshot input = InputTracker.capture(mc);

        FrameActionPacket packet = new FrameActionPacket(
                recordingState.incrementAndGetTick(),
                TARGET_WIDTH,
                TARGET_HEIGHT,
                frameBytes,
                input.attack(),
                input.back(),
                input.forward(),
                input.jump(),
                input.left(),
                input.right(),
                input.sneak(),
                input.sprint(),
                input.use(),
                input.drop(),
                input.inventory(),
                input.hotbar(),
                cameraDeltaTracker.getYawDelta(),
                cameraDeltaTracker.getPitchDelta(),
                input.isGuiOpen(),
                input.mouseX(),
                input.mouseY()
        );

        server.broadcast(packet);
    }
}
