package website.eccentric.tome.neoforge;

import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import website.eccentric.tome.config.TomeConfig;

import java.util.List;

public final class NeoForgeConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue DISABLE_OVERLAY;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> ITEMS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> ALIASES;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder()
                .comment("Common configuration settings")
                .push("common");
        DISABLE_OVERLAY = builder
                .comment("Disable overlay previewing tome conversion")
                .define("disable_overlay", false);
        ITEMS = builder
                .comment("Whitelisted items")
                .defineListAllowEmpty(List.of("items"), () -> TomeConfig.DEFAULT_ITEMS, () -> "", NeoForgeConfig::isItem);
        ALIASES = builder
                .comment("Mod aliases")
                .defineListAllowEmpty(List.of("aliases"), () -> TomeConfig.DEFAULT_ALIASES, () -> "", NeoForgeConfig::isAlias);
        builder.pop();
        SPEC = builder.build();
    }

    private NeoForgeConfig() {
    }

    public static void apply(ModConfig config) {
        if (config.getSpec() == SPEC) {
            TomeConfig.load(DISABLE_OVERLAY.get(), ITEMS.get(), ALIASES.get());
        }
    }

    private static boolean isItem(Object value) {
        return value instanceof String string && string.matches("^.+:.+$");
    }

    private static boolean isAlias(Object value) {
        return value instanceof String string && string.matches("^.+=.+$");
    }
}
