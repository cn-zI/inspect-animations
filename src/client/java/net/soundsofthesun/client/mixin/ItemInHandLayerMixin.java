package net.soundsofthesun.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.soundsofthesun.Animation;
import net.soundsofthesun.IAnimationState;
import net.soundsofthesun.Inspect;
import net.soundsofthesun.client.Animations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.11 {
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
//? } else {
/*import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
*///? }

@Mixin(ItemInHandLayer.class)
//? if >=1.21.11 {
public abstract class ItemInHandLayerMixin<S extends ArmedEntityRenderState, M extends EntityModel<S> & ArmedModel<S>> extends RenderLayer<S, M> {
    public ItemInHandLayerMixin(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }
    @WrapOperation(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    void inspect_animations$submitThirdPerson(ItemStackRenderState itemState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, int outlineColor, Operation<Void> original, @Local(argsOnly = true) S state, @Local(argsOnly = true) ItemStack itemStack) {
        if (state instanceof AvatarRenderState avatar && (((IAnimationState)avatar).inspect_animations$getAnimation() != Animation.NONE)) {
            if (avatar.getMainHandItemStack() == itemStack) {
                switch (((IAnimationState)avatar).inspect_animations$getAnimation()) {
                    case FLOURISH -> Animations.flourishThirdPerson(poseStack, avatar.mainArm == HumanoidArm.RIGHT, ((IAnimationState)avatar).inspect_animations$getPlaytime(), ((IAnimationState)avatar).inspect_animations$getDuration(), ((IAnimationState)avatar).inspect_animations$getLoops());
                    case FLIP -> Animations.flipThirdPerson(poseStack, avatar.mainArm == HumanoidArm.RIGHT, ((IAnimationState)avatar).inspect_animations$getPlaytime(), ((IAnimationState)avatar).inspect_animations$getDuration(), itemState.usesBlockLight());
                    case TURN -> Animations.turnThirdPerson(poseStack, avatar.mainArm == HumanoidArm.RIGHT, ((IAnimationState)avatar).inspect_animations$getPlaytime(), ((IAnimationState)avatar).inspect_animations$getDuration(), ((IAnimationState)avatar).inspect_animations$getLoops());
                    case TOSS -> Animations.tossThirdPerson(poseStack, avatar.mainArm == HumanoidArm.RIGHT, ((IAnimationState)avatar).inspect_animations$getPlaytime(), ((IAnimationState)avatar).inspect_animations$getDuration(), ((IAnimationState)avatar).inspect_animations$getLoops());
                }
            } else if (((IAnimationState)avatar).inspect_animations$getAnimation().isTwoHanded()) return;
        }
        original.call(itemState, poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
    }

    @WrapOperation(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ArmedModel;translateToHand(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    <T extends EntityRenderState> void inspect_animations$translateToHand(ArmedModel instance, T state, HumanoidArm humanoidArm, PoseStack poseStack, Operation<Void> original) {
        if (state instanceof AvatarRenderState avatar && ((IAnimationState)avatar).inspect_animations$getAnimation().isTwoHanded()) return;
        original.call(instance, state, humanoidArm, poseStack);
    }

}
//? } else {
/*public abstract class ItemInHandLayerMixin<T extends LivingEntity, M extends EntityModel<T> & ArmedModel> extends RenderLayer<T, M> {
    public ItemInHandLayerMixin(RenderLayerParent<T, M> renderLayerParent) {
        super(renderLayerParent);
    }

    @WrapOperation(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    void inspect_animations$submitThirdPerson(ItemInHandRenderer instance, LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext itemDisplayContext, boolean rightHand, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, Operation<Void> original) {
        if (livingEntity instanceof AbstractClientPlayer player && ((IAnimationState)player).inspect_animations$getAnimation() != Animation.NONE) {
            if (player.getMainHandItem() == itemStack) {
                switch (((IAnimationState)player).inspect_animations$getAnimation()) {
                    case FLOURISH -> Animations.flourishThirdPerson(poseStack, !rightHand, ((IAnimationState)livingEntity).inspect_animations$getPlaytime(), ((IAnimationState)livingEntity).inspect_animations$getDuration(), ((IAnimationState)livingEntity).inspect_animations$getLoops());
                    case FLIP -> Animations.flipThirdPerson(poseStack, !rightHand, ((IAnimationState)livingEntity).inspect_animations$getPlaytime(), ((IAnimationState)livingEntity).inspect_animations$getDuration(), itemStack.getItem() instanceof BlockItem);
                    case TURN -> Animations.turnThirdPerson(poseStack, !rightHand, ((IAnimationState)livingEntity).inspect_animations$getPlaytime(), ((IAnimationState)livingEntity).inspect_animations$getDuration(), ((IAnimationState)livingEntity).inspect_animations$getLoops());
                    case TOSS -> Animations.tossThirdPerson(poseStack, !rightHand, ((IAnimationState)livingEntity).inspect_animations$getPlaytime(), ((IAnimationState)livingEntity).inspect_animations$getDuration(), ((IAnimationState)livingEntity).inspect_animations$getLoops());
                }
            } else if (((IAnimationState)player).inspect_animations$getAnimation().isTwoHanded()) return;
        }
        original.call(instance, livingEntity, itemStack, itemDisplayContext, rightHand, poseStack, multiBufferSource, i);
    }

    @WrapOperation(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ArmedModel;translateToHand(Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    void inspect_animations$translateToHand(ArmedModel instance, HumanoidArm humanoidArm, PoseStack poseStack, Operation<Void> original, @Local(argsOnly = true) LivingEntity livingEntity) {
        if (livingEntity instanceof AbstractClientPlayer player && ((IAnimationState)player).inspect_animations$getAnimation().isTwoHanded()) return;
        original.call(instance, humanoidArm, poseStack);
    }

}
*///? }
