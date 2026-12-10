package net.soundsofthesun;

//? if >=1.21.1 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AnimationPayload(int entityId, int animation, int duration, int loops) implements CustomPacketPayload {
    public static final Identifier ANIMATION_PAYLOAD_ID = Identifier.fromNamespaceAndPath(Inspect.MOD_ID, "animation_payload");
    public static final Type<AnimationPayload> TYPE = new Type<>(ANIMATION_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, AnimationPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, AnimationPayload::entityId,
            ByteBufCodecs.INT, AnimationPayload::animation,
            ByteBufCodecs.INT, AnimationPayload::duration,
            ByteBufCodecs.INT, AnimationPayload::loops,
            AnimationPayload::new
    );
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
//? } else if <=1.20.4 {

/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

public record AnimationPayload(int entityId, int animation, int duration, int loops) {
    public static final Identifier ANIMATION_ID = Inspect.id("animation_payload");
    public FriendlyByteBuf getBuf() {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeInt(entityId);
        buf.writeInt(animation);
        buf.writeInt(duration);
        buf.writeInt(loops);
        return buf;
    }
    public static AnimationPayload readBuf(FriendlyByteBuf buf) {
        return new AnimationPayload(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
    }
}

*///? }