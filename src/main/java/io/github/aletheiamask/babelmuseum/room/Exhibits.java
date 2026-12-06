package io.github.aletheiamask.babelmuseum.room;

import io.github.aletheiamask.babelmuseum.ui.Ui;
import io.github.aletheiamask.babelmuseum.world.Layout;
import io.papermc.paper.math.Position;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * Guides, wall panels, minecarts and per-player fake blocks. Spawned entities are never saved (non-persistent) and
 * their chunks keep a plugin ticket, so each start spawns exactly one fresh copy; {@link #clear()} sweeps leftovers
 * after a reload.
 */
public final class Exhibits {

    private final Plugin plugin;
    private final World world;
    private final NamespacedKey key;

    public Exhibits(Plugin plugin, World world) {
        this.plugin = plugin;
        this.world = world;
        this.key = new NamespacedKey(plugin, "exhibit");
    }

    public World world() {
        return world;
    }

    /** Runs on the next tick, after the server has sent its own block updates for a click. */
    public void later(Runnable task) {
        plugin.getServer().getScheduler().runTaskLater(plugin, task, 1L);
    }

    /** The exhibit id of an entity, or null if it is not ours. */
    public String idOf(Entity e) {
        return e.getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    public void tag(Entity e, String id) {
        e.setPersistent(false);
        e.getPersistentDataContainer().set(key, PersistentDataType.STRING, id);
    }

    /** Removes every museum entity in loaded chunks, e.g. left behind by /reload. */
    public void clear() {
        for (Entity e : world.getEntities()) {
            if (idOf(e) != null) {
                e.remove();
            }
        }
    }

    public void guide(double x, double z, float yaw, String name, String id) {
        Location at = hold(x, Layout.FLOOR + 1, z, yaw);
        world.spawn(at, Villager.class, v -> {
            tag(v, id);
            v.setAI(false);
            v.setInvulnerable(true);
            v.setSilent(true);
            v.setCollidable(false);
            v.setProfession(Villager.Profession.LIBRARIAN);
            v.customName(Component.text(name, Ui.GOLD));
            v.setCustomNameVisible(true);
        });
    }

    public TextDisplay panel(double x, double y, double z, Component text) {
        Location at = hold(x, y, z, 0);
        return world.spawn(at, TextDisplay.class, t -> {
            tag(t, "panel");
            t.text(text);
            t.setBillboard(Display.Billboard.VERTICAL);
            t.setLineWidth(260);
            t.setAlignment(TextDisplay.TextAlignment.CENTER);
            t.setBackgroundColor(Color.fromARGB(170, 20, 16, 12));
        });
    }

    /** A small floating marker such as "▲ ด้านบน". */
    public void marker(double x, double y, double z, Component text) {
        Location at = hold(x, y, z, 0);
        world.spawn(at, TextDisplay.class, t -> {
            tag(t, "panel");
            t.text(text);
            t.setBillboard(Display.Billboard.CENTER);
            t.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
            t.setShadowed(true);
        });
    }

    private Location hold(double x, double y, double z, float yaw) {
        Location at = new Location(world, x, y, z, yaw, 0);
        world.getChunkAt(at).addPluginChunkTicket(plugin);
        return at;
    }

    /** Shows one player a block that only they see. */
    public void fake(Player p, int x, int y, int z, Material m) {
        p.sendBlockChange(new Location(world, x, y, z), m.createBlockData());
    }

    /** Many fake blocks in one go: the client gets one packet per chunk section instead of one per block. */
    public void fake(Player p, Map<Position, BlockData> blocks) {
        p.sendMultiBlockChange(blocks);
    }

    /** What the world really has at a spot, to put into a {@link #fake(Player, Map)} batch. */
    public BlockData realData(int x, int y, int z) {
        return world.getBlockAt(x, y, z).getBlockData();
    }

    /** Puts back what the world really has at that spot, for one player. */
    public void real(Player p, int x, int y, int z) {
        BlockData data = world.getBlockAt(x, y, z).getBlockData();
        p.sendBlockChange(new Location(world, x, y, z), data);
    }
}
