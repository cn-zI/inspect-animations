package net.soundsofthesun.client;

import com.google.gson.GsonBuilder;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.soundsofthesun.Animation;

import java.util.*;

import static net.soundsofthesun.Inspect.MOD_ID;

public class InspectConfig implements ModMenuApi {

    public static final String
            TITLE = MOD_ID+".title",
            DEFAULT_ANIMATION = MOD_ID+".category.default_animation",
            DEFAULT_ANIMATION_DESCRIPTION = MOD_ID+".description.default_animation",
            ANIMATIONS = MOD_ID+".category.animations",
            ANIMATIONS_DESCRIPTION = MOD_ID+".description.animations",
            ENABLE = MOD_ID+".option.enable",
            DISABLE_DESCRIPTION = MOD_ID+".description.disable",
            DURATION = MOD_ID+".option.duration",
            DURATION_DESCRIPTION = MOD_ID+".option.duration.description",
            LOOPS = MOD_ID+".option.loop",
            LOOPS_DESCRIPTION = MOD_ID+".option.loop.description",
            EXPERIMENTAL = MOD_ID+".experimental",
            MAX_DELTA = MOD_ID+".option.max_delta",
            MAX_DELTA_DESCRIPTION = MOD_ID+".option.max_delta.description",
            CUSTOM_ITEM_ANIMATIONS = MOD_ID+".option.custom_item_animations",
            CUSTOM_ITEM_ANIMATIONS_DESCRIPTION = MOD_ID+".option.custom_item_animations.description",
            CUSTOM_ITEM_ANIMATIONS_ENABLE = MOD_ID+".option.enable_custom_item_animations",
            CUSTOM_ITEM_ANIMATIONS_ENABLE_DESCRIPTION = MOD_ID+".option.enable_custom_item_animations.description",
            CUSTOM_BLOCK_ANIMATION = MOD_ID+".option.custom_block_animations",
            CUSTOM_BLOCK_ANIMATION_DESCRIPTION = MOD_ID+".option.custom_block_animations.description",
            CUSTOM_BLOCK_ANIMATION_TOGGLE = MOD_ID+"option.custom_block_animation.selector",
            CUSTOM_BLOCK_ANIMATION_TOGGLE_DESCRIPTION = MOD_ID+"option.custom_block_animation.selector.description",
            OPEN_ITEM_TAGS_LINK = MOD_ID+".option.item_tags_link",
            ITEM_TAG_URL = "https://minecraft.wiki/w/Item_tag_(Java_Edition)"
    ;

    @SerialEntry
    public static Animation defaultAnimation = Animation.TURN;

    // Animation toggles
    @SerialEntry
    public static boolean
            none = false,
            flip = true,
            toss = true,
            turn = true,
            flourish = true;

    // Animation Durations
    @SerialEntry
    public static int
            flipDuration = Animations.defaultFlipDuration,
            tossDuration = Animations.defaultTossDuration,
            turnDuration = Animations.defaultTurnDuration,
            flourishDuration = Animations.defaultFlourishDuration;

    // Animation Loops
    @SerialEntry
    public static int
            flourishLoops = Animations.defaultFlourishLoops,
            flipLoops = Animations.defaultFlipLoops;

    // Custom Block Animations
    @SerialEntry
    public static boolean doCustomBlockAnimation = false;
    @SerialEntry
    public static Animation customBlockAnimation = Animation.NONE;

    // Custom Item Animations
    @SerialEntry
    public static boolean doCustomItemAnimations = false;
    @SerialEntry
    public static HashMap<Animation, HashSet<String>> customItemAnimations = new HashMap<>(
            Map.of(
                    Animation.NONE, new HashSet<>(),
                    Animation.FLIP, new HashSet<>(Collections.singleton("minecraft:trident")),
                    Animation.TOSS, new HashSet<>(Collections.singleton("#minecraft:axes")),
                    Animation.TURN, new HashSet<>(Collections.singleton("minecraft:netherite_sword")),
                    Animation.FLOURISH, new HashSet<>(Collections.singleton("#minecraft:swords"))
            )
    );

