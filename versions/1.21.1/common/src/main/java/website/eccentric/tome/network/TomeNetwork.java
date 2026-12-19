package website.eccentric.tome.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.Consumer;

public final class TomeNetwork {
    private static Consumer<CustomPacketPayload> sender = payload -> {
    };

    private TomeNetwork() {
    }

    public static void setSender(Consumer<CustomPacketPayload> sender) {
        TomeNetwork.sender = sender;
    }

    public static void sendToServer(CustomPacketPayload payload) {
        sender.accept(payload);
    }
}
