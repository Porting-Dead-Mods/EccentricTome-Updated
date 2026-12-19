package website.eccentric.tome;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class AttachmentRecipe extends CustomRecipe {
    public AttachmentRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return find(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        Inputs inputs = find(input);
        return inputs == null ? ItemStack.EMPTY : Tomes.attach(inputs.tome(), inputs.book());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TomeRegistry.ATTACHMENT;
    }

    private static Inputs find(CraftingInput input) {
        ItemStack tome = ItemStack.EMPTY;
        ItemStack book = ItemStack.EMPTY;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (Tomes.isTome(stack) && tome.isEmpty()) {
                tome = stack;
            } else if (book.isEmpty()) {
                book = stack;
            } else {
                return null;
            }
        }
        return !tome.isEmpty() && Tomes.canAttach(tome, book) ? new Inputs(tome, book) : null;
    }

    private record Inputs(ItemStack tome, ItemStack book) {
    }
}
