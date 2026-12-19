package website.eccentric.tome;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;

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
    public static final RecipeSerializer<AttachmentRecipe> ATTACHMENT = new RecipeSerializer<>(AttachmentRecipe.CODEC, AttachmentRecipe.STREAM_CODEC);

    private static Item tome;

    private TomeRegistry() {
    }

    public static Item tome() {
        return tome;
    }

    public static void registerComponents(BiConsumer<Identifier, DataComponentType<?>> registrar) {
        registrar.accept(EccentricTome.id("tome_data"), TOME_DATA);
        registrar.accept(EccentricTome.id("is_active_book"), IS_ACTIVE_BOOK);
        registrar.accept(EccentricTome.id("active_mod"), ACTIVE_MOD);
        registrar.accept(EccentricTome.id("active_index"), ACTIVE_INDEX);
    }

    public static void registerRecipeSerializers(BiConsumer<Identifier, RecipeSerializer<?>> registrar) {
        registrar.accept(EccentricTome.id("attachment"), ATTACHMENT);
    }

    public static void registerItems(BiConsumer<Identifier, Item> registrar) {
        Identifier id = EccentricTome.id("tome");
        tome = new TomeItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1).component(TOME_DATA, TomeData.EMPTY));
        registrar.accept(id, tome);
    }
}
