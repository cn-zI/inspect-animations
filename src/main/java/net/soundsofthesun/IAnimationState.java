package net.soundsofthesun;

public interface IAnimationState {

    Animation inspect_animations$getAnimation();
    void inspect_animations$setAnimation(Animation a);

    long inspect_animations$getPlaytime();
    void inspect_animations$setPlaytime(long a);

    int inspect_animations$getDuration();
    void inspect_animations$setDuration(int i);

    int inspect_animations$getLoops();
    void inspect_animations$setLoops(int i);

    int inspect_animations$getMaxLoops();
    void inspect_animations$setMaxLoops(int i);

}
