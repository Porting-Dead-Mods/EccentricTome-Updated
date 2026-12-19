package website.eccentric.tome;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

import java.util.function.BiConsumer;

public final class TomeRegistry {
    public static final DataComponentType<TomeData> TOME_DATA = DataComponentType.<TomeData>builder()
            .persistent(TomeData.CODEC)
            .networkSynchronized(TomeData.STREAM_CODEC)
            .build();
    public static final DataComponentType<Boolean> IS_ACTIVE_BOOK = DataComponentType.<Boolean>builder()
            .persistent(Codec.BOOL)
            .networkSynchronized(ByteBufCodecs.BOOL)
            .build();
    public static final DataComponentType<String> ACTIVE_MOD = DataComponentType.<String>builder()
            .persistent(Codec.STRING)
            .networkSynchronized(ByteBufCodecs.STRING_UTF8)
            .build();
    public static final DataComponentType<Integer> ACTIVE_INDEX = DataComponentType.<Integer>builder()
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.INT)
            .build();
    public static final RecipeSerializer<AttachmentRecipe> ATTACHMENT = new SimpleCraftingRecipeSerializer<>(AttachmentRecipe::new);

    private static Item tome;

    private TomeRegistry() {
    }

    public static Item tome() {
        return tome;
    }

    public static void registerComponents(BiConsumer<ResourceLocation, DataComponentType<?>> registrar) {
        registrar.accept(EccentricTome.id("tome_data"), TOME_DATA);
        registrar.accept(EccentricTome.id("is_active_book"), IS_ACTIVE_BOOK);
        registrar.accept(EccentricTome.id("active_mod"), ACTIVE_MOD);
        registrar.accept(EccentricTome.id("active_index"), ACTIVE_INDEX);
    }

    public static void registerRecipeSerializers(BiConsumer<ResourceLocation, RecipeSerializer<?>> registrar) {
        registrar.accept(EccentricTome.id("attachment"), ATTACHMENT);
    }

    public static void registerItems(BiConsumer<ResourceLocation, Item> registrar) {
        tome = new TomeItem(new Item.Properties().stacksTo(1).component(TOME_DATA, TomeData.EMPTY));
        registrar.accept(EccentricTome.id("tome"), tome);
    }
}
