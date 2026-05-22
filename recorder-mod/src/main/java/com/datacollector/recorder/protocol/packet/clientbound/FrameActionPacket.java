package com.datacollector.recorder.protocol.packet.clientbound;

import com.datacollector.recorder.protocol.PacketRegistry;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public class FrameActionPacket {

    private final int tickNumber;
    private final int width;
    private final int height;
    private final byte[] rgbData;
    private final boolean attack;
    private final boolean back;
    private final boolean forward;
    private final boolean jump;
    private final boolean left;
    private final boolean right;
    private final boolean sneak;
    private final boolean sprint;
    private final boolean use;
    private final boolean drop;
    private final boolean inventory;
    private final int hotbar;
    private final float yawDelta;
    private final float pitchDelta;
    private final boolean isGuiOpen;
    private final float mouseX;
    private final float mouseY;

    public FrameActionPacket(int tickNumber, int width, int height, byte[] rgbData,
                             boolean attack, boolean back, boolean forward, boolean jump,
                             boolean left, boolean right, boolean sneak, boolean sprint,
                             boolean use, boolean drop, boolean inventory,
                             int hotbar, float yawDelta, float pitchDelta,
                             boolean isGuiOpen, float mouseX, float mouseY) {
        this.tickNumber = tickNumber;
        this.width = width;
        this.height = height;
        this.rgbData = rgbData;
        this.attack = attack;
        this.back = back;
        this.forward = forward;
        this.jump = jump;
        this.left = left;
        this.right = right;
        this.sneak = sneak;
        this.sprint = sprint;
        this.use = use;
        this.drop = drop;
        this.inventory = inventory;
        this.hotbar = hotbar;
        this.yawDelta = yawDelta;
        this.pitchDelta = pitchDelta;
        this.isGuiOpen = isGuiOpen;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    public ByteBuf encode() {
        int bodySize = 1 + 4 + 4 + 4 + rgbData.length + 11 + 1 + 4 + 4 + 1 + 4 + 4;
        ByteBuf buf = Unpooled.buffer(4 + bodySize);

        buf.writeInt(bodySize);
        buf.writeByte(PacketRegistry.CLIENTBOUND_FRAME_ACTION);

        buf.writeInt(tickNumber);
        buf.writeInt(width);
        buf.writeInt(height);
        buf.writeBytes(rgbData);

        buf.writeByte(attack ? 1 : 0);
        buf.writeByte(back ? 1 : 0);
        buf.writeByte(forward ? 1 : 0);
        buf.writeByte(jump ? 1 : 0);
        buf.writeByte(left ? 1 : 0);
        buf.writeByte(right ? 1 : 0);
        buf.writeByte(sneak ? 1 : 0);
        buf.writeByte(sprint ? 1 : 0);
        buf.writeByte(use ? 1 : 0);
        buf.writeByte(drop ? 1 : 0);
        buf.writeByte(inventory ? 1 : 0);

        buf.writeByte(hotbar);
        buf.writeFloat(yawDelta);
        buf.writeFloat(pitchDelta);
        buf.writeByte(isGuiOpen ? 1 : 0);
        buf.writeFloat(mouseX);
        buf.writeFloat(mouseY);

        return buf;
    }
}
