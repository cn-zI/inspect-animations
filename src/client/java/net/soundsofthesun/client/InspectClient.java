package net.soundsofthesun.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.soundsofthesun.*;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

//? if >=26.1 {
	import net.fabricmc.fabric.api.event.player.ItemEvents;
	import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
	import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//? } else  {
	/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
	//? if >=1.21.11 {
		import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
		import net.minecraft.world.InteractionResult;
	//? } else {
		/^import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
		import net.minecraft.world.InteractionResultHolder;
		^///? }
*///? }
//? if <=1.20.4 {

//? }

import static net.soundsofthesun.Inspect.MOD_ID;
import static net.soundsofthesun.Inspect.log;

public class InspectClient implements ClientModInitializer {

	public static Animation selectedAnimation = Animation.NONE;
	public static boolean isInspecting = false;
	static long deltaTime = 0;
	static long lastTime = 0;
	static boolean handshake = false;
	public static HashMap<String, TagKey<Item>> cachedTags = new HashMap<>();

	//? if >=1.21.11 {
	KeyMapping.Category CATEGORY = KeyMapping.Category.register(Inspect.id("inspect_category"));
	//? }

	// Key bindings
	KeyMapping inspectKey;
	KeyMapping modKey;
	KeyMapping turnKey;
	KeyMapping tossKey;
	KeyMapping flipKey;
	KeyMapping randomKey;

	public InspectClient() {
		//? if >=26.1 {
		inspectKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key."+Inspect.MOD_ID+".inspect", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
		modKey = KeyMappingHelper.registerKeyMapping(new KeyMapping( "key."+Inspect.MOD_ID+".mod", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_SHIFT, CATEGORY));
		turnKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key."+Inspect.MOD_ID+".turn", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY));
		tossKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key."+Inspect.MOD_ID+".toss", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY));
		flipKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key."+Inspect.MOD_ID+".flip", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
		randomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key."+Inspect.MOD_ID+".random", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, CATEGORY));
		//? } else if >=1.21.11 {
		/*inspectKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".inspect", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
		modKey = KeyBindingHelper.registerKeyBinding(new KeyMapping( "key."+Inspect.MOD_ID+".mod", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_SHIFT, CATEGORY));
		turnKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".turn", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY));
		tossKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".toss", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY));
		flipKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".flip", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
		randomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".random", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, CATEGORY));
		*///? } else {
		/*inspectKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".inspect", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "inspect_category"));
		modKey = KeyBindingHelper.registerKeyBinding(new KeyMapping( "key."+Inspect.MOD_ID+".mod", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_SHIFT, "inspect_category"));
		turnKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".turn", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "inspect_category"));
		tossKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".toss", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "inspect_category"));
		flipKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".flip", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "inspect_category"));
		randomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key."+Inspect.MOD_ID+".random", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "inspect_category"));
		*///? }
	}

	static void sendPayload(int playerId, int animationId, int duration, int loops) {
		if (handshake) {
			//? if >=1.21.1 {
			ClientPlayNetworking.send(new AnimationPayload(playerId, animationId, duration, loops));
			//? } else if <=1.20.4 {
			/*log.debug("Sending animation payload to server");
			ClientPlayNetworking.send(AnimationPayload.ANIMATION_ID, new AnimationPayload(playerId, animationId, duration, loops).getBuf());
			*///? }
		}
	}

	static void sendAnimation(LocalPlayer player) {
		Animations.lastHeldItem = player.getItemInHand(InteractionHand.MAIN_HAND);
		ItemStack item = player.getItemInHand(InteractionHand.MAIN_HAND);
		if (item.isEmpty() || player.isUsingItem()) return;
		if (InspectConfig.doCustomBlockAnimation && item.getItem() instanceof BlockItem) selectedAnimation = InspectConfig.customBlockAnimation;
		else Animations.checkCustomItemAnimation(item);
		
		// 复用带参数的方法
		sendAnimation(player, selectedAnimation);
	}

	// 【修复点】：补充 26.3 的直接触发方法，同步物品，防止卡顿
	static void sendAnimation(LocalPlayer player, Animation animation) {
		Animations.lastHeldItem = player.getItemInHand(InteractionHand.MAIN_HAND);
		ItemStack item = player.getItemInHand(InteractionHand.MAIN_HAND);
		if (item.isEmpty() || player.isUsingItem()) return;

		switch (animation) {
			case TOSS -> {
				isInspecting = true;
				sendPayload(player.getId(), animation.getId(), InspectConfig.tossDuration, Animations.tossLoops);
				setPlayerAnimationState(player, animation, InspectConfig.tossDuration, Animations.tossLoops);
			}
			case TURN -> {
				isInspecting = true;
				sendPayload(player.getId(), animation.getId(), InspectConfig.turnDuration, Animations.turnLoops);
				setPlayerAnimationState(player, animation, InspectConfig.turnDuration, Animations.turnLoops);
			}
			case FLIP -> {
				isInspecting = true;
				sendPayload(player.getId(), animation.getId(), InspectConfig.flipDuration, InspectConfig.flipLoops-1);
				setPlayerAnimationState(player, animation, InspectConfig.flipDuration, InspectConfig.flipLoops-1);
			}
			case FLOURISH -> {
				// 已经被彻底禁用了，什么都不做
			}
		}
	}