    public static int defaultMaxDelta = 40;
    @SerialEntry
    public static int maxDelta = defaultMaxDelta;

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> YetAnotherConfigLib.createBuilder()
                .title(tr(TITLE))
                .category(ConfigCategory.createBuilder()
                        .name(tr(TITLE))

                        .group(OptionGroup.createBuilder()
                                .name(tr(DEFAULT_ANIMATION))
                                .description(OptionDescription.of(tr(DEFAULT_ANIMATION_DESCRIPTION)))

                                .option(Option.<Animation>createBuilder()
                                        .name(tr(DEFAULT_ANIMATION))
                                        .description(OptionDescription.of(tr(DEFAULT_ANIMATION_DESCRIPTION)))
                                        .binding(Animation.TURN, () -> defaultAnimation, v -> {
                                            defaultAnimation = v;
                                            InspectClient.selectedAnimation = v;
                                        })
                                        .controller(opt -> EnumControllerBuilder.create(opt).enumClass(Animation.class)
                                                .formatValue(v -> tr(v.getTranslationKey())))
                                        .build())

                                .build())

                        .group(OptionGroup.createBuilder()
                                .name(tr(ANIMATIONS))
                                .description(OptionDescription.of(tr(ANIMATIONS_DESCRIPTION)))

                                // Turn
                                .option(LabelOption.create(tr(Animation.TURN.getTranslationKey())))
                                .option(Option.<Boolean>createBuilder()
                                        .name(tr(ENABLE).append(tr(Animation.TURN.getTranslationKey())))
                                        .description(OptionDescription.of(tr(Animation.TURN.getTranslationKey()+".description").append(Component.literal("\n\n"))
                                                .append(tr(DISABLE_DESCRIPTION))))
                                        .binding(true, () -> turn, v -> turn = v)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())

                                .option(Option.<Integer>createBuilder()
                                        .name(tr(Animation.TURN.getTranslationKey()).append(tr(DURATION)))
                                        .description(OptionDescription.of(tr(DURATION_DESCRIPTION)))
                                        .binding(Animations.defaultTurnDuration, () -> turnDuration, v -> turnDuration = v)
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(20, Animations.defaultTurnDuration*3).step(20).formatValue(val -> Component.literal(val.toString())))
                                        .build())

                                .option(SPACER)

                                // Toss
                                .option(LabelOption.create(tr(Animation.TOSS.getTranslationKey())))
                                .option(Option.<Boolean>createBuilder()
                                        .name(tr(ENABLE).append(tr(Animation.TOSS.getTranslationKey())))
                                        .description(OptionDescription.of(tr(Animation.TOSS.getTranslationKey()+".description").append(Component.literal("\n\n"))
                                                .append(tr(DISABLE_DESCRIPTION))))
                                        .binding(true, () -> toss, v -> toss = v)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())

                                .option(Option.<Integer>createBuilder()
                                        .name(tr(Animation.TOSS.getTranslationKey()).append(tr(DURATION)))
                                        .description(OptionDescription.of(tr(DURATION_DESCRIPTION)))
                                        .binding(Animations.defaultTossDuration, () -> tossDuration, v -> tossDuration = v)
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(20, Animations.defaultTossDuration*3).step(20).formatValue(val -> Component.literal(val.toString())))
                                        .build())

                                .option(SPACER)

                                // Flourish
                                .option(LabelOption.create(tr(Animation.FLOURISH.getTranslationKey())))
                                .option(Option.<Boolean>createBuilder()
                                        .name(tr(ENABLE).append(tr(Animation.FLOURISH.getTranslationKey())))
                                        .description(OptionDescription.of(tr(Animation.FLOURISH.getTranslationKey()+".description").append(Component.literal("\n\n"))
                                                .append(tr(DISABLE_DESCRIPTION))))
                                        .binding(true, () -> flourish, v -> flourish = v)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())

