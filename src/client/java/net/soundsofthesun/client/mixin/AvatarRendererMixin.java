package net.soundsofthesun.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.soundsofthesun.Animation;
import net.soundsofthesun.IAnimationState;
import net.soundsofthesun.client.InspectClient;
import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.11 {
import net.minecraft.world.entity.Avatar;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.client.model.player.PlayerModel;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.soundsofthesun.IAnimationState;
import net.soundsofthesun.client.InspectClient;
//? } else {
/*import net.minecraft.client.renderer.entity.player.PlayerRenderer;
*///? }

//? if >=1.21.11 {
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin<AvatarlikeEntity extends Avatar & ClientAvatarEntity> extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {
    public AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadow) {
        super(context, model, shadow);
    }

    @WrapMethod(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V")
    void inspect_animations$extractRenderState(AvatarlikeEntity entity, AvatarRenderState state, float partialTicks, Operation<Void> original) {
        original.call(entity, state, partialTicks);

        if (entity instanceof ClientMannequin) return;//TODO mannequin support would be cool :D

        ((IAnimationState)state).inspect_animations$setAnimation(((IAnimationState)entity).inspect_animations$getAnimation());
        if (entity instanceof RemotePlayer player) {
            InspectClient.tickAnimations(player);
            if (((IAnimationState)player).inspect_animations$getLoops() > ((IAnimationState)player).inspect_animations$getMaxLoops()) {
                InspectClient.resetPlayerAnimationState(player);
            }
        }
        ((IAnimationState)state).inspect_animations$setPlaytime(((IAnimationState)entity).inspect_animations$getPlaytime());
        ((IAnimationState)state).inspect_animations$setDuration(((IAnimationState)entity).inspect_animations$getDuration());
        ((IAnimationState)state).inspect_animations$setLoops(((IAnimationState)entity).inspect_animations$getLoops());

        ((IAnimationState)state).inspect_animations$setMaxLoops(((IAnimationState)entity).inspect_animations$getMaxLoops());
    }

//? } else {
/*@Mixin(PlayerRenderer.class)
public abstract class AvatarRendererMixin {

    @WrapMethod(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    void inspect_animations$render(AbstractClientPlayer abstractClientPlayer, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, Operation<Void> original) {
        original.call(abstractClientPlayer, f, g, poseStack, multiBufferSource, i);
        if (abstractClientPlayer instanceof RemotePlayer player) {
            InspectClient.tickAnimations(player);
            if (((IAnimationState)player).inspect_animations$getLoops() > ((IAnimationState)player).inspect_animations$getMaxLoops()) {
                InspectClient.resetPlayerAnimationState(player);
            }
        }
    }

*///? }

}
