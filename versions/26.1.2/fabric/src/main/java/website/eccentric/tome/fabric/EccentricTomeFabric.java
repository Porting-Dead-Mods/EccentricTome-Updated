package website.eccentric.tome.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import website.eccentric.tome.ModNames;
import website.eccentric.tome.TomeRegistry;
import website.eccentric.tome.Tomes;
import website.eccentric.tome.config.TomeConfigFile;
import website.eccentric.tome.network.RevertToTomePayload;
import website.eccentric.tome.network.SelectBookPayload;

public class EccentricTomeFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModNames.init(id -> FabricLoader.getInstance().getModContainer(id).map(mod -> mod.getMetadata().getName()).orElse(id));
        TomeConfigFile.load(FabricLoader.getInstance().getConfigDir().resolve("eccentrictome-common.toml"));
        TomeRegistry.registerComponents((id, type) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, type));
        TomeRegistry.registerRecipeSerializers((id, serializer) -> Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id, serializer));
        TomeRegistry.registerItems((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.accept(TomeRegistry.tome()));
        PayloadTypeRegistry.serverboundPlay().register(SelectBookPayload.TYPE, SelectBookPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RevertToTomePayload.TYPE, RevertToTomePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SelectBookPayload.TYPE, (payload, context) -> Tomes.select(context.player(), payload.key(), payload.index()));
        ServerPlayNetworking.registerGlobalReceiver(RevertToTomePayload.TYPE, (payload, context) -> Tomes.revert(context.player()));
    }
}
