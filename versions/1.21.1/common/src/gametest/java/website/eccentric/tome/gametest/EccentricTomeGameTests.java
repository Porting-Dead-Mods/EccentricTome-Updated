package website.eccentric.tome.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import website.eccentric.tome.EccentricTome;
import website.eccentric.tome.TomeData;
import website.eccentric.tome.TomeRegistry;
import website.eccentric.tome.Tomes;
import website.eccentric.tome.config.TomeConfig;
import website.eccentric.tome.config.TomeConfigFile;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class EccentricTomeGameTests {
    private static final String STRUCTURE = EccentricTome.ID + ":gametest/arena";
    private static final String BATCH = EccentricTome.ID;
    private static final int TICKS = 100;
    private static final String TOME_ID = "6f1c2a9e-3b7d-4c55-9a0e-2d4b8c1f7e63";
    private static final String LEGACY_TOME = "{id:\"eccentrictome:tome\",count:1,components:{\"eccentrictome:tome_data\":{tome_id:\"" + TOME_ID
            + "\",books:{minecraft:[{id:\"minecraft:writable_book\",count:1},{id:\"minecraft:knowledge_book\",count:1}]}}}}";
    private static final String UNREADABLE_TOME = "{id:\"eccentrictome:tome\",count:1,components:{\"eccentrictome:tome_data\":{tome_id:\"" + TOME_ID
            + "\",books:{minecraft:[{id:\"minecraft:writable_book\",count:1}],removedmod:[{id:\"removedmod:guide\",count:1}]}}}}";
    private static final String LEGACY_ACTIVE_BOOK = "{id:\"minecraft:knowledge_book\",count:1,components:{\"eccentrictome:tome_data\":{tome_id:\"" + TOME_ID
            + "\",books:{minecraft:[{id:\"minecraft:writable_book\",count:1},{id:\"minecraft:knowledge_book\",count:1}]}},"
            + "\"eccentrictome:is_active_book\":1b,\"eccentrictome:active_mod\":\"minecraft\",\"eccentrictome:active_index\":1}}";
    private static final String NEOFORGE_CONFIG = """
            #Common configuration settings
            [common]
            \t#Disable overlay previewing tome conversion
            \tdisable_overlay = true
            \t#Whitelisted items
            \titems = ["ae2:guide", "tide:fishing_journal",
            \t\t"weird:na#me"]
            \t#Mod aliases
            \taliases = ['mythicbotany=botania']
            """;

    private EccentricTomeGameTests() {
    }

    public static List<TestFunction> all() {
        List<TestFunction> tests = new ArrayList<>();
        tests.add(test("legacy_tome_loads", EccentricTomeGameTests::legacyTomeLoads));
        tests.add(test("unreadable_books_are_skipped", EccentricTomeGameTests::unreadableBooksAreSkipped));
        tests.add(test("identical_tomes_match", EccentricTomeGameTests::identicalTomesMatch));
        tests.add(test("legacy_active_book_reverts", EccentricTomeGameTests::legacyActiveBookReverts));
        tests.add(test("renamed_tome_keeps_name", EccentricTomeGameTests::renamedTomeKeepsName));
        tests.add(test("active_book_changes_are_kept", EccentricTomeGameTests::activeBookChangesAreKept));
        tests.add(test("shift_toss_detaches_book", EccentricTomeGameTests::shiftTossDetachesBook));
        tests.add(test("server_player_toss_detaches_book", EccentricTomeGameTests::serverPlayerTossDetachesBook));
        tests.add(test("attachment_rules", EccentricTomeGameTests::attachmentRules));
        tests.add(test("config_file_format", EccentricTomeGameTests::configFileFormat));
        return tests;
    }

    private static TestFunction test(String name, Consumer<GameTestHelper> test) {
        return new TestFunction(BATCH, EccentricTome.ID + "." + name, STRUCTURE, Rotation.NONE, TICKS, 0, true, false, 1, 1, false, test);
    }

    private static void legacyTomeLoads(GameTestHelper helper) {
        Tag saved = parse(LEGACY_TOME);
        ItemStack tome = decode(helper, saved);
        TomeData data = Tomes.data(tome);
        helper.assertTrue(Tomes.isTome(tome), "Legacy tome did not load as a tome");
        helper.assertTrue(data.tomeId().toString().equals(TOME_ID), "Legacy tome id changed");
        helper.assertTrue(data.get("minecraft", 0).is(Items.WRITABLE_BOOK) && data.get("minecraft", 1).is(Items.KNOWLEDGE_BOOK), "Legacy books did not load");
        helper.assertTrue(encode(helper, tome).equals(saved), "Saving a legacy tome changed its data format");
        helper.succeed();
    }

    private static void unreadableBooksAreSkipped(GameTestHelper helper) {
        ItemStack tome = decode(helper, parse(UNREADABLE_TOME));
        TomeData data = Tomes.data(tome);
        helper.assertTrue(Tomes.isTome(tome), "A tome with a book from a removed mod was lost");
        helper.assertTrue(data.get("minecraft", 0).is(Items.WRITABLE_BOOK), "Readable books were lost");
        helper.assertTrue(!data.books().containsKey("removedmod"), "Unreadable books were kept");
        helper.succeed();
    }

    private static void identicalTomesMatch(GameTestHelper helper) {
        ItemStack first = decode(helper, parse(LEGACY_TOME));
        ItemStack second = decode(helper, encode(helper, first));
        helper.assertTrue(ItemStack.matches(first, second), "Identical tomes are not equal, storage mods cannot extract them");
        helper.assertTrue(ItemStack.hashItemAndComponents(first) == ItemStack.hashItemAndComponents(second), "Identical tomes hash differently");
        helper.succeed();
    }

    private static void legacyActiveBookReverts(GameTestHelper helper) {
        ItemStack active = decode(helper, parse(LEGACY_ACTIVE_BOOK));
        helper.assertTrue(Tomes.isActiveBook(active), "Legacy active book did not load");
        ItemStack tome = Tomes.close(active);
        helper.assertTrue(Tomes.isTome(tome) && Tomes.data(tome).get("minecraft", 1).is(Items.KNOWLEDGE_BOOK), "Legacy active book did not turn back into its tome");
        Tomes.Detached detached = Tomes.detach(active);
        helper.assertTrue(detached != null && detached.book().is(Items.KNOWLEDGE_BOOK) && !Tomes.isActiveBook(detached.book()), "Legacy active book was not detached");
        helper.assertTrue(!detached.book().has(TomeRegistry.TOME_DATA) && !detached.book().has(DataComponents.CUSTOM_NAME), "Detached book kept tome data");
        helper.assertTrue(Tomes.data(detached.tome()).get("minecraft", 1).isEmpty(), "Detached book stayed in the tome");
        helper.succeed();
    }

    private static void renamedTomeKeepsName(GameTestHelper helper) {
        ItemStack tome = decode(helper, parse(LEGACY_TOME));
        tome.set(DataComponents.CUSTOM_NAME, Component.literal("Team Tome"));
        ItemStack active = decode(helper, encode(helper, Tomes.open(tome, "minecraft", 0)));
        ItemStack closed = Tomes.close(active);
        helper.assertTrue("Team Tome".equals(closed.getHoverName().getString()), "Renamed tome lost its name, got " + closed.getHoverName().getString());
        helper.assertTrue("Team Tome".equals(Tomes.detach(active).tome().getHoverName().getString()), "Renamed tome lost its name after detaching a book");
        helper.succeed();
    }

    private static void activeBookChangesAreKept(GameTestHelper helper) {
        ItemStack tome = decode(helper, parse(LEGACY_TOME));
        ItemStack book = new ItemStack(Items.WRITABLE_BOOK);
        book.set(DataComponents.CUSTOM_NAME, Component.literal("Notes"));
        tome = Tomes.attach(tome, book);
        TomeData.Entry entry = Tomes.data(tome).entries().stream().filter(candidate -> candidate.stack().has(DataComponents.CUSTOM_NAME)).findFirst().orElseThrow();
        ItemStack active = Tomes.open(tome, entry.key(), entry.index());
        active.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("bookmark"))));
        ItemStack stored = Tomes.data(Tomes.close(active)).get(entry.key(), entry.index());
        helper.assertTrue(stored.has(DataComponents.LORE), "Changes made to an open book were lost");
        helper.assertTrue("Notes".equals(stored.getHoverName().getString()), "The book lost its own name");
        helper.assertTrue(!stored.has(TomeRegistry.IS_ACTIVE_BOOK), "Stored book kept active book data");
        helper.succeed();
    }

    private static void shiftTossDetachesBook(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        ItemStack active = Tomes.open(decode(helper, parse(LEGACY_TOME)), "minecraft", 0);
        Vec3 position = helper.absoluteVec(new Vec3(2.5, 2, 2.5));
        ItemEntity entity = new ItemEntity(helper.getLevel(), position.x, position.y, position.z, active);
        helper.getLevel().addFreshEntity(entity);
        Tomes.toss(player, entity);
        helper.assertTrue(entity.getItem().is(Items.WRITABLE_BOOK) && !Tomes.isActiveBook(entity.getItem()), "Tossed book was not detached");
        List<ItemEntity> tomes = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(entity.blockPosition()).inflate(1), item -> Tomes.isTome(item.getItem()));
        helper.assertTrue(tomes.size() == 1 && Tomes.data(tomes.get(0).getItem()).get("minecraft", 0).is(Items.KNOWLEDGE_BOOK), "The tome was not dropped without the book");
        helper.succeed();
    }

    private static void serverPlayerTossDetachesBook(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 position = helper.absoluteVec(new Vec3(4.5, 2, 4.5));
        player.teleportTo(position.x, position.y, position.z);
        player.setShiftKeyDown(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, Tomes.open(decode(helper, parse(LEGACY_TOME)), "minecraft", 0));
        player.drop(true);
        List<ItemEntity> dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(4));
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(dropped.stream().anyMatch(item -> item.getItem().is(Items.WRITABLE_BOOK) && !Tomes.isActiveBook(item.getItem())), "Dropping an open book while sneaking did not detach it");
        helper.assertTrue(dropped.stream().anyMatch(item -> Tomes.isTome(item.getItem())), "Dropping an open book while sneaking did not drop the tome");
        helper.succeed();
    }

    private static void attachmentRules(GameTestHelper helper) {
        List<String> items = new ArrayList<>(TomeConfig.DEFAULT_ITEMS);
        items.add("minecraft:writable_book");
        TomeConfig.load(false, items, TomeConfig.DEFAULT_ALIASES);
        try {
            ItemStack tome = new ItemStack(TomeRegistry.tome());
            ItemStack book = new ItemStack(Items.WRITABLE_BOOK);
            helper.assertTrue(Tomes.canAttach(tome, book), "Whitelisted books cannot be attached");
            ItemStack withBook = Tomes.attach(tome, book);
            helper.assertTrue(!Tomes.canAttach(withBook, book), "The same book can be attached twice");
            helper.assertTrue(!Tomes.canAttach(withBook, Tomes.open(withBook, "minecraft", 0)), "An open book can be attached to a tome");
            helper.assertTrue(!Tomes.canAttach(tome, withBook), "A tome can be attached to a tome");
            helper.assertTrue(!Tomes.canAttach(tome, new ItemStack(Items.BOOK)), "Plain books can be attached");
        } finally {
            TomeConfig.load(false, TomeConfig.DEFAULT_ITEMS, TomeConfig.DEFAULT_ALIASES);
        }
        helper.succeed();
    }

    private static void configFileFormat(GameTestHelper helper) {
        TomeConfigFile.Values values = TomeConfigFile.read(NEOFORGE_CONFIG);
        helper.assertTrue(values.disableOverlay(), "disable_overlay was not read");
        helper.assertTrue(values.items().equals(List.of("ae2:guide", "tide:fishing_journal", "weird:na#me")), "items were not read: " + values.items());
        helper.assertTrue(values.aliases().equals(List.of("mythicbotany=botania")), "aliases were not read: " + values.aliases());
        helper.assertTrue(TomeConfigFile.read(TomeConfigFile.write(values)).equals(values), "The config file does not read back what it writes");
        helper.assertTrue(TomeConfigFile.read(TomeConfigFile.write(TomeConfigFile.Values.DEFAULT)).equals(TomeConfigFile.Values.DEFAULT), "Default config does not round trip");
        helper.succeed();
    }

    private static Tag parse(String snbt) {
        try {
            return TagParser.parseTag(snbt);
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static DynamicOps<Tag> ops(GameTestHelper helper) {
        return helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
    }

    private static ItemStack decode(GameTestHelper helper, Tag tag) {
        return ItemStack.CODEC.parse(ops(helper), tag).getOrThrow();
    }

    private static Tag encode(GameTestHelper helper, ItemStack stack) {
        return ItemStack.CODEC.encodeStart(ops(helper), stack).getOrThrow();
    }
}
