package com.datacollector.recorder.grabber;

import net.minecraft.client.gl.Framebuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;

import java.nio.ByteBuffer;

public class FrameGrabberFBO extends FrameGrabber {

    public FrameGrabberFBO(Framebuffer fb, int targetW, int targetH) {
        super(fb, targetW, targetH);
    }

    @Override
    public ByteBuffer readRawFrame() {
        int w = fb.textureWidth;
        int h = fb.textureHeight;

        int scaledFBO = GL30.glGenFramebuffers();
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, scaledFBO);

        int tex = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8,
                targetW, targetH, 0,
                GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);

        GL32.glFramebufferTexture(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, tex, 0);

        if (GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) {
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
            GL11.glDeleteTextures(tex);
            GL30.glDeleteFramebuffers(scaledFBO);
            return null;
        }

        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, fb.fbo);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, scaledFBO);

        GL30.glBlitFramebuffer(
                0, 0, w, h,
                0, 0, targetW, targetH,
                GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR);

        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, scaledFBO);
        GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);

        ByteBuffer buffer = BufferUtils.createByteBuffer(targetW * targetH * 3);
        GL11.glReadPixels(0, 0, targetW, targetH,
                GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, buffer);
        buffer.rewind();

        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
        GL11.glDeleteTextures(tex);
        GL30.glDeleteFramebuffers(scaledFBO);

        return buffer;
    }
}