	// 【修复点】：随机动画没有对应的枚举常量（它不参与网络协议），
	// 因此在这里从已启用的动画中挑一个再交给上面的方法发送。
	static void sendRandomAnimation(LocalPlayer player) {
		List<Animation> candidates = Arrays.asList(Animation.TURN, Animation.TOSS, Animation.FLIP)
				.stream().filter(Animations::isEnabled).toList();
		if (candidates.isEmpty()) {
			log.debug("Random animation skipped: no enabled animation");
			return;
		}
		sendAnimation(player, candidates.get(player.getRandom().nextInt(candidates.size())));
	}

	static void cancelAnimation(LocalPlayer player) {
		setPlayerAnimationState(player, Animation.NONE, 0, 0);
		sendPayload(player.getId(), Animation.NONE.getId(), 0, 0);
		isInspecting = false;
	}

	static void setPlayerAnimationState(AbstractClientPlayer player, Animation animation, int duration, int loops) {
		((IAnimationState)player).inspect_animations$setAnimation(animation);
		((IAnimationState)player).inspect_animations$setPlaytime(0);
		((IAnimationState)player).inspect_animations$setDuration(duration);
		((IAnimationState)player).inspect_animations$setLoops(0);
		((IAnimationState)player).inspect_animations$setMaxLoops(loops);
	}

	public static void resetPlayerAnimationState(AbstractClientPlayer player) {
		((IAnimationState)player).inspect_animations$setAnimation(Animation.NONE);
		((IAnimationState)player).inspect_animations$setPlaytime(0);
		((IAnimationState)player).inspect_animations$setDuration(0);
		((IAnimationState)player).inspect_animations$setLoops(0);
		((IAnimationState)player).inspect_animations$setMaxLoops(0);
	}

	public static void tickAnimations(AbstractClientPlayer player) {
		if (((IAnimationState)player).inspect_animations$getAnimation() == Animation.NONE) return;
		if (((IAnimationState)player).inspect_animations$getPlaytime() >= ((IAnimationState)player).inspect_animations$getDuration()) {
			((IAnimationState)player).inspect_animations$setPlaytime(0);
			((IAnimationState)player).inspect_animations$setLoops(((IAnimationState)player).inspect_animations$getLoops()+1);
		} else {
			((IAnimationState)player).inspect_animations$setPlaytime(((IAnimationState)player).inspect_animations$getPlaytime()+deltaTime);
		}
	}

