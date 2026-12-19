package website.eccentric.tome;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public record TomeData(UUID tomeId, Map<String, List<ItemStack>> books) {
    public static final TomeData EMPTY = new TomeData(new UUID(0L, 0L), Map.of());

    public static final Codec<TomeData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.STRING_CODEC.fieldOf("tome_id").forGetter(TomeData::tomeId),
            Codec.unboundedMap(Codec.STRING, Codec.of(ItemStack.CODEC.listOf(), TomeData::decodeBooks)).fieldOf("books").forGetter(TomeData::books)
    ).apply(instance, TomeData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TomeData> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, TomeData::tomeId,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list())), TomeData::books,
            TomeData::new);

    private static <T> DataResult<Pair<List<ItemStack>, T>> decodeBooks(DynamicOps<T> ops, T input) {
        return ops.getList(input).map(elements -> {
            List<ItemStack> stacks = new ArrayList<>();
            elements.accept(element -> ItemStack.CODEC.parse(ops, element).result().ifPresent(stacks::add));
            return Pair.of(stacks, input);
        });
    }

    public TomeData {
        Map<String, List<ItemStack>> copy = new LinkedHashMap<>();
        books.forEach((key, stacks) -> {
            if (!stacks.isEmpty()) {
                copy.put(key, List.copyOf(stacks));
            }
        });
        books = Collections.unmodifiableMap(copy);
    }

    public List<Entry> entries() {
        List<Entry> entries = new ArrayList<>();
        books.forEach((key, stacks) -> {
            for (int index = 0; index < stacks.size(); index++) {
                ItemStack stack = stacks.get(index);
                entries.add(new Entry(key, index, ModNames.of(stack), stack));
            }
        });
        entries.sort(Comparator.comparing((Entry entry) -> ModNames.name(entry.group()), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Entry::group)
                .thenComparing(Entry::key)
                .thenComparingInt(Entry::index));
        return entries;
    }

    public Optional<Entry> find(String mod) {
        return entries().stream().filter(entry -> entry.group().equals(mod) || entry.key().equals(mod)).findFirst();
    }

    public ItemStack get(String key, int index) {
        List<ItemStack> stacks = books.get(key);
        return stacks == null || index < 0 || index >= stacks.size() ? ItemStack.EMPTY : stacks.get(index);
    }

    public boolean contains(ItemStack book) {
        return books.values().stream().flatMap(List::stream).anyMatch(stored -> ItemStack.isSameItemSameComponents(stored, book));
    }

    public boolean isEmpty() {
        return books.isEmpty();
    }

    public TomeData with(ItemStack book) {
        Map<String, List<ItemStack>> copy = new LinkedHashMap<>(books);
        List<ItemStack> stacks = new ArrayList<>(copy.getOrDefault(ModNames.of(book), List.of()));
        stacks.add(book.copyWithCount(1));
        copy.put(ModNames.of(book), stacks);
        return new TomeData(tomeId, copy);
    }

    public TomeData without(String key, int index) {
        if (get(key, index).isEmpty()) {
            return this;
        }
        Map<String, List<ItemStack>> copy = new LinkedHashMap<>(books);
        List<ItemStack> stacks = new ArrayList<>(copy.get(key));
        stacks.remove(index);
        copy.put(key, stacks);
        return new TomeData(tomeId, copy);
    }

    public TomeData replace(String key, int index, ItemStack book) {
        if (get(key, index).isEmpty()) {
            return this;
        }
        Map<String, List<ItemStack>> copy = new LinkedHashMap<>(books);
        List<ItemStack> stacks = new ArrayList<>(copy.get(key));
        stacks.set(index, book.copyWithCount(1));
        copy.put(key, stacks);
        return new TomeData(tomeId, copy);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TomeData data) || !tomeId.equals(data.tomeId) || !books.keySet().equals(data.books.keySet())) {
            return false;
        }
        return books.entrySet().stream().allMatch(entry -> ItemStack.listMatches(entry.getValue(), data.books.get(entry.getKey())));
    }

    @Override
    public int hashCode() {
        int hash = tomeId.hashCode();
        for (Map.Entry<String, List<ItemStack>> entry : books.entrySet()) {
            hash += entry.getKey().hashCode() ^ ItemStack.hashStackList(entry.getValue());
        }
        return hash;
    }

    public record Entry(String key, int index, String group, ItemStack stack) {
    }
}
