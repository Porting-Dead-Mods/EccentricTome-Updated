package website.eccentric.tome;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import website.eccentric.tome.config.TomeConfig;

import java.util.function.UnaryOperator;

public final class ModNames {
    private static final String PATCHOULI = "patchouli";
    private static final ResourceLocation PATCHOULI_BOOK = ResourceLocation.fromNamespaceAndPath(PATCHOULI, "book");

    private static UnaryOperator<String> displayNames = UnaryOperator.identity();

    private ModNames() {
    }

    public static void init(UnaryOperator<String> names) {
        displayNames = names;
    }

    public static String name(String mod) {
        return displayNames.apply(mod);
    }

    public static String of(BlockState state) {
        return TomeConfig.alias(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace());
    }

    public static String of(ItemStack stack) {
        return TomeConfig.alias(source(stack));
    }

    private static String source(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        DataComponentType<?> book = BuiltInRegistries.DATA_COMPONENT_TYPE.get(PATCHOULI_BOOK);
        if (id.getNamespace().equals(PATCHOULI) && book != null && stack.get(book) instanceof ResourceLocation location) {
            return location.getNamespace();
        }
        return id.getNamespace();
    }
}