                                .option(Option.<Integer>createBuilder()
                                        .name(tr(Animation.FLOURISH.getTranslationKey()).append(tr(DURATION)))
                                        .description(OptionDescription.of(tr(DURATION_DESCRIPTION)))
                                        .binding(Animations.defaultFlourishDuration, () -> flourishDuration, v -> flourishDuration = v)
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(20, Animations.defaultFlourishDuration*3).step(20).formatValue(val -> Component.literal(val.toString())))
                                        .build())

                                .option(Option.<Integer>createBuilder()
                                        .name(tr(Animation.FLOURISH.getTranslationKey()).append(tr(LOOPS)))
                                        .description(OptionDescription.of(tr(LOOPS_DESCRIPTION)))
                                        .binding(Animations.defaultFlourishLoops, () -> flourishLoops, v -> flourishLoops = v)
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(1, 20).step(1).formatValue(val -> Component.literal(val.toString())))
                                        .build())

                                .option(SPACER)

                                // Flip
                                .option(LabelOption.create(tr(Animation.FLIP.getTranslationKey())))
                                .option(Option.<Boolean>createBuilder()
                                        .name(tr(ENABLE).append(tr(Animation.FLIP.getTranslationKey())))
                                        .description(OptionDescription.of(tr(Animation.FLIP.getTranslationKey()+".description").append(Component.literal("\n\n"))
                                                .append(tr(DISABLE_DESCRIPTION))))
                                        .binding(true, () -> flip, v -> flip = v)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())

                                .option(Option.<Integer>createBuilder()
                                        .name(tr(Animation.FLIP.getTranslationKey()).append(tr(DURATION)))
                                        .description(OptionDescription.of(tr(DURATION_DESCRIPTION)))
                                        .binding(Animations.defaultFlipDuration, () -> flipDuration, v -> flipDuration = v)
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(20, Animations.defaultFlipDuration*3).step(20).formatValue(val -> Component.literal(val.toString())))
                                        .build())

                                .option(Option.<Integer>createBuilder()
                                        .name(tr(Animation.FLIP.getTranslationKey()).append(tr(LOOPS)))
                                        .description(OptionDescription.of(tr(LOOPS_DESCRIPTION)))
                                        .binding(Animations.defaultFlipLoops, () -> flipLoops, v -> flipLoops = v)
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(1, 20).step(1).formatValue(val -> Component.literal(val.toString())))
                                        .build())

                                .option(SPACER)

                                // None
                                .option(LabelOption.create(tr(Animation.NONE.getTranslationKey())))
                                .option(Option.<Boolean>createBuilder()
                                        .name(tr(ENABLE).append(tr(Animation.NONE.getTranslationKey())))
                                        .description(OptionDescription.of(tr(Animation.NONE.getTranslationKey()+".description").append(Component.literal("\n\n"))
                                                .append(tr(DISABLE_DESCRIPTION))))
                                        .binding(false, () -> none, v -> none = v)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())

                                .build())

                        .build())

                .category(ConfigCategory.createBuilder()
                        .name(tr(EXPERIMENTAL))

                        // Max Delta Divisor
                        .group(OptionGroup.createBuilder()
                                .name(tr(MAX_DELTA))
                                .description(OptionDescription.of(tr(MAX_DELTA_DESCRIPTION)))

                                .option(Option.<Integer>createBuilder()
                                        .name(tr(MAX_DELTA))
                                        .description(OptionDescription.of(tr(MAX_DELTA_DESCRIPTION)))
                                        .binding(InspectConfig.defaultMaxDelta, () -> maxDelta, v -> maxDelta = v)
                                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                                .range(1, 80).step(1).formatValue(val -> Component.literal(val.toString())))
                                        .build())

                                .build())

                        // Custom Block Animation
                        .group(OptionGroup.createBuilder()
                                .name(tr(CUSTOM_BLOCK_ANIMATION))
                                .description(OptionDescription.of(tr(CUSTOM_BLOCK_ANIMATION_DESCRIPTION)))

                                .option(Option.<Boolean>createBuilder()
                                        .name(tr(CUSTOM_BLOCK_ANIMATION_TOGGLE))
                                        .description(OptionDescription.of(tr(CUSTOM_BLOCK_ANIMATION_TOGGLE_DESCRIPTION)))
                                        .binding(false, () -> doCustomBlockAnimation, v -> doCustomBlockAnimation = v)
                                        .controller(TickBoxControllerBuilder::create)

                                        .build())

                                .option(Option.<Animation>createBuilder()
                                        .name(tr(CUSTOM_BLOCK_ANIMATION))
                                        .description(OptionDescription.of(tr(CUSTOM_BLOCK_ANIMATION_DESCRIPTION)))
                                        .binding(Animation.TOSS, () -> customBlockAnimation, v -> customBlockAnimation = v)
                                        .controller(opt -> EnumControllerBuilder.create(opt).enumClass(Animation.class)
                                                .formatValue(v -> tr(v.getTranslationKey())))
                                        .build())

                                .build())

                        // Custom item animations
                        .group(OptionGroup.createBuilder()
                                .name(tr(CUSTOM_ITEM_ANIMATIONS))
                                .description(OptionDescription.of(tr(CUSTOM_ITEM_ANIMATIONS_DESCRIPTION)))

                                .option(Option.<Boolean>createBuilder()
                                        .name(tr(CUSTOM_ITEM_ANIMATIONS_ENABLE))
                                        .description(OptionDescription.of(tr(CUSTOM_ITEM_ANIMATIONS_ENABLE_DESCRIPTION)))
                                        .binding(false, () -> doCustomItemAnimations, v -> doCustomItemAnimations = v)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())

                                .option(ButtonOption.createBuilder()
                                        .name(tr(OPEN_ITEM_TAGS_LINK))
                                        .description(OptionDescription.of(Component.literal(ITEM_TAG_URL)))
                                        .text(Component.literal("minecraft.wiki"))
                                        //? if >1.20.1 {
                                        .action(((yaclScreen, option) -> ConfirmLinkScreen.confirmLinkNow(yaclScreen, ITEM_TAG_URL)))
                                        //? } else {
                                        /*.action((yaclScreen, option) -> ConfirmLinkScreen.confirmLinkNow(ITEM_TAG_URL, yaclScreen, true))
                                        *///? }
                                        .build())

                                .build())

                        .group(ListOption.<String>createBuilder()
                                .name(tr(Animation.TURN.getTranslationKey()).append(Component.literal(" ")).append(tr("stat.itemsButton")))
                                .description(OptionDescription.of(tr(CUSTOM_ITEM_ANIMATIONS_DESCRIPTION)))
                                .binding(new ArrayList<>(customItemAnimations.get(Animation.TURN)), () -> new ArrayList<>(customItemAnimations.get(Animation.TURN)), v -> customItemAnimations.put(Animation.TURN, new HashSet<>(v)))
                                .controller(StringControllerBuilder::create)
                                .initial("")
                                .build())

                        .group(ListOption.<String>createBuilder()
                                .name(tr(Animation.TOSS.getTranslationKey()).append(Component.literal(" ")).append(tr("stat.itemsButton")))
                                .description(OptionDescription.of(tr(CUSTOM_ITEM_ANIMATIONS_DESCRIPTION)))
                                .binding(new ArrayList<>(customItemAnimations.get(Animation.TOSS)), () -> new ArrayList<>(customItemAnimations.get(Animation.TOSS)), v -> customItemAnimations.put(Animation.TOSS, new HashSet<>(v)))
                                .controller(StringControllerBuilder::create)
                                .initial("")
                                .build())

                        .group(ListOption.<String>createBuilder()
                                .name(tr(Animation.FLOURISH.getTranslationKey()).append(Component.literal(" ")).append(tr("stat.itemsButton")))
                                .description(OptionDescription.of(tr(CUSTOM_ITEM_ANIMATIONS_DESCRIPTION)))
                                .binding(new ArrayList<>(customItemAnimations.get(Animation.FLOURISH)), () -> new ArrayList<>(customItemAnimations.get(Animation.FLOURISH)), v -> customItemAnimations.put(Animation.FLOURISH, new HashSet<>(v)))
                                .controller(StringControllerBuilder::create)
                                .initial("")
                                .build())

                        .group(ListOption.<String>createBuilder()
                                .name(tr(Animation.FLIP.getTranslationKey()).append(Component.literal(" ")).append(tr("stat.itemsButton")))
                                .description(OptionDescription.of(tr(CUSTOM_ITEM_ANIMATIONS_DESCRIPTION)))
                                .binding(new ArrayList<>(customItemAnimations.get(Animation.FLIP)), () -> new ArrayList<>(customItemAnimations.get(Animation.FLIP)), v -> customItemAnimations.put(Animation.FLIP, new HashSet<>(v)))
                                .controller(StringControllerBuilder::create)
                                .initial("")
                                .build())

                        .group(ListOption.<String>createBuilder()
                                .name(tr(Animation.NONE.getTranslationKey()).append(Component.literal(" ")).append(tr("stat.itemsButton")))
                                .description(OptionDescription.of(tr(CUSTOM_ITEM_ANIMATIONS_DESCRIPTION)))
                                .binding(new ArrayList<>(customItemAnimations.get(Animation.NONE)), () -> new ArrayList<>(customItemAnimations.get(Animation.NONE)), v -> customItemAnimations.put(Animation.NONE, new HashSet<>(v)))
                                .controller(StringControllerBuilder::create)
                                .initial("")
                                .build())

                        .build())

                .save(InspectConfig::save)
                .build()
                .generateScreen(parent);
    }



    public static final LabelOption SPACER = LabelOption.create(Component.literal(""));

    public static void save() {
        if (Minecraft.getInstance().player != null && InspectClient.isInspecting) InspectClient.cancelAnimation(Minecraft.getInstance().player);
        HANDLER.save();
    }

    public static ConfigClassHandler<InspectConfig> HANDLER = ConfigClassHandler.createBuilder(InspectConfig.class)
            //? if >=1.21.1 {
            .id(Identifier.fromNamespaceAndPath(MOD_ID, MOD_ID+"_config"))
            //? } else if <=1.20.4 {
            /*.id(new Identifier(MOD_ID, MOD_ID+"_config"))
            *///? }
            .serializer(config ->
                    GsonConfigSerializerBuilder.create(config)
                            .setPath(FabricLoader.getInstance().getConfigDir().resolve(MOD_ID+".json5"))
                            .appendGsonBuilder(GsonBuilder::setPrettyPrinting)
                            .setJson5(true)
                            .build()
            ).build();

    MutableComponent tr(String key) {
        return Component.translatable(key);
    }

}
