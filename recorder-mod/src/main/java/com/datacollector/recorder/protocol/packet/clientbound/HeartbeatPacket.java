package com.datacollector.recorder.protocol.packet.clientbound;

import com.datacollector.recorder.protocol.PacketRegistry;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public class HeartbeatPacket {

    public static final HeartbeatPacket INSTANCE = new HeartbeatPacket();

    public ByteBuf encode() {
        ByteBuf buf = Unpooled.buffer(5);
        buf.writeInt(1);
        buf.writeByte(PacketRegistry.CLIENTBOUND_HEARTBEAT);
        return buf;
    }
}
