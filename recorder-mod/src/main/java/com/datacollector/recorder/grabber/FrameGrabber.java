package com.datacollector.recorder.grabber;

import net.minecraft.client.gl.Framebuffer;

import java.nio.ByteBuffer;

public abstract class FrameGrabber {

    protected final Framebuffer fb;
    protected final int targetW;
    protected final int targetH;

    public FrameGrabber(Framebuffer fb, int targetW, int targetH) {
        this.fb = fb;
        this.targetW = targetW;
        this.targetH = targetH;
    }

    public abstract ByteBuffer readRawFrame();
}
