package net.soundsofthesun;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//? if <1.21.11 {
/*import net.minecraft.world.level.GameRules;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
*///? }
//? if >=1.21.11 {
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//? } else if >= 1.21.1 {
/*import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.world.level.GameRules;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
*///? } else if <=1.20.4 {

//? }

public class Inspect implements ModInitializer {
	public static final String MOD_ID = "inspect-animations";
	public static final Logger log = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		//? if >=1.21.1 {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
		//? } else if <=1.20.4 {
		/*return new Identifier(MOD_ID, path);
		*///? }
	}

	// Gamerules
	//? if >=1.21.11 {
	public static final GameRule<Integer> INSPECT_RADIUS = GameRuleBuilder.forInteger(100).category(GameRuleCategory.PLAYER).buildAndRegister(Identifier.fromNamespaceAndPath(MOD_ID, "inspect_radius"));
	//? } else {
	/*public static final GameRules.Key<GameRules.IntegerValue> INSPECT_RADIUS = GameRuleRegistry.register("inspect_radius", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(100, 1, 1000));
	*///? }

	@Override
	public void onInitialize() {
		// Register FAPI payloads
		//? if >=26.1 {
		PayloadTypeRegistry.serverboundPlay().register(AnimationPayload.TYPE, AnimationPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(AnimationPayload.TYPE, AnimationPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(HandshakePayload.TYPE, HandshakePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(HandshakePayload.TYPE, HandshakePayload.CODEC);
		//? } else if >=1.21.1 {
		/*PayloadTypeRegistry.playS2C().register(AnimationPayload.TYPE, AnimationPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(AnimationPayload.TYPE, AnimationPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(HandshakePayload.TYPE, HandshakePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(HandshakePayload.TYPE, HandshakePayload.CODEC);
		*///? }

		// Register server receiver for animation payload
		//? if >=1.21.1 {
		ServerPlayNetworking.registerGlobalReceiver(AnimationPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
		//? } else if <=1.20.4 {
		/*ServerPlayNetworking.registerGlobalReceiver(AnimationPayload.ANIMATION_ID, (server, player, handler, buf, responseSender) -> {
			AnimationPayload payload = AnimationPayload.readBuf(buf);
		*///? }
			if (payload.entityId() != player.getId()) return;
			//? if >=1.21.11 {
			PlayerLookup.around(player.level(), player.position(), player.level().getGameRules().get(INSPECT_RADIUS))
			 //? } else {
			/*PlayerLookup.around(player.serverLevel(), player.position(), player.serverLevel().getGameRules().getInt(INSPECT_RADIUS))
			*///? }
				.stream()
				// Don't forward payload back to the sender
				.filter(serverPlayer -> serverPlayer != player)
				.forEach(serverPlayer -> {
					log.debug("Server forwarding animation packet for {} to {}", player.getName().getString(), serverPlayer.getName().getString());
					//? if >=1.21.1 {
					ServerPlayNetworking.send(serverPlayer, payload);
					//? } else if <=1.20.4 {
					/*ServerPlayNetworking.send(serverPlayer, AnimationPayload.ANIMATION_ID, payload.getBuf());
					*///? }
				});
			}
		);

		// Server event for handshake TODO config option for server to deny
		ServerPlayConnectionEvents.JOIN.register((listener, sender, server) -> {
			log.debug("Player {} connected to server: sending handshake", listener.player.getName().getString());
			//? if >=1.21.1 {
			ServerPlayNetworking.send(listener.player, HandshakePayload.DEFAULT);
			//? } else if <=1.20.4 {
			/*ServerPlayNetworking.send(listener.player, HandshakePayload.HANDSHAKE_ID, new HandshakePayload(true).getBuf());
			*///? }
		});
	}
}