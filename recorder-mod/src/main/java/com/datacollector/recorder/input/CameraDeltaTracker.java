package com.datacollector.recorder.input;

public class CameraDeltaTracker {

    private float prevYaw = Float.NaN;
    private float prevPitch = Float.NaN;
    private float yawDelta;
    private float pitchDelta;

    public void update(float currentYaw, float currentPitch) {
        if (Float.isNaN(prevYaw)) {
            yawDelta = 0;
            pitchDelta = 0;
        } else {
            yawDelta = currentYaw - prevYaw;
            pitchDelta = currentPitch - prevPitch;
            while (yawDelta > 180) yawDelta -= 360;
            while (yawDelta < -180) yawDelta += 360;
        }
        prevYaw = currentYaw;
        prevPitch = currentPitch;
    }

    public float getYawDelta() {
        return yawDelta;
    }

    public float getPitchDelta() {
        return pitchDelta;
    }
}
