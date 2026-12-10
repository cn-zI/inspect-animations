package net.soundsofthesun.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.soundsofthesun.Animation;
import net.soundsofthesun.IAnimationState;
import net.soundsofthesun.client.Animations;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

//? if >=1.21.11 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
//? } else {
/*import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.model.*;
*///? }

@Mixin(HumanoidModel.class)
//? if >=1.21.11 {
public abstract class HumanoidModelMixin<T extends HumanoidRenderState> extends EntityModel<T> implements ArmedModel<T>, HeadedModel {
    protected HumanoidModelMixin(ModelPart root) {
        super(root);
    }
//? } else {
/*public abstract class HumanoidModelMixin<T extends LivingEntity> {
*///? }


    @Shadow
    @Final
    public ModelPart rightArm;

    @Shadow
    @Final
    public ModelPart leftArm;

    @Shadow
    @Final
    public ModelPart head;

    @Unique
    //? if >=1.21.11 {
    void setArmPose(AvatarRenderState avatar) {
        boolean rightHanded = avatar.mainArm == HumanoidArm.RIGHT;
    //? } else {
    /*void setArmPose(AbstractClientPlayer avatar) {
        boolean rightHanded = avatar.getMainArm() == HumanoidArm.RIGHT;
    *///? }
        switch (((IAnimationState)avatar).inspect_animations$getAnimation()) {
            case TURN -> {
                (rightHanded ? this.rightArm : this.leftArm).xRot = (float) (-Math.PI * (((IAnimationState)avatar).inspect_animations$getLoops() > 0 ? 0.4F : Animations.lerp(0, 0.4F, (float) ((IAnimationState) avatar).inspect_animations$getPlaytime() / ((IAnimationState)avatar).inspect_animations$getDuration()))) + this.head.xRot;
                (rightHanded ? this.rightArm : this.leftArm).yRot = this.head.yRot;
            }
            case FLIP -> {
                (rightHanded ? this.rightArm : this.leftArm).xRot = (float) (-Math.PI * 0.4F);
                (rightHanded ? this.rightArm : this.leftArm).yRot = this.head.yRot;
            }
            case TOSS -> {
                float percent = (float) ((IAnimationState)avatar).inspect_animations$getPlaytime() / ((IAnimationState)avatar).inspect_animations$getDuration();
                if (((IAnimationState)avatar).inspect_animations$getLoops() < ((IAnimationState)avatar).inspect_animations$getMaxLoops()) percent = 1-percent;
                (rightHanded ? this.rightArm : this.leftArm).xRot = (float) (-Math.PI * (percent > 0.75 ? 0.3F : 0.5F));
                (rightHanded ? this.rightArm : this.leftArm).yRot = this.head.yRot;
            }
            case FLOURISH -> {
                float percent = (float) ((IAnimationState)avatar).inspect_animations$getPlaytime() / ((IAnimationState)avatar).inspect_animations$getDuration();
                if (((IAnimationState)avatar).inspect_animations$getLoops()%2==0) {
                    if (percent < 0.25) {
                        if (rightHanded) {
                            this.rightArm.xRot = (float) (-Math.PI * 0.4F);
                            this.rightArm.yRot = (float) (Math.PI * 0.1F);
                        } else {
                            this.leftArm.xRot = (float) (-Math.PI * 0.4F);
                            this.leftArm.yRot = (float) (Math.PI * -0.1F);
                        }
                    } else if (percent > 0.65) {
                        if (rightHanded) {
                            this.leftArm.xRot = (float) (-Math.PI * 0.4F);
                            this.leftArm.yRot = (float) (Math.PI * -0.1F);
                        } else {
                            this.rightArm.xRot = (float) (-Math.PI * 0.4F);
                            this.rightArm.yRot = (float) (Math.PI * 0.1F);
                        }
                    }
                } else {
                    if (percent < 0.25) {
                        if (rightHanded) {
                            this.leftArm.xRot = (float) (-Math.PI * 0.4F);
                            this.leftArm.yRot = (float) (Math.PI * -0.1F);
                        } else {
                            this.rightArm.xRot = (float) (-Math.PI * 0.4F);
                            this.rightArm.yRot = (float) (Math.PI * 0.1F);
                        }
                    } else if (percent > 0.65) {
                        if (rightHanded) {
                            this.rightArm.xRot = (float) (-Math.PI * 0.4F);
                            this.rightArm.yRot = (float) (Math.PI * 0.1F);
                        } else {
                            this.leftArm.xRot = (float) (-Math.PI * 0.4F);
                            this.leftArm.yRot = (float) (Math.PI * -0.1F);
                        }
                    }
                }
            }
        }
    }

    @WrapMethod(method = "poseLeftArm")
    void inspect_animations$poseLeftArm(T state, Operation<Void> original) {
        //? if >=1.21.11 {
        if (state instanceof AvatarRenderState avatar && (avatar.mainArm == HumanoidArm.LEFT || ((IAnimationState)avatar).inspect_animations$getAnimation().isTwoHanded()) && ((IAnimationState)avatar).inspect_animations$getAnimation() != Animation.NONE) {
        //? } else {
        /*if (state instanceof AbstractClientPlayer avatar && (avatar.getMainArm() == HumanoidArm.LEFT || ((IAnimationState)avatar).inspect_animations$getAnimation().isTwoHanded()) && ((IAnimationState)avatar).inspect_animations$getAnimation() != Animation.NONE) {
        *///? }
            setArmPose(avatar);
        } else original.call(state);
    }

    @WrapMethod(method = "poseRightArm")
    void inspect_animations$poseRightArm(T state, Operation<Void> original) {
        //? if >=1.21.11 {
        if (state instanceof AvatarRenderState avatar && (avatar.mainArm == HumanoidArm.RIGHT || ((IAnimationState)avatar).inspect_animations$getAnimation().isTwoHanded()) && ((IAnimationState)avatar).inspect_animations$getAnimation() != Animation.NONE) {
            //? } else {
        /*if (state instanceof AbstractClientPlayer avatar && (avatar.getMainArm() == HumanoidArm.RIGHT || ((IAnimationState)avatar).inspect_animations$getAnimation().isTwoHanded()) && ((IAnimationState)avatar).inspect_animations$getAnimation() != Animation.NONE) {
            *///? }
            setArmPose(avatar);
        } else original.call(state);
    }

}
