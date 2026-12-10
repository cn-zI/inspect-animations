package net.soundsofthesun;

import net.minecraft.util.StringRepresentable;

public enum Animation implements StringRepresentable {
    NONE(0, "none"),
    TURN(1, "flip"),
    TOSS(2, "toss"),
    FLIP(3, "turn"),
    FLOURISH(4, "flourish");

    private final int id;
    private final String name;

    Animation(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public boolean isTwoHanded() {
        // ========================================================================
        // 【修改点 1】：强制返回 false，彻底剥夺 FLOURISH 隐藏副手的能力！
        // 原代码：return this == FLOURISH;
        // ========================================================================
        return false; 
    }

    public int getId() {
        return this.id;
    }

    public static Animation getById(int id) {
        // ========================================================================
        // 【修改点 2】：拦截 ID 为 4 (FLOURISH) 的动画，直接返回 NONE (无动作)。
        // 这样不管别人发什么包过来，你的客户端都会当作什么都没发生。
        // ========================================================================
        if (id == 4) {
            return NONE;
        }
        
        for (Animation animation : Animation.values()) if (animation.id == id) return animation;
        return NONE;
    }

    public String getSerializedName() {
        return this.name;
    }

    public String getTranslationKey() {
        return Inspect.MOD_ID+".animation."+getSerializedName();
    }
}