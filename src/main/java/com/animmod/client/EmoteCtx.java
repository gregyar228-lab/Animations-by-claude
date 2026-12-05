package com.animmod.client;

import net.minecraft.client.model.geom.ModelPart;

import java.util.List;
import java.util.Map;

/**
 * What an animation can change. Angles of the parts are in radians (model space):
 * arm/leg xRot negative = forward, zRot positive = outwards (for both sides, the helpers mirror nothing),
 * head xRot positive = looking down.
 * Body values: lean (degrees, forward positive) and roll/yaw (degrees) turn the whole player around the hips,
 * dx/dy/dz (blocks) move the whole player (dy up, dz backwards, dx to the player's right).
 */
public class EmoteCtx {
    public static final float D = 0.017453292F;

    public float t;
    public float lean, roll, yaw, dx, dy, dz;
    /** 0..1: how much the head stays level when the body leans. */
    public float headLevel;
    /** 1: legs stay vertical when the body leans, 0: legs follow the body. */
    public float legLevel = 1.0F;
    /** true: arms stay vertical when the body leans. */
    public boolean armsLevel;

    public final ModelPart head, body, rArm, lArm, rLeg, lLeg;

    public EmoteCtx(ModelPart head, ModelPart body, ModelPart rArm, ModelPart lArm, ModelPart rLeg, ModelPart lLeg) {
        this.head = head;
        this.body = body;
        this.rArm = rArm;
        this.lArm = lArm;
        this.rLeg = rLeg;
        this.lLeg = lLeg;
    }

    /** A context with dummy parts, used when only the whole-body values are needed. */
    public static EmoteCtx scratch() {
        return new EmoteCtx(dummy(), dummy(), dummy(), dummy(), dummy(), dummy());
    }

    private static ModelPart dummy() {
        return new ModelPart(List.of(), Map.of());
    }

    public void armR(float x, float y, float z) {
        rArm.xRot = x;
        rArm.yRot = y;
        rArm.zRot = z;
    }

    public void armL(float x, float y, float z) {
        lArm.xRot = x;
        lArm.yRot = y;
        lArm.zRot = z;
    }

    public void legR(float x, float y, float z) {
        rLeg.xRot = x;
        rLeg.yRot = y;
        rLeg.zRot = z;
    }

    public void legL(float x, float y, float z) {
        lLeg.xRot = x;
        lLeg.yRot = y;
        lLeg.zRot = z;
    }

    public void headRot(float x, float y, float z) {
        head.xRot = x;
        head.yRot = y;
        head.zRot = z;
    }

    /** Applies the "stay level" corrections for a leaning body. Called after the animation. */
    public void finish() {
        float l = lean * D;
        rLeg.xRot -= l * legLevel;
        lLeg.xRot -= l * legLevel;
        if (armsLevel) {
            rArm.xRot -= l;
            lArm.xRot -= l;
        }
        head.xRot -= l * headLevel;
    }
}
