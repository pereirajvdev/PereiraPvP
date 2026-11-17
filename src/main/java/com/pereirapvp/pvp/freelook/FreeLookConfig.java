package com.pereirapvp.pvp.freelook;

public class FreeLookConfig {

    public static final double MinAcceleration = 5;
    public static final double DefaultAcceleration = 50;
    public static final double MaxAcceleration = 500;
    public static final double MinMaxSpeed = 5;
    public static final double DefaultMaxSpeed = 50;
    public static final double MaxMaxSpeed = 500;
    public static final double MinSlowdownFactor = 1e-9;
    public static final double DefaultSlowdownFactor = 0.01;
    public static final double MaxSlowdownFactor = 0.5;
    public static final double fixedDistanceToPlayer = 5.0; // Distância fixa em blocos

    public double acceleration;
    public double maxSpeed;
    public double slowdownFactor;
    public boolean renderHands;
    public final boolean target;
    public boolean spectatorMovement;
    public boolean rememberInputState;
    public boolean showMyName;
    public double timerSpeed = 1.0;

    public FreeLookConfig() {
        acceleration = DefaultAcceleration;
        maxSpeed = DefaultMaxSpeed;
        slowdownFactor = DefaultSlowdownFactor;
        target = true;
    }

    public void clamp() {
        if (acceleration < MinAcceleration || acceleration > MaxAcceleration) {
            acceleration = DefaultAcceleration;
        }
        if (maxSpeed < MinMaxSpeed || maxSpeed > MaxMaxSpeed) {
            maxSpeed = DefaultMaxSpeed;
        }
        if (slowdownFactor < MinSlowdownFactor || slowdownFactor > MaxSlowdownFactor) {
            slowdownFactor = DefaultSlowdownFactor;
        }
    }

    public FreeLookConfig clone() {
        return new FreeLookConfig();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof FreeLookConfig other) {
            return  other.acceleration == acceleration &&
                    other.maxSpeed == maxSpeed &&
                    other.slowdownFactor == slowdownFactor &&
                    other.renderHands == renderHands &&
                    other.target == target &&
                    other.spectatorMovement == spectatorMovement &&
                    other.rememberInputState == rememberInputState &&
                    other.showMyName == showMyName &&
                    other.timerSpeed == timerSpeed;
        } else {
            return false;
        }
    }
}