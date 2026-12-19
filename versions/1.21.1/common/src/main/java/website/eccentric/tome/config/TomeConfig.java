package website.eccentric.tome.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TomeConfig {
    public static final List<String> DEFAULT_ITEMS = List.of(
            "actuallyadditions:booklet", "ad_astra:astrodux", "ae2:guide", "alexsmobs:animal_dictionary",
            "ars_nouveau:worn_notebook", "compactmachines:personal_shrinking_device",
            "cookingforblockheads:no_filter_edition", "draconicevolution:info_tablet",
            "enigmaticlegacy:the_acknowledgment", "eternal_starlight:book", "evilcraft:origins_of_darkness",
            "iceandfire:bestiary", "immersiveengineering:manual",
            "integrateddynamics:on_the_dynamics_of_integration", "merrymaking:merrymanual",
            "nautec:nautec_guide", "occultism:dictionary_of_spirits", "paganbless:pagan_guide",
            "powah:book", "rootsclassic:runic_tablet", "securitycraft:sc_manual",
            "tconstruct:fantastic_foundry", "tconstruct:materials_and_you",
            "tconstruct:mighty_smelting", "tconstruct:puny_smelting", "tconstruct:tinkers_gadgetry",
            "theoneprobe:probenote", "fargostalismans:guide_book", "solonion:food_book",
            "rftoolsbase:manual", "modern_industrialization:guidebook",
            "tide:fishing_journal", "auroral:guide", "gaze:encyclopedia_unveiled", "malum:encyclopedia_arcana",
            "malum:encyclopedia_esoterica", "neovitae:guide_book", "silentgear:guide_book"
    );
    public static final List<String> DEFAULT_ALIASES = List.of(
            "mythicbotany=botania",
            "integratedtunnels=integrateddynamics",
            "integratedterminals=integrateddynamics",
            "integratedcrafting=integrateddynamics",
            "rftoolsbuilder=rftoolsbase",
            "rftoolscontrol=rftoolsbase",
            "rftoolsdim=rftoolsbase",
            "rftoolspower=rftoolsbase",
            "rftoolsstorage=rftoolsbase",
            "rftoolsutility=rftoolsbase",
            "rftoolspower=rftoolsbase",
            "deepresonance=rftoolsbase",
            "xnet=rftoolsbase",
            "mysticalaggraditions=mysticalagriculture"
    );

    private static final String LISTS_URL = "https://raw.githubusercontent.com/Porting-Dead-Mods/EccentricTome-Updated/refs/heads/main/configs/";
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final Set<String> ALWAYS_ALLOWED = Set.of("patchouli", "modonomicon");

    private static volatile boolean disableOverlay;
    private static volatile Set<String> items = Set.copyOf(DEFAULT_ITEMS);
    private static volatile Map<String, String> aliases = Map.of();
    private static List<String> localItems = DEFAULT_ITEMS;
    private static List<String> localAliases = DEFAULT_ALIASES;
    private static List<String> remoteItems = List.of();
    private static List<String> remoteAliases = List.of();
    private static boolean downloadStarted;

    private TomeConfig() {
    }

    public static synchronized void load(boolean disableOverlay, List<? extends String> items, List<? extends String> aliases) {
        TomeConfig.disableOverlay = disableOverlay;
        localItems = List.copyOf(items);
        localAliases = List.copyOf(aliases);
        rebuild();
        if (!downloadStarted) {
            downloadStarted = true;
            Thread thread = new Thread(TomeConfig::download, "Eccentric Tome list download");
            thread.setDaemon(true);
            thread.start();
        }
    }

    public static boolean disableOverlay() {
        return disableOverlay;
    }

    public static boolean isAllowed(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return ALWAYS_ALLOWED.contains(id.getNamespace()) || items.contains(id.toString()) || items.contains(id + ":" + stack.getDamageValue());
    }

    public static String alias(String mod) {
        return aliases.getOrDefault(mod, mod);
    }

    private static void rebuild() {
        Set<String> allItems = new HashSet<>(remoteItems);
        allItems.addAll(localItems);
        Map<String, String> allAliases = new HashMap<>();
        for (String alias : remoteAliases) {
            put(allAliases, alias);
        }
        for (String alias : localAliases) {
            put(allAliases, alias);
        }
        items = Set.copyOf(allItems);
        aliases = Map.copyOf(allAliases);
    }

    private static void put(Map<String, String> aliases, String alias) {
        String[] parts = alias.split("=", 2);
        if (parts.length == 2) {
            aliases.put(parts[0].trim(), parts[1].trim());
        }
    }

    private static void download() {
        HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).followRedirects(HttpClient.Redirect.NORMAL).build();
        List<String> downloadedItems = fetch(client, "items.txt");
        List<String> downloadedAliases = fetch(client, "aliases.txt");
        synchronized (TomeConfig.class) {
            remoteItems = downloadedItems;
            remoteAliases = downloadedAliases;
            rebuild();
        }
    }

    private static List<String> fetch(HttpClient client, String file) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(LISTS_URL + file)).timeout(TIMEOUT).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return List.of();
            }
            return response.body().lines().map(String::trim).filter(line -> !line.isEmpty() && !line.startsWith("#")).toList();
        } catch (IOException e) {
            return List.of();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return List.of();
        }
    }
}
