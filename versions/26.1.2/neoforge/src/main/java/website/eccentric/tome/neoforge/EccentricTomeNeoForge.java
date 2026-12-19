package website.eccentric.tome.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.HandlerThread;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;
import website.eccentric.tome.EccentricTome;
import website.eccentric.tome.ModNames;
import website.eccentric.tome.TomeRegistry;
import website.eccentric.tome.Tomes;
import website.eccentric.tome.network.RevertToTomePayload;
import website.eccentric.tome.network.SelectBookPayload;

@Mod(EccentricTome.ID)
public class EccentricTomeNeoForge {
    public EccentricTomeNeoForge(IEventBus modBus, ModContainer container) {
        ModNames.init(id -> ModList.get().getModContainerById(id).map(mod -> mod.getModInfo().getDisplayName()).orElse(id));
        container.registerConfig(ModConfig.Type.COMMON, NeoForgeConfig.SPEC);
        modBus.addListener(RegisterEvent.class, EccentricTomeNeoForge::register);
        modBus.addListener(ModConfigEvent.Loading.class, event -> NeoForgeConfig.apply(event.getConfig()));
        modBus.addListener(ModConfigEvent.Reloading.class, event -> NeoForgeConfig.apply(event.getConfig()));
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(TomeRegistry.tome());
            }
        });
        modBus.addListener(RegisterPayloadHandlersEvent.class, EccentricTomeNeoForge::registerPayloads);
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.DATA_COMPONENT_TYPE, helper -> TomeRegistry.registerComponents(helper::register));
        event.register(Registries.RECIPE_SERIALIZER, helper -> TomeRegistry.registerRecipeSerializers(helper::register));
        event.register(Registries.ITEM, helper -> TomeRegistry.registerItems(helper::register));
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(EccentricTome.ID).executesOn(HandlerThread.MAIN);
        registrar.playToServer(SelectBookPayload.TYPE, SelectBookPayload.STREAM_CODEC,
                (SelectBookPayload payload, IPayloadContext context) -> Tomes.select(context.player(), payload.key(), payload.index()));
        registrar.playToServer(RevertToTomePayload.TYPE, RevertToTomePayload.STREAM_CODEC,
                (RevertToTomePayload payload, IPayloadContext context) -> Tomes.revert(context.player()));
    }
}
