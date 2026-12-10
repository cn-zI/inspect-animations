package net.soundsofthesun;

//? if >=1.21.1 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record HandshakePayload(boolean bl) implements CustomPacketPayload {
    public static final Identifier HANDSHAKE_ID = Identifier.fromNamespaceAndPath(Inspect.MOD_ID, "handshake");
    public static final Type<HandshakePayload> TYPE = new Type<>(HANDSHAKE_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, HandshakePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, HandshakePayload::bl,
            HandshakePayload::new
    );
    public static final HandshakePayload DEFAULT = new HandshakePayload(true);
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
//? } else if <=1.20.4 {

/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

public record HandshakePayload(boolean bl) {
    public static final Identifier HANDSHAKE_ID = Inspect.id("handshake_payload");
    public FriendlyByteBuf getBuf() {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(this.bl);
        return buf;
    }
    public static HandshakePayload readBuf(FriendlyByteBuf buf) {
        return new HandshakePayload(buf.readBoolean());
    }
}

*///? }