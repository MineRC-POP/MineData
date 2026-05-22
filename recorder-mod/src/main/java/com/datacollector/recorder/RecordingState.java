package com.datacollector.recorder;

import java.util.concurrent.atomic.AtomicInteger;

public class RecordingState {

    private volatile boolean recording = false;
    private final AtomicInteger tickCounter = new AtomicInteger(0);

    public boolean isRecording() {
        return recording;
    }

    public void startRecording() {
        tickCounter.set(0);
        recording = true;
    }

    public void stopRecording() {
        recording = false;
    }

    public int incrementAndGetTick() {
        return tickCounter.incrementAndGet();
    }
}
