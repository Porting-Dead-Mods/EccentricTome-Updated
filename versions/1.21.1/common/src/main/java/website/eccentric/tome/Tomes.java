package website.eccentric.tome;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import website.eccentric.tome.config.TomeConfig;

import java.util.function.Predicate;

public final class Tomes {
    private static final String NAME = "eccentrictome.name";
    private static final String NAMED = "eccentrictome.named";

    private Tomes() {
    }

    public static boolean isTome(ItemStack stack) {
        return stack.getItem() instanceof TomeItem;
    }

    public static boolean isActiveBook(ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(TomeRegistry.IS_ACTIVE_BOOK));
    }

    public static TomeData data(ItemStack stack) {
        return stack.getOrDefault(TomeRegistry.TOME_DATA, TomeData.EMPTY);
    }

    public static boolean canAttach(ItemStack tome, ItemStack book) {
        return !book.isEmpty()
                && !book.is(Items.BOOK)
                && !(book.getItem() instanceof BlockItem)
                && !isTome(book)
                && !isActiveBook(book)
                && TomeConfig.isAllowed(book)
                && !data(tome).contains(book);
    }

    public static ItemStack attach(ItemStack tome, ItemStack book) {
        ItemStack result = tome.copyWithCount(1);
        result.set(TomeRegistry.TOME_DATA, data(tome).with(book));
        return result;
    }

    public static ItemStack open(ItemStack tome, String key, int index) {
        TomeData data = data(tome);
        ItemStack book = data.get(key, index);
        if (book.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack active = book.copyWithCount(1);
        active.set(TomeRegistry.TOME_DATA, data);
        active.set(TomeRegistry.IS_ACTIVE_BOOK, true);
        active.set(TomeRegistry.ACTIVE_MOD, key);
        active.set(TomeRegistry.ACTIVE_INDEX, index);
        active.set(DataComponents.CUSTOM_NAME, activeName(tome, book));
        return active;
    }

    public static ItemStack close(ItemStack active) {
        TomeData data = active.get(TomeRegistry.TOME_DATA);
        if (data == null) {
            return ItemStack.EMPTY;
        }
        String key = active.get(TomeRegistry.ACTIVE_MOD);
        Integer index = active.get(TomeRegistry.ACTIVE_INDEX);
        if (key != null && index != null && !data.get(key, index).isEmpty()) {
            data = data.replace(key, index, strip(active, data.get(key, index)));
        }
        return tome(active, data);
    }

    public static Detached detach(ItemStack active) {
        TomeData data = active.get(TomeRegistry.TOME_DATA);
        String key = active.get(TomeRegistry.ACTIVE_MOD);
        Integer index = active.get(TomeRegistry.ACTIVE_INDEX);
        if (data == null || key == null || index == null || data.get(key, index).isEmpty()) {
            return null;
        }
        return new Detached(strip(active, data.get(key, index)), tome(active, data.without(key, index)));
    }

    public static void select(Player player, String key, int index) {
        InteractionHand hand = hand(player, Tomes::isTome);
        if (hand == null) {
            return;
        }
        ItemStack book = open(player.getItemInHand(hand), key, index);
        if (!book.isEmpty()) {
            player.setItemInHand(hand, book);
        }
    }

    public static void revert(Player player) {
        InteractionHand hand = hand(player, Tomes::isActiveBook);
        if (hand == null) {
            return;
        }
        ItemStack tome = close(player.getItemInHand(hand));
        if (!tome.isEmpty()) {
            player.setItemInHand(hand, tome);
        }
    }

    public static void toss(Player player, ItemEntity entity) {
        if (entity == null || !player.isShiftKeyDown() || !isActiveBook(entity.getItem())) {
            return;
        }
        Detached detached = detach(entity.getItem());
        if (detached == null) {
            return;
        }
        Level level = entity.level();
        entity.setItem(detached.book());
        level.addFreshEntity(new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), detached.tome()));
    }

    public static InteractionHand hand(Player player, Predicate<ItemStack> test) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (test.test(player.getItemInHand(hand))) {
                return hand;
            }
        }
        return null;
    }

    private static ItemStack tome(ItemStack active, TomeData data) {
        ItemStack tome = new ItemStack(TomeRegistry.tome());
        tome.set(TomeRegistry.TOME_DATA, data);
        Component name = tomeName(active);
        if (name != null) {
            tome.set(DataComponents.CUSTOM_NAME, name);
        }
        return tome;
    }

    private static ItemStack strip(ItemStack active, ItemStack stored) {
        ItemStack book = active.copyWithCount(1);
        book.remove(TomeRegistry.TOME_DATA);
        book.remove(TomeRegistry.IS_ACTIVE_BOOK);
        book.remove(TomeRegistry.ACTIVE_MOD);
        book.remove(TomeRegistry.ACTIVE_INDEX);
        Component name = stored.get(DataComponents.CUSTOM_NAME);
        if (name == null) {
            book.remove(DataComponents.CUSTOM_NAME);
        } else {
            book.set(DataComponents.CUSTOM_NAME, name);
        }
        return book;
    }

    private static Component activeName(ItemStack tome, ItemStack book) {
        Component bookName = book.getHoverName().copy().withStyle(ChatFormatting.GREEN);
        Component tomeName = tome.get(DataComponents.CUSTOM_NAME);
        return tomeName == null ? Component.translatable(NAME, bookName) : Component.translatable(NAMED, tomeName, bookName);
    }

    private static Component tomeName(ItemStack active) {
        Component name = active.get(DataComponents.CUSTOM_NAME);
        if (name != null && name.getContents() instanceof TranslatableContents contents
                && contents.getKey().equals(NAMED) && contents.getArgs().length == 2) {
            Object tomeName = contents.getArgs()[0];
            return tomeName instanceof Component component ? component : Component.literal(String.valueOf(tomeName));
        }
        return null;
    }

    public record Detached(ItemStack book, ItemStack tome) {
    }
}
