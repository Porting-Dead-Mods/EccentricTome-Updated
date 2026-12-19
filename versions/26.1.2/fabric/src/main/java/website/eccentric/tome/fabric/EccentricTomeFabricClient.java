package website.eccentric.tome.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import website.eccentric.tome.EccentricTome;
import website.eccentric.tome.client.TomeOverlay;
import website.eccentric.tome.network.TomeNetwork;

public class EccentricTomeFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TomeNetwork.setSender(ClientPlayNetworking::send);
        HudElementRegistry.addLast(EccentricTome.id("tome_overlay"), (graphics, deltaTracker) -> TomeOverlay.render(graphics));
    }
}
