package website.eccentric.tome.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import website.eccentric.tome.EccentricTome;
import website.eccentric.tome.client.TomeOverlay;
import website.eccentric.tome.network.TomeNetwork;

@Mod(value = EccentricTome.ID, dist = Dist.CLIENT)
public class EccentricTomeNeoForgeClient {
    public EccentricTomeNeoForgeClient(IEventBus modBus, ModContainer container) {
        TomeNetwork.setSender(payload -> ClientPacketDistributor.sendToServer(payload));
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAboveAll(EccentricTome.id("tome_overlay"),
                (graphics, deltaTracker) -> TomeOverlay.render(graphics)));
    }
}
