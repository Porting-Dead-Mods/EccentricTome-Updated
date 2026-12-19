package website.eccentric.tome.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import website.eccentric.tome.EccentricTome;

public record SelectBookPayload(String key, int index) implements CustomPacketPayload {
    public static final Type<SelectBookPayload> TYPE = new Type<>(EccentricTome.id("select_book"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SelectBookPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, SelectBookPayload::key,
            ByteBufCodecs.VAR_INT, SelectBookPayload::index,
            SelectBookPayload::new);

    @Override
    public Type<SelectBookPayload> type() {
        return TYPE;
    }
}
