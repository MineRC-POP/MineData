package com.datacollector.recorder.network;

import com.datacollector.recorder.DataRecorderMod;
import com.datacollector.recorder.RecordingState;
import com.datacollector.recorder.protocol.packet.clientbound.HeartbeatPacket;
import com.datacollector.recorder.protocol.packet.serverbound.StartRecordingPacket;
import com.datacollector.recorder.protocol.packet.serverbound.StopRecordingPacket;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

public class RecorderConnection extends ChannelInboundHandlerAdapter {

    private static final Logger LOGGER = LoggerFactory.getLogger("data-recorder");

    private final Set<Channel> clients;

    public RecorderConnection(Set<Channel> clients) {
        this.clients = clients;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (msg instanceof com.datacollector.recorder.protocol.packet.serverbound.HeartbeatPacket) {
            ctx.channel().writeAndFlush(HeartbeatPacket.INSTANCE.encode().copy());
        } else if (msg instanceof StartRecordingPacket) {
            LOGGER.info("Recording started by client: {}", ctx.channel().remoteAddress());
            RecordingState state = DataRecorderMod.getInstance().getRecordingState();
            state.startRecording();
        } else if (msg instanceof StopRecordingPacket) {
            LOGGER.info("Recording stopped by client: {}", ctx.channel().remoteAddress());
            RecordingState state = DataRecorderMod.getInstance().getRecordingState();
            state.stopRecording();
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        clients.remove(ctx.channel());
        LOGGER.info("Client disconnected: {}", ctx.channel().remoteAddress());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        LOGGER.error("Connection error from {}: {}", ctx.channel().remoteAddress(), cause.getMessage());
        ctx.close();
    }
}
