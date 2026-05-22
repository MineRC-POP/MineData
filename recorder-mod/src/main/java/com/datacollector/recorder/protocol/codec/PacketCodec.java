package com.datacollector.recorder.protocol.codec;

import com.datacollector.recorder.protocol.PacketRegistry;
import com.datacollector.recorder.protocol.packet.serverbound.HeartbeatPacket;
import com.datacollector.recorder.protocol.packet.serverbound.StartRecordingPacket;
import com.datacollector.recorder.protocol.packet.serverbound.StopRecordingPacket;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;

import java.util.List;

public class PacketCodec extends MessageToMessageDecoder<ByteBuf> {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) {
        if (msg.readableBytes() < 1) return;

        int packetId = msg.readByte() & 0xFF;

        Object packet = switch (packetId) {
            case PacketRegistry.SERVERBOUND_HEARTBEAT -> new HeartbeatPacket();
            case PacketRegistry.SERVERBOUND_START_RECORDING -> new StartRecordingPacket();
            case PacketRegistry.SERVERBOUND_STOP_RECORDING -> new StopRecordingPacket();
            default -> null;
        };

        if (packet != null) {
            out.add(packet);
        }
    }
}