	@Override
	public void onInitializeClient() {

		// Config
		InspectConfig.HANDLER.load();
		selectedAnimation = InspectConfig.defaultAnimation;

		// Cancel animations when using item
		//? if >=26.1 {
		ItemEvents.USE_ON.register(ctx -> { if (isInspecting && ctx.getPlayer() instanceof LocalPlayer player) cancelAnimation(player); return null; });
		ItemEvents.USE.register((l, p, h) -> { if (isInspecting && p instanceof LocalPlayer player) cancelAnimation(player); return null; });
		//? } else {
		/*UseItemCallback.EVENT.register((p, level, hand) -> {
			if (isInspecting && p instanceof LocalPlayer player) cancelAnimation(player);
			//? if >=1.21.11 {
			return InteractionResult.PASS;
			//? } else {
			/^return InteractionResultHolder.pass(ItemStack.EMPTY);
			^///? }
        });
		*///? }

		ClientPreAttackCallback.EVENT.register((m, player, i) -> { if (isInspecting) cancelAnimation(player); return false; });

		// Receive player animation packet from server
		//? if >=1.21.1 {
		ClientPlayNetworking.registerGlobalReceiver(AnimationPayload.TYPE, (payload, context) -> {
			ClientLevel level = context.client().level;
			if (level == null) return;
			if (level.getEntity(payload.entityId()) instanceof AbstractClientPlayer player) {
				Inspect.log.debug("Client received animation payload for {}", player.getName().getString());
				setPlayerAnimationState(player, Animation.getById(payload.animation()), payload.duration(), payload.loops());
			}
		//? } else if <=1.20.4 {
		/*ClientPlayNetworking.registerGlobalReceiver(AnimationPayload.ANIMATION_ID, (client, handler, buf, responseSender) -> {
			ClientLevel level = client.level;
			AnimationPayload payload = AnimationPayload.readBuf(buf);
			client.execute(() -> {
				if (level == null) return;
				if (level.getEntity(payload.entityId()) instanceof AbstractClientPlayer player) {
					log.debug("Client received animation payload for {}", player.getName().getString());
					setPlayerAnimationState(player, Animation.getById(payload.animation()), payload.duration(), payload.loops());
				}
			});
		*///? }
		});

		//? if >=26.1 {
			LevelRenderEvents.END_MAIN.register(l -> {
		//? } else if >= 1.21.11 {
			/*WorldRenderEvents.END_MAIN.register(l -> {
		*///? } else {
			/*WorldRenderEvents.END.register(l -> {
		*///? }
			// Set delta time
			long start = System.currentTimeMillis();
			if (lastTime == 0) {
				lastTime = start;
				deltaTime = 1;
			} else {
				deltaTime = Math.min(start-lastTime, InspectConfig.maxDelta);
				lastTime = start;
			}

			// Handle animations for local player
			LocalPlayer player = Minecraft.getInstance().player;
			if (player == null) return;
			if (!isInspecting || ((IAnimationState)player).inspect_animations$getAnimation() == Animation.NONE) return;
			ItemStack item = player.getItemInHand(InteractionHand.MAIN_HAND);
			if (item != Animations.lastHeldItem || item.isEmpty()) {
				Animations.lastHeldItem = item;
				cancelAnimation(player);
				return;
			}
			tickAnimations(player);
			if (((IAnimationState)player).inspect_animations$getLoops() > ((IAnimationState)player).inspect_animations$getMaxLoops()) {
				resetPlayerAnimationState(player);
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
			if (minecraft.player == null) return;

			// 【修复点】：恢复 4~8 键的独立快捷键注册和触发
			while (turnKey.consumeClick()) { sendAnimation(minecraft.player, Animation.TURN); }
			while (tossKey.consumeClick()) { sendAnimation(minecraft.player, Animation.TOSS); }
			while (flipKey.consumeClick()) { sendAnimation(minecraft.player, Animation.FLIP); }
			while (randomKey.consumeClick()) { sendRandomAnimation(minecraft.player); }

			while (inspectKey.consumeClick()) {
				if (modKey.isDown()) {
					// Cycle through animations when the mod key is held down
					selectedAnimation = Animations.cycle(selectedAnimation);
					//? if >=26.1 {
						minecraft.player.sendOverlayMessage(Component.translatable("text."+MOD_ID+".switch_animation").append(Component.translatable(selectedAnimation.getTranslationKey())));
					//? } else {
						/*minecraft.player.displayClientMessage(Component.translatable("text."+MOD_ID+".switch_animation").append(Component.translatable(selectedAnimation.getTranslationKey())), true);
					*///? }
					if (isInspecting) cancelAnimation(minecraft.player);
					log.debug("Reset: Selected Animation Changed");
				} else {
					ItemStack item = minecraft.player.getItemInHand(InteractionHand.MAIN_HAND);
					if (item.isEmpty()) return;
					Animations.lastHeldItem = item;
					sendAnimation(minecraft.player);
					log.debug("Send Animation: Inspect Key Pressed");
				}
			}
		});

		// Client receiver for handshake payload
		//? if >=1.21.1 {
		ClientPlayNetworking.registerGlobalReceiver(HandshakePayload.TYPE, (payload, ctx) -> {
			log.debug("Client received handshake from server");
			handshake = payload.bl();
		 //? } else if <=1.20.4 {
		/*ClientPlayNetworking.registerGlobalReceiver(HandshakePayload.HANDSHAKE_ID, (client, handler, buf, responseSender) -> {
			HandshakePayload payload = HandshakePayload.readBuf(buf);
			client.execute(() -> {
				log.debug("Client received handshake from server");
				handshake = payload.bl();
			});
		*///? }
		});

		ClientPlayConnectionEvents.DISCONNECT.register((listener, mc) -> {
			log.debug("Disconnecting from server: resetting handshake");
			handshake = false;
		});

		// Build cache of item tags for custom item animations
		Arrays.stream(ItemTags.class.getFields()).forEach(field -> {
			if (field.getType() == TagKey.class) {
				try {
					@SuppressWarnings("unchecked")
					TagKey<Item> key = (TagKey<Item>) field.get(null);
					cachedTags.put(key.location().toString(), key);
				} catch (IllegalAccessException e) {
					Inspect.log.error("Could not get field while loading tags: {}", field);
					throw new RuntimeException(e);
				}
			}
		});
		Inspect.log.info("Cached vanilla tags: {}", cachedTags.size());

	}

}