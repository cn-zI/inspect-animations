package net.soundsofthesun.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.IdentifierException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.soundsofthesun.Animation;
import net.soundsofthesun.Inspect;

import java.util.HashSet;

import static net.soundsofthesun.Inspect.MOD_ID;

public class Animations {

    public static Animation cycle(Animation animation) {
        Animation anim = Animation.getById(animation.getId()+1);
        boolean hasEnabled = isEnabled(anim);
        if (!hasEnabled) {
            for (Animation a : Animation.values()) {
                if (isEnabled(a)) {
                    hasEnabled = true;
                    break;
                }
            }
            if (!hasEnabled) return Animation.NONE;
        }
        while (!isEnabled(anim)) anim = Animation.getById(anim.getId()+1);
        return anim;
    }

    public static boolean isEnabled(Animation animation) {
        return switch (animation) {
            case NONE -> InspectConfig.none;
            case FLIP -> InspectConfig.flip;
            case TOSS -> InspectConfig.toss;
            case TURN -> InspectConfig.turn;
            case FLOURISH -> InspectConfig.flourish;
        };
    }

    static void checkCustomItemAnimation(ItemStack item) {
        if (!InspectConfig.doCustomItemAnimations) return;
        if (lastValidItem == item) return;
        //? if >=26.1 {
        String itemId = item.typeHolder().unwrapKey().orElseThrow().identifier().toString();
         //? } else if >= 1.21.11 {
        /*String itemId = item.getItemHolder().unwrapKey().orElseThrow().identifier().toString();
        *///? } else {
        /*String itemId = item.getItemHolder().unwrapKey().orElseThrow().location().toString();
        *///? }
        if (!InspectConfig.customItemAnimations.get(InspectClient.selectedAnimation).contains(itemId)) {
            // Check animations for specific items
            for (Animation animation : InspectConfig.customItemAnimations.keySet()) {
                if (InspectConfig.customItemAnimations.get(animation).contains(itemId)) {
                    InspectClient.selectedAnimation = animation;
                    lastValidItem = item;
                    return;
                }
            }
            // Check animations for tags
            for (Animation animation : InspectConfig.customItemAnimations.keySet()) {
                for (String id : InspectConfig.customItemAnimations.get(animation)) {
                    if (!id.startsWith("#")) continue;
                    String tagId = id.substring(1);
                    // Check cached tags for an animation
                    if (InspectClient.cachedTags.containsKey(tagId)) {
                        if (item.is(InspectClient.cachedTags.get(tagId))) {
                            InspectClient.selectedAnimation = animation;
                            lastValidItem = item;
                            return;
                        }
                    }
                    // Create a new tag, add it to the cache, and check for an animation
                    else {
                        try {
                            //? if >=1.21.1 {
                            TagKey<Item> tag = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.parse(tagId));
                            //? } else {
                            /*TagKey<Item> tag = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.tryParse(tagId));
                            *///? }
                            InspectClient.cachedTags.put(tagId, tag);
                            Inspect.log.info("Found and cached new tag: {}", id);
                            if (item.is(tag)) {
                                InspectClient.selectedAnimation = animation;
                                lastValidItem = item;
                                return;
                            }
                        } catch (IdentifierException e) {
                            Inspect.log.error(e.getLocalizedMessage());
                            Inspect.log.error("Invalid tag identifier, removing from list: {}", tagId);
                            HashSet<String> updatedSet = new HashSet<>(InspectConfig.customItemAnimations.get(animation));
                            updatedSet.remove(id);
                            InspectConfig.customItemAnimations.put(animation, updatedSet);
                            InspectConfig.HANDLER.save();
                            return;
                        }
                    }
                }
            }
        }
    }


    static ItemStack lastHeldItem = ItemStack.EMPTY;
    static ItemStack lastValidItem = ItemStack.EMPTY;


    public static final int defaultFlourishDuration = 800;
    static final int defaultFlourishLoops = 5;

    public static void flourishFirstPerson(PoseStack pose, boolean rightHand, long playtime, int duration, int loops) {
        float percent = (float) playtime / duration;
        float axisAngle = lerp(0, 360, percent);
        pose.translate(ease(loops%2==0 ? percent : 1-percent)*(rightHand ? -1.25F : 1.25F), 0, 0);
        pose.mulPose(Axis.XP.rotationDegrees(axisAngle));
    }

    public static void flourishThirdPerson(PoseStack pose, boolean rightHand, long playtime, int duration, int loops) {
        float percent = (float) playtime / duration;
        float axisAngle = (float) (ease(percent)*360F);
        if (loops%2!=0) percent = 1-percent;

        if (rightHand) {
            // translate to hand
            pose.translate(0.33, 0.40, 0.5);
            pose.mulPose(Axis.XP.rotationDegrees(70));

            pose.translate(ease(percent)*-0.79F, 0, 0);
            pose.mulPose(Axis.XP.rotationDegrees(axisAngle));
            pose.mulPose(Axis.YP.rotationDegrees(-21F+(float) (ease(percent)*42F)));
        } else {
            // translate to hand
            pose.translate(-0.33, 0.40, 0.5);
            pose.mulPose(Axis.XP.rotationDegrees(70));

            pose.translate(ease(percent)*0.79F, 0, 0);
            pose.mulPose(Axis.XP.rotationDegrees(axisAngle));
            pose.mulPose(Axis.YP.rotationDegrees(21F+(float) (ease(percent)*-42F)));
        }

    }


    public static final int defaultFlipDuration = 600;
    static final int defaultFlipLoops = 1;

    public static void flipFirstPerson(PoseStack pose, long playtime, int duration) {
        float axisAngle = lerp(0, 360, (float) playtime / duration);
        pose.mulPose(Axis.XP.rotationDegrees(axisAngle));
    }

    public static void flipThirdPerson(PoseStack pose, boolean rightHand, long playtime, int duration, boolean block) {
        float axisAngle = lerp(0, 360, (float) playtime / duration);
        pose.mulPose(Axis.XP.rotationDegrees(axisAngle));
        pose.translate(block ? 0 : rightHand ? 0.125F : -0.125F, block ? -0.125 : 0.0625, block ? 0 : -0.125);
    }


    public static final int defaultTurnDuration = 600;
    public static final int turnLoops = 6;
    static final int
            x1 = -5, x2 = 0,
            y1 = -25, y2 = 55,
            z1 = 75, z2 = -35;

    public static void turnFirstPerson(PoseStack pose, boolean rightHand, long playtime, int duration, int loop) {
        float percent = (float) playtime / duration;
        Axis x = rightHand ? Axis.XP : Axis.XN;
        Axis y = rightHand ? Axis.YP : Axis.YN;
        Axis z = rightHand ? Axis.ZP : Axis.ZN;
        if (loop < 1) {
            pose.mulPose(x.rotationDegrees(lerp(0, x1, percent)));
            pose.mulPose(y.rotationDegrees(lerp(0, y1, percent)));
            pose.mulPose(z.rotationDegrees(lerp(0, z1, percent)));
            pose.translate(0, lerp(0, 0.1F, percent), 0);
        } else if (loop < 3) {
            pose.mulPose(x.rotationDegrees(x1));
            pose.mulPose(y.rotationDegrees(y1));
            pose.mulPose(z.rotationDegrees(z1));
            pose.translate(0, 0.1F, 0);
        } else if (loop < 4) {
            pose.mulPose(x.rotationDegrees(lerp(x1, x2, percent)));
            pose.mulPose(y.rotationDegrees(lerp(y1, y2, percent)));
            pose.mulPose(z.rotationDegrees(lerp(z1, z2, percent)));
            pose.translate(0, 0.1F, 0);
        } else if (loop < 6) {
            pose.mulPose(x.rotationDegrees(x2));
            pose.mulPose(y.rotationDegrees(y2));
            pose.mulPose(z.rotationDegrees(z2));
            pose.translate(0, 0.1F, 0);
        } else if (loop < 7) {
            pose.mulPose(x.rotationDegrees(x2));
            pose.mulPose(y.rotationDegrees(lerp(y2, 0, percent)));
            pose.mulPose(z.rotationDegrees(lerp(z2, 0, percent)));
            pose.translate(0, lerp(0.1F, 0, percent), 0);
        }
    }

    public static void turnThirdPerson(PoseStack pose, boolean rightHand, long playtime, int duration, int loop) {
        float percent = (float) playtime / duration;
        Axis x = rightHand ? Axis.XP : Axis.XN;
        Axis y = rightHand ? Axis.YP : Axis.YN;
        Axis z = rightHand ? Axis.ZP : Axis.ZN;
        if (loop < 1) {
            pose.translate(0, lerp(0, -0.1F, percent), 0);
            pose.mulPose(x.rotationDegrees(lerp(0, x1, percent)));
            pose.mulPose(y.rotationDegrees(lerp(0, y1, percent)));
            pose.mulPose(z.rotationDegrees(lerp(0, z1, percent)));
        } else if (loop < 3) {
            pose.translate(0, -0.1F, 0);
            pose.mulPose(x.rotationDegrees(x1));
            pose.mulPose(y.rotationDegrees(y1));
            pose.mulPose(z.rotationDegrees(z1));
        } else if (loop < 4) {
            pose.translate(0, lerp(-0.1F, 0, percent), 0);
            pose.mulPose(x.rotationDegrees(lerp(x1, x2, percent)));
            pose.mulPose(y.rotationDegrees(lerp(y1, y2, percent)));
            pose.mulPose(z.rotationDegrees(lerp(z1, z2, percent)));
        } else if (loop < 6) {
            pose.mulPose(x.rotationDegrees(x2));
            pose.mulPose(y.rotationDegrees(y2));
            pose.mulPose(z.rotationDegrees(z2));
        } else if (loop < 7) {
            pose.mulPose(x.rotationDegrees(x2));
            pose.mulPose(y.rotationDegrees(lerp(y2, 0, percent)));
            pose.mulPose(z.rotationDegrees(lerp(z2, 0, percent)));
        }
    }


    public static final int defaultTossDuration = 600;
    public static final int tossLoops = 1;

    public static void tossFirstPerson(PoseStack pose, boolean rightHand, long playtime, int duration, int loops) {
        float height = (float) ease((double) playtime / duration);
        pose.translate(0, loops < tossLoops ? height : 1-height, 0);
        float axisAngle = lerp(0, 360, (float) playtime / duration);
        pose.mulPose((rightHand ? Axis.XP : Axis.XN).rotationDegrees(axisAngle));
        pose.mulPose((rightHand ? Axis.YP : Axis.YN).rotationDegrees(axisAngle));
    }

    public static void tossThirdPerson(PoseStack pose, boolean rightHand, long playtime, int duration, int loops) {
        float height = (float) ease((double) playtime / duration);
        pose.translate(0, loops < tossLoops ? height : 1-height, 0);
        float axisAngle = lerp(0, 360, (float) playtime / duration);
        pose.mulPose((rightHand ? Axis.XN : Axis.XP).rotationDegrees(axisAngle));
        pose.mulPose((rightHand ? Axis.YN : Axis.YP).rotationDegrees(axisAngle));
    }

    public static float lerp(float start, float end, float fraction) {
        return start + fraction * (end - start);
    }

    static double ease(double t) {
        return t < 0.5 ? 8 * t * t * t * t : 1 - Math.pow(-2 * t + 2, 4) / 2;
    }

}
