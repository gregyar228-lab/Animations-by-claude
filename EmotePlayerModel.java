package com.animmod.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;

/**
 * The player model with animation support: after the normal pose is computed, an animation
 * (if the player plays one) replaces the poses of the head, arms and legs.
 */
public class EmotePlayerModel extends PlayerModel<AbstractClientPlayer> {

    public EmotePlayerModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    private void resetParts() {
        this.head.resetPose();
        this.body.resetPose();
        this.rightArm.resetPose();
        this.leftArm.resetPose();
        this.rightLeg.resetPose();
        this.leftLeg.resetPose();
    }

    @Override
    public void setupAnim(AbstractClientPlayer entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // The model is shared by all players: start every player from a clean pose.
        resetParts();
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        ClientEmotes.Active active = ClientEmotes.get(entity.getUUID());
        Emotes.Emote emote = active == null ? null : Emotes.get(active.id());
        if (emote == null) {
            return;
        }
        float headX = this.head.xRot;
        float headY = this.head.yRot;
        resetParts();
        this.head.xRot = headX;
        this.head.yRot = headY;

        EmoteCtx ctx = new EmoteCtx(this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        ctx.t = ageInTicks - active.start();
        emote.apply().accept(ctx);
        ctx.finish();

        this.hat.copyFrom(this.head);
        this.jacket.copyFrom(this.body);
        this.leftSleeve.copyFrom(this.leftArm);
        this.rightSleeve.copyFrom(this.rightArm);
        this.leftPants.copyFrom(this.leftLeg);
        this.rightPants.copyFrom(this.rightLeg);
    }
}
