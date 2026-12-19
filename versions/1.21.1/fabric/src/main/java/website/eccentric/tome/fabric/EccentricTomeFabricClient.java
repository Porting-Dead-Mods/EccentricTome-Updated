package website.eccentric.tome.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import website.eccentric.tome.client.TomeOverlay;
import website.eccentric.tome.network.TomeNetwork;

public class EccentricTomeFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TomeNetwork.setSender(ClientPlayNetworking::send);
        HudRenderCallback.EVENT.register((graphics, deltaTracker) -> TomeOverlay.render(graphics));
    }
}
