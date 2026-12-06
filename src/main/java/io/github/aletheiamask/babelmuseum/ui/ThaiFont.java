package io.github.aletheiamask.babelmuseum.ui;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Offers the Thai font resource pack once per session. Minecraft's own font draws Thai vowel and tone marks as
 * separate letters; the pack swaps in a font for the Thai block only. Players may decline it.
 */
public final class ThaiFont {

    private static final UUID PACK_ID = UUID.nameUUIDFromBytes("babel-museum:thai-font".getBytes(StandardCharsets.UTF_8));
    private static final String RELEASE_URL =
            "https://github.com/aletheiamask/babel-museum/releases/download/v%s/babel-museum-thai-font.zip";

    private final JavaPlugin plugin;
    private final String builtInHash;
    private final Set<UUID> offered = new HashSet<>();

    public ThaiFont(JavaPlugin plugin) {
        this.plugin = plugin;
        this.builtInHash = readBuiltInHash(plugin);
    }

    private static String readBuiltInHash(JavaPlugin plugin) {
        try (InputStream in = plugin.getResource("thai-font.sha1")) {
            return in == null ? "" : new String(in.readAllBytes(), StandardCharsets.US_ASCII).trim();
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "could not read thai-font.sha1", e);
            return "";
        }
    }

    /** Sends the pack the first time this session the player walks in. */
    public void offer(Player p) {
        ConfigurationSection cfg = plugin.getConfig().getConfigurationSection("thai-font-pack");
        if (cfg != null && !cfg.getBoolean("enabled", true)) {
            return;
        }
        if (!offered.add(p.getUniqueId())) {
            return;
        }
        String url = cfg == null ? "" : cfg.getString("url", "");
        String hash = cfg == null ? "" : cfg.getString("sha1", "");
        if (url == null || url.isBlank()) {
            url = RELEASE_URL.formatted(plugin.getPluginMeta().getVersion());
            hash = builtInHash;
        }
        // An empty hash means the client skips the check (an admin hosting their own copy may not set one).
        ResourcePackInfo pack = ResourcePackInfo.resourcePackInfo(PACK_ID, URI.create(url.trim()),
                hash == null ? "" : hash.trim());
        p.sendResourcePacks(ResourcePackRequest.resourcePackRequest()
                .packs(pack)
                .replace(false)
                .required(false)
                // Shown before the pack loads, so it opens in English: plain Minecraft draws Thai marks apart.
                .prompt(Component.text("Thai font for Babel Museum: keeps Thai vowels and tone marks on their letters. "
                        + "(ฟอนต์ภาษาไทยของพิพิธภัณฑ์)"))
                .build());
    }

    public void forget(Player p) {
        offered.remove(p.getUniqueId());
    }
}
