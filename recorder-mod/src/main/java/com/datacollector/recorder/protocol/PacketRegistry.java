package com.datacollector.recorder.protocol;

public class PacketRegistry {

    public static final int CLIENTBOUND_HEARTBEAT = 0x00;
    public static final int CLIENTBOUND_FRAME_ACTION = 0x01;

    public static final int SERVERBOUND_HEARTBEAT = 0x00;
    public static final int SERVERBOUND_START_RECORDING = 0x01;
    public static final int SERVERBOUND_STOP_RECORDING = 0x02;
}
