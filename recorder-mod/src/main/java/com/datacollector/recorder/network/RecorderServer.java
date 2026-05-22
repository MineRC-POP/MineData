package com.datacollector.recorder.network;

import com.datacollector.recorder.protocol.codec.FrameCodec;
import com.datacollector.recorder.protocol.codec.PacketCodec;
import com.datacollector.recorder.protocol.packet.clientbound.FrameActionPacket;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.ReferenceCountUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public class RecorderServer {

    private static final Logger LOGGER = LoggerFactory.getLogger("data-recorder");

    private final int port;
    private final Set<Channel> clients = new CopyOnWriteArraySet<>();

    public RecorderServer(int port) {
        this.port = port;
    }

    public void start() throws Exception {
        NioEventLoopGroup bossGroup = new NioEventLoopGroup(1);
        NioEventLoopGroup workerGroup = new NioEventLoopGroup();

        ServerBootstrap bootstrap = new ServerBootstrap();
        bootstrap.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<>() {
                    @Override
                    protected void initChannel(Channel ch) {
                        ch.pipeline()
                                .addLast(new FrameCodec())
                                .addLast(new PacketCodec())
                                .addLast(new RecorderConnection(clients));
                        clients.add(ch);
                        LOGGER.info("Client connected: {}", ch.remoteAddress());
                    }
                });

        InetAddress addr = InetAddress.getByName("0.0.0.0");
        bootstrap.bind(new InetSocketAddress(addr, port)).sync().channel();
    }

    public boolean hasClients() {
        clients.removeIf(ch -> !ch.isActive());
        return !clients.isEmpty();
    }

    public void broadcast(FrameActionPacket packet) {
        clients.removeIf(ch -> !ch.isActive());
        if (clients.isEmpty()) return;

        ByteBuf buf = packet.encode();
        for (Channel client : clients) {
            client.writeAndFlush(buf.retainedDuplicate());
        }
        ReferenceCountUtil.safeRelease(buf);
    }
}
