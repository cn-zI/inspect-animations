package net.soundsofthesun.client.mixin.states;

import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.11 {

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.soundsofthesun.Animation;
import net.soundsofthesun.IAnimationState;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin extends HumanoidRenderState implements IAnimationState {

    @Unique
    Animation inspect_animations$animation = Animation.NONE;

    @Override
    public Animation inspect_animations$getAnimation() {
        return inspect_animations$animation;
    }

    @Override
    public void inspect_animations$setAnimation(Animation a) {
        inspect_animations$animation = a;
    }

    @Unique
    long inspect_animations$playtime = 0;

    @Override
    public long inspect_animations$getPlaytime() {
        return inspect_animations$playtime;
    }

    @Override
    public void inspect_animations$setPlaytime(long a) {
        inspect_animations$playtime = a;
    }

    @Unique
    int inspect_animations$duration = 0;

    @Override
    public int inspect_animations$getDuration() {
        return inspect_animations$duration;
    }

    @Override
    public void inspect_animations$setDuration(int i) {
        inspect_animations$duration = i;
    }

    @Unique
    int inspect_animations$loops = 0;

    @Override
    public int inspect_animations$getLoops() {
        return inspect_animations$loops;
    }

    @Override
    public void inspect_animations$setLoops(int i) {
        inspect_animations$loops = i;
    }

    @Unique
    int inspect_animations$maxLoops = 0;

    @Override
    public int inspect_animations$getMaxLoops() {
        return inspect_animations$maxLoops;
    }

    @Override
    public void inspect_animations$setMaxLoops(int i) {
        inspect_animations$maxLoops = i;
    }
}
//? } else {
/*import net.minecraft.client.Minecraft;
@Mixin(Minecraft.class)
public abstract class AvatarRenderStateMixin {}
*///? }
