package net.soundsofthesun.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.soundsofthesun.IAnimationState;
import net.soundsofthesun.client.Animations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.11 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import com.llamalad7.mixinextras.sugar.Local;
//? } else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemDisplayContext;
*///? }

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

	//? if >=1.21.11 {
	@WrapOperation(method = "renderItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
	void inspect_animations$submitFirstPerson(ItemStackRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, int outlineColor, Operation<Void> original, @Local(argsOnly = true) LivingEntity mob, @Local(argsOnly = true) ItemStack itemStack) {
		if (mob instanceof LocalPlayer player) {
	//? } else {
	/*@WrapOperation(method = "renderItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V"))
	void inspect_animations$submitFirstPerson(ItemRenderer instance, LivingEntity mob, ItemStack itemStack, ItemDisplayContext itemDisplayContext, boolean rightHand, PoseStack poseStack, MultiBufferSource multiBufferSource, Level level, int i, int overlay, int id, Operation<Void> original) {
		if (mob instanceof LocalPlayer player && (itemDisplayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || itemDisplayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)) {
	*///? }
			if (player.getMainHandItem() == itemStack) {
				switch (((IAnimationState)player).inspect_animations$getAnimation()) {
					case NONE -> {}
					case FLOURISH -> Animations.flourishFirstPerson(poseStack, player.getMainArm() == HumanoidArm.RIGHT, ((IAnimationState)player).inspect_animations$getPlaytime(), ((IAnimationState)player).inspect_animations$getDuration(), ((IAnimationState)player).inspect_animations$getLoops());
					case FLIP -> Animations.flipFirstPerson(poseStack, ((IAnimationState)player).inspect_animations$getPlaytime(), ((IAnimationState)player).inspect_animations$getDuration());
					case TURN -> Animations.turnFirstPerson(poseStack, player.getMainArm() == HumanoidArm.RIGHT, ((IAnimationState)player).inspect_animations$getPlaytime(), ((IAnimationState)player).inspect_animations$getDuration(), ((IAnimationState)player).inspect_animations$getLoops());
					case TOSS -> Animations.tossFirstPerson(poseStack, player.getMainArm() == HumanoidArm.RIGHT, ((IAnimationState)player).inspect_animations$getPlaytime(), ((IAnimationState)player).inspect_animations$getDuration(), ((IAnimationState)player).inspect_animations$getLoops());
				}
			} else if (((IAnimationState)player).inspect_animations$getAnimation().isTwoHanded()) return;
		}
		//? if >=1.21.11 {
		original.call(state, poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
		//? } else {
		/*original.call(instance, mob, itemStack, itemDisplayContext, rightHand, poseStack, multiBufferSource, level, i, overlay, id);
		*///? }
	}

}