package website.eccentric.tome.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import website.eccentric.tome.EccentricTome;

public record RevertToTomePayload() implements CustomPacketPayload {
    public static final RevertToTomePayload INSTANCE = new RevertToTomePayload();
    public static final Type<RevertToTomePayload> TYPE = new Type<>(EccentricTome.id("revert_to_tome"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RevertToTomePayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<RevertToTomePayload> type() {
        return TYPE;
    }
}
