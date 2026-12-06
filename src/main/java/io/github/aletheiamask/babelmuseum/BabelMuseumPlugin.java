package io.github.aletheiamask.babelmuseum;

import io.github.aletheiamask.babelmuseum.room.Exhibits;
import io.github.aletheiamask.babelmuseum.room.LibraryHall;
import io.github.aletheiamask.babelmuseum.room.Room1;
import io.github.aletheiamask.babelmuseum.room.Room2;
import io.github.aletheiamask.babelmuseum.room.Room3;
import io.github.aletheiamask.babelmuseum.room.Room4;
import io.github.aletheiamask.babelmuseum.room.Room5;
import io.github.aletheiamask.babelmuseum.room.Visitor;
import io.github.aletheiamask.babelmuseum.ui.Notebook;
import io.github.aletheiamask.babelmuseum.ui.ThaiFont;
import io.github.aletheiamask.babelmuseum.ui.Ui;
import io.github.aletheiamask.babelmuseum.world.Layout;
import io.github.aletheiamask.babelmuseum.world.LibraryGenerator;
import io.github.aletheiamask.babelmuseum.world.LibraryLayout;
import io.github.aletheiamask.babelmuseum.world.MuseumGenerator;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.GameMode;
import org.bukkit.GameRules;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.entity.ItemFrame;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class BabelMuseumPlugin extends JavaPlugin implements Listener {

    /** Players with this may build and keep their game mode inside the museum. */
    private static final String ADMIN = "babelmuseum.admin";
    /** Ticks between two accepted clicks on a board; a held mouse button repeats every 4. */
    private static final int CLICK_COOLDOWN = 5;

    private final Map<UUID, Visitor> visitors = new HashMap<>();
    private ThaiFont thaiFont;
    private World world;
    private Exhibits exhibits;
    private Notebook notebook;
    private Room1 room1;
    private Room2 room2;
    private Room3 room3;
    private Room4 room4;
    private Room5 room5;
    private World libraryWorld;
    private LibraryHall library;
    private int ticks;
    private NamespacedKey modeBefore;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        thaiFont = new ThaiFont(this);
        modeBefore = new NamespacedKey(this, "gamemode_before");
        world = new WorldCreator(Layout.WORLD).generator(new MuseumGenerator()).generateStructures(false).createWorld();
        if (world == null) {
            throw new IllegalStateException("could not create world " + Layout.WORLD);
        }
        quietWorld(world);
        libraryWorld = new WorldCreator(LibraryLayout.WORLD).generator(new LibraryGenerator())
                .generateStructures(false).createWorld();
        if (libraryWorld == null) {
            throw new IllegalStateException("could not create world " + LibraryLayout.WORLD);
        }
        quietWorld(libraryWorld);

        exhibits = new Exhibits(this, world);
        exhibits.clear();
        notebook = new Notebook(this);
        room1 = new Room1(exhibits, notebook, this::visitor);
        room2 = new Room2(exhibits, notebook, this::visitor);
        room3 = new Room3(exhibits, notebook, this::visitor);
        library = new LibraryHall(this, libraryWorld, exhibits, notebook, this::visitor);
        library.clear();
        library.warmUp();
        room4 = new Room4(exhibits, library, this::visitor);
        room5 = new Room5(exhibits, notebook);
        exhibits.panel(6.5, Layout.FLOOR + 3.2, 0.5, Component.text()
                .append(Ui.title("พิพิธภัณฑ์บาเบล")).append(Component.newline())
                .append(Component.text("ห้องสมุดที่มีหนังสือทุกเล่มที่เป็นไปได้ จะเป็นอย่างไร?", Ui.INK))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("เดินตรงไปเริ่มที่ห้อง 1 ·เปิดสมุดพกด้วย /notebook หรือ /สมุดพก",
                        NamedTextColor.GRAY))
                .build());
        exhibits.guide(4.5, -3.5, 90, "บรรณารักษ์ใหญ่", "lobby_guide");
        room1.spawn();
        room2.spawn();
        room3.spawn();
        room4.spawn();
        room5.spawn();

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::tick, 5L, 5L);
        getServer().getScheduler().runTaskTimer(this, room3::tickMachine, 1L, 1L);
        for (Player p : world.getPlayers()) {
            enterMuseum(p);
        }
        for (Player p : libraryWorld.getPlayers()) {
            enterMuseum(p);
        }
    }

    @Override
    public void onDisable() {
        if (exhibits != null) {
            exhibits.clear();
        }
        if (library != null) {
            library.clear();
        }
    }

    @Override
    public ChunkGenerator getDefaultWorldGenerator(String worldName, String id) {
        return LibraryLayout.WORLD.equals(worldName) ? new LibraryGenerator() : new MuseumGenerator();
    }

    private static void quietWorld(World w) {
        w.setDifficulty(Difficulty.PEACEFUL);
        w.setGameRule(GameRules.ADVANCE_TIME, false);
        w.setGameRule(GameRules.ADVANCE_WEATHER, false);
        w.setGameRule(GameRules.SPAWN_MOBS, false);
        w.setGameRule(GameRules.KEEP_INVENTORY, true);
        w.setTime(6000);
        w.setStorm(false);
        // The corridor runs 327,680 blocks; a short view keeps a full ride from writing a huge world to disk.
        w.setViewDistance(6);
        w.setSimulationDistance(4);
    }

    private Visitor visitor(Player p) {
        return visitors.computeIfAbsent(p.getUniqueId(), id -> new Visitor());
    }

    /** The museum and the library world: the same rules hold in both. */
    private boolean ours(World w) {
        return w.equals(world) || w.equals(libraryWorld);
    }

    private boolean inMuseum(Entity e) {
        return ours(e.getWorld());
    }

    private boolean isAdmin(Player p) {
        return p.hasPermission(ADMIN);
    }

    public void sendToMuseum(Player p) {
        boolean wasHere = p.getWorld().equals(world);
        p.teleport(world.getSpawnLocation().add(0.5, 0, 0.5));
        if (wasHere) {
            enterMuseum(p);
        }
    }

    /** Just inside room 3's door, facing south into the gallery. */
    private void sendToRoom3(Player p) {
        if (!inMuseum(p)) {
            return;
        }
        double x = (Layout.R3_DOOR_X0 + Layout.R3_DOOR_X1) / 2 + 0.5;
        p.teleport(new Location(world, x, Layout.FLOOR + 1, Layout.R3_MIN_Z + 2.5, 0, 0));
    }

    /**
     * Visitors play in adventure mode. Their own mode is saved together with the world they came from, so leaving
     * gives it back only on the way home; a creative world's mode never follows a player into a survival world.
     */
    private void enterMuseum(Player p, World from) {
        forgetRegion(p, visitor(p));
        giveNotebookLater(p);
        thaiFont.offer(p);
        if (isAdmin(p) || p.getGameMode() == GameMode.ADVENTURE || p.getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        if (from != null && !ours(from)) {
            p.getPersistentDataContainer().set(modeBefore, PersistentDataType.STRING,
                    p.getGameMode().name() + "|" + from.getUID());
        }
        p.setGameMode(GameMode.ADVENTURE);
    }

    private void enterMuseum(Player p) {
        enterMuseum(p, null);
    }

    /**
     * Makes the next tick treat the player as just arrived, after a teleport. Leaving room 2 this way (/museum, a
     * chat button) still counts as leaving it, so a race in progress ends and its Speed goes.
     */
    private void forgetRegion(Player p, Visitor v) {
        if (v.region == Layout.Region.ROOM2) {
            room2.leftRoom(p, v);
        }
        v.region = null;
    }

    /** A tick later, so it lands after a teleport, a respawn or a join has settled the inventory. */
    private void giveNotebookLater(Player p) {
        getServer().getScheduler().runTask(this, () -> {
            if (p.isOnline() && inMuseum(p) && !p.isDead()) {
                notebook.give(p);
            }
        });
    }

    private void leaveMuseum(Player p) {
        Visitor gone = visitors.remove(p.getUniqueId());
        if (gone != null) {
            library.forget(gone);
        }
        notebook.take(p);
        library.takeCards(p);
        Room2.clearSpeed(p);
        String saved = p.getPersistentDataContainer().get(modeBefore, PersistentDataType.STRING);
        p.getPersistentDataContainer().remove(modeBefore);
        if (isAdmin(p) || p.getGameMode() != GameMode.ADVENTURE) {
            return;
        }
        GameMode restore = Bukkit.getDefaultGameMode();
        if (saved != null) {
            String[] parts = saved.split("\\|", 2);
            if (parts.length == 2 && parts[1].equals(p.getWorld().getUID().toString())) {
                restore = GameMode.valueOf(parts[0]);
            }
        }
        p.setGameMode(restore);
    }

    private void redraw(Player p) {
        if (!p.isOnline() || !p.getWorld().equals(world)) {
            return;
        }
        Visitor v = visitor(p);
        room1.redraw(p, v);
        room2.redraw(p, v);
    }

    private void redrawRoom4(Player p) {
        if (p.isOnline() && p.getWorld().equals(world)) {
            room4.redraw(p, visitor(p));
        }
    }

    private void tick() {
        if (++ticks % 4 == 0) {
            room3.tickMeter();
        }
        for (Player p : world.getPlayers()) {
            Location at = p.getLocation();
            if (at.getY() < Layout.FLOOR - 24) {
                sendToMuseum(p);
                continue;
            }
            Visitor v = visitor(p);
            Layout.Region region = Layout.regionAt(at.getBlockX(), at.getBlockZ());
            if (region != v.region) {
                if (v.region == Layout.Region.ROOM2) {
                    room2.leftRoom(p, v);
                }
                v.region = region;
                if (region == Layout.Region.ROOM1 || region == Layout.Region.ROOM2) {
                    redraw(p);
                } else if (region == Layout.Region.ROOM3) {
                    room3.requestRedraw(p);
                } else if (region == Layout.Region.ROOM4) {
                    redrawRoom4(p);
                } else if (region == Layout.Region.ROOM5) {
                    room5.enter(p, v);
                }
            }
            if (region == Layout.Region.ROOM3) {
                room3.tick(p, v, Bukkit.getCurrentTick());
            }
            if (region == Layout.Region.ROOM2 || region == Layout.Region.CORRIDOR) {
                room2.tick(p, v);
            }
        }
        for (Player p : libraryWorld.getPlayers()) {
            library.tick(p, visitor(p));
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("คำสั่งนี้ใช้ในเกมเท่านั้น");
            return true;
        }
        switch (command.getName()) {
            case "museum" -> sendToMuseum(p);
            case "notebook" -> notebook.open(p);
            case "search" -> {
                if (!inMuseum(p)) {
                    p.sendMessage(Ui.say("บรรณารักษ์", "ค้นหาได้ในพิพิธภัณฑ์บาเบลเท่านั้น พิมพ์ /museum ก่อน"));
                } else {
                    library.search(p, String.join(" ", args), false);
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        if (alwaysMuseum()) {
            // Every join starts in the lobby; the world change, if any, runs enterMuseum.
            boolean wasHere = inMuseum(p);
            p.teleport(world.getSpawnLocation().add(0.5, 0, 0.5));
            if (wasHere) {
                enterMuseum(p);
            }
        } else if (inMuseum(p)) {
            enterMuseum(p);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Visitor gone = visitors.remove(e.getPlayer().getUniqueId());
        if (gone != null) {
            library.forget(gone);
        }
        Room2.clearSpeed(e.getPlayer());
        thaiFont.forget(e.getPlayer());
    }

    private boolean alwaysMuseum() {
        return getConfig().getBoolean("send-players-to-museum-on-join");
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        if (alwaysMuseum() || inMuseum(p)) {
            e.setRespawnLocation(world.getSpawnLocation().add(0.5, 0, 0.5));
            giveNotebookLater(p);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        // keep_inventory is on in both worlds; this is for deaths that still drop, e.g. a server that turned it off.
        e.getDrops().removeIf(notebook::isItem);
    }

    // The notebook stays with its visitor: it cannot be dropped, stored or framed.

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        ItemStack dropped = e.getItemDrop().getItemStack();
        if (notebook.isItem(dropped)) {
            e.setCancelled(true);
        } else if (library.isCard(dropped)) {
            // A card holds about 93 KB; cards on the ground would pile up in the world save.
            e.setCancelled(true);
            e.getPlayer().sendActionBar(Component.text("ใบที่อยู่ทิ้งไม่ได้ ถือไว้แล้วคลิกขวาที่เพื่อนเพื่อส่งต่อ",
                    NamedTextColor.YELLOW));
        }
    }

    /** The notebook and address cards stay in the player's own inventory, out of chests, frames and bundles. */
    private boolean kept(ItemStack item) {
        return notebook.isItem(item) || library.isCard(item);
    }

    private static boolean isBundle(ItemStack item) {
        return item != null && item.getType().name().endsWith("BUNDLE");
    }

    /** True when a click could carry the notebook or a card out of the player's own inventory, or into a bundle. */
    private boolean movesKeptItemOut(InventoryClickEvent e) {
        ItemStack current = e.getCurrentItem();
        ItemStack cursor = e.getCursor();
        if ((kept(cursor) && isBundle(current)) || (kept(current) && isBundle(cursor))) {
            return true;
        }
        if (e.getView().getTopInventory().getType() == InventoryType.CRAFTING) {
            return false;
        }
        if (kept(current) || kept(cursor)) {
            return true;
        }
        if (e.getHotbarButton() >= 0) {
            return kept(e.getWhoClicked().getInventory().getItem(e.getHotbarButton()));
        }
        return e.getClick() == org.bukkit.event.inventory.ClickType.SWAP_OFFHAND
                && kept(e.getWhoClicked().getInventory().getItemInOffHand());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent e) {
        Player p = e.getPlayer();
        if (inMuseum(p) && ours(e.getFrom())) {
            // Between the museum and the library: the same visit, but the library label stays behind.
            Visitor v = visitor(p);
            forgetRegion(p, v);
            if (e.getFrom().equals(libraryWorld)) {
                library.forget(v);
            }
        } else if (inMuseum(p)) {
            enterMuseum(p, e.getFrom());
        } else if (ours(e.getFrom())) {
            leaveMuseum(p);
        }
    }

    /** Fake blocks are wiped whenever the client is sent the real chunk again; draw them back. */
    @EventHandler
    public void onChunkSent(PlayerChunkLoadEvent e) {
        if (!e.getWorld().equals(world)) {
            return;
        }
        int minX = e.getChunk().getX() << 4;
        int minZ = e.getChunk().getZ() << 4;
        Player p = e.getPlayer();
        if (minX + 15 >= Layout.R1_MIN_X && minX <= Layout.HALL_X0 && minZ <= Layout.HALL_WALL_S) {
            exhibits.later(() -> redraw(p));
        }
        if (minX + 15 >= Layout.R3_MIN_X && minX <= Layout.R3_MAX_X
                && minZ + 15 >= Layout.R3_MIN_Z && minZ <= Layout.R3_MAX_Z) {
            room3.requestRedraw(p);
        }
        if (minX + 15 >= Layout.R4_MIN_X && minX <= Layout.R4_MAX_X
                && minZ + 15 >= Layout.R4_MIN_Z && minZ <= Layout.R4_MAX_Z) {
            exhibits.later(() -> redrawRoom4(p));
        }
    }

    /** Blocks that do something when clicked: boards, canvas, palette, pedestal, station, lever, gate, demo, shelves. */
    private boolean isExhibit(Player p, Block b) {
        if (p.getWorld().equals(libraryWorld)) {
            return LibraryHall.isShelf(b);
        }
        return Room1.onBoard(b) || Room2.onBoard(b) || Room2.isStation(b)
                || Room3.onCanvas(b) || Room3.onPalette(b) || Room3.onPedestal(b)
                || Room4.isLever(b) || Room4.isGate(b) || Room4.onDemo(b);
    }

    @EventHandler(ignoreCancelled = false)
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        Block b = e.getClickedBlock();
        boolean rightClick = e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK;
        // A book in hand opens on a right click, unless the click is on something the museum reacts to:
        // a visitor holding the notebook must still be able to flip a board or pull the lever.
        // The client follows a click on a plain block with a "use item" of its own; skip that echo of an exhibit click.
        boolean echo = e.getAction() == Action.RIGHT_CLICK_AIR && inMuseum(p)
                && Bukkit.getCurrentTick() - visitor(p).lastClickTick <= 2;
        if (rightClick && !echo && !(b != null && inMuseum(p) && isExhibit(p, b))) {
            if (notebook.isItem(e.getItem())) {
                e.setCancelled(true);
                notebook.open(p);
                return;
            }
            BigInteger card = library.cardBook(e.getItem());
            if (card != null) {
                e.setCancelled(true);
                library.readCard(p, card, 0);
                return;
            }
        }
        if (b == null || !inMuseum(p)) {
            return;
        }
        if (p.getWorld().equals(libraryWorld)) {
            // Shelves open the shelf menu; nothing else in the library reacts, so no vanilla book can be taken.
            e.setCancelled(true);
            if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getHand() == EquipmentSlot.HAND && LibraryHall.isShelf(b)) {
                Visitor v = visitor(p);
                int now = Bukkit.getCurrentTick();
                if (now - v.lastClickTick >= CLICK_COOLDOWN) {
                    v.lastClickTick = now;
                    library.openShelf(p, b);
                }
            }
            return;
        }
        if (Room4.isLever(b) || Room4.isGate(b) || Room4.onDemo(b)) {
            e.setCancelled(true);
            if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getHand() == EquipmentSlot.HAND) {
                Visitor v = visitor(p);
                int now = Bukkit.getCurrentTick();
                if (now - v.lastClickTick >= CLICK_COOLDOWN) {
                    v.lastClickTick = now;
                    if (Room4.isLever(b)) {
                        room4.pull(p, v);
                    } else if (Room4.isGate(b)) {
                        room4.enterLibrary(p);
                    } else {
                        room4.inspect(p, v, b);
                    }
                }
            }
            exhibits.later(() -> redrawRoom4(p));
            return;
        }
        boolean board = Room1.onBoard(b) || Room2.onBoard(b);
        boolean room3Target = Room3.onCanvas(b) || Room3.onPalette(b) || Room3.onPedestal(b);
        Action action = e.getAction();
        if (action == Action.RIGHT_CLICK_BLOCK && e.getHand() == EquipmentSlot.HAND) {
            Visitor v = visitor(p);
            int now = Bukkit.getCurrentTick();
            if (Room3.onCanvas(b)) {
                v.lastClickTick = now;
                room3.paint(p, v, b);
            } else if (room3Target && now - v.lastClickTick >= CLICK_COOLDOWN) {
                v.lastClickTick = now;
                if (Room3.onPalette(b)) {
                    room3.pickBrush(p, v, b);
                } else {
                    room3.turnPedestal(p, v);
                }
            } else if (board && now - v.lastClickTick >= CLICK_COOLDOWN) {
                v.lastClickTick = now;
                if (Room1.onBoard(b)) {
                    room1.click(p, v, b);
                } else {
                    room2.click(p, v, b);
                }
            } else if (Room2.isStation(b)) {
                room2.ride(p);
            }
        }
        if (board || room3Target || Room2.isStation(b)) {
            e.setCancelled(true);
        }
        // Any click near the exhibits (either hand, left or right) makes the server resend real blocks: redraw after.
        Layout.Region region = Layout.regionAt(b.getX(), b.getZ());
        if (region == Layout.Region.ROOM1 || region == Layout.Region.ROOM2) {
            exhibits.later(() -> redraw(p));
        } else if (region == Layout.Region.ROOM3) {
            room3.requestRedraw(p);
        }
    }

    @EventHandler
    public void onTalk(PlayerInteractEntityEvent e) {
        ItemStack inHand = e.getPlayer().getInventory().getItem(e.getHand());
        if (e.getRightClicked() instanceof ItemFrame && kept(inHand)) {
            e.setCancelled(true);
            return;
        }
        if (e.getRightClicked() instanceof Player friend && library.isCard(inHand)) {
            e.setCancelled(true);
            if (inMuseum(e.getPlayer())) {
                library.handCard(e.getPlayer(), friend, e.getHand());
            }
            return;
        }
        String id = exhibits.idOf(e.getRightClicked());
        if (id == null) {
            return;
        }
        if (!"cart".equals(id)) {
            e.setCancelled(true);
        }
        if (e.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player p = e.getPlayer();
        if ("lobby_guide".equals(id)) {
            p.sendMessage(Ui.say("บรรณารักษ์ใหญ่", "ยินดีต้อนรับ ที่นี่จะพาคุณไปดูว่าห้องสมุดที่มี \"ทุกอย่าง\" "
                    + "หน้าตาเป็นอย่างไร ทุกห้องมีประโยค \"อ๋อ!\" ให้เก็บลงสมุดพก เดินผ่านประตูข้างหน้าไปห้อง 1 ได้เลย"));
            p.sendMessage(Component.text("  ").append(Ui.button("เปิดสมุดพก", "สมุดพกของคุณ", notebook::open)));
            return;
        }
        if (!room1.talk(p, id) && !room2.talk(p, id) && !room3.talk(p, id) && !room4.talk(p, id)) {
            room5.talk(p, id);
        }
    }

    @EventHandler
    public void onLeaveCart(VehicleExitEvent e) {
        if (!(e.getVehicle() instanceof Minecart cart) || !inMuseum(cart)) {
            return;
        }
        getServer().getScheduler().runTask(this, cart::remove);
        if (e.getExited() instanceof Player p) {
            p.sendMessage(Ui.say("พนักงานรถราง", "ลงรถแล้ว จะขึ้นอีกก็ไปที่สถานีหัวทางเดิน หรือ")
                    .append(Component.text(" "))
                    .append(Ui.button("กลับห้องโถง", "/museum", this::sendToMuseum))
                    .append(Component.text(" "))
                    .append(Ui.button("ไปห้อง 3 · หอภาพ", "ประตูทางใต้ของห้อง 2", this::sendToRoom3)));
        }
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent e) {
        if (movesKeptItemOut(e)) {
            e.setCancelled(true);
            return;
        }
        if (e.getView().getTopInventory().getHolder(false) instanceof LibraryHall.ShelfMenu menu) {
            e.setCancelled(true);
            if (e.getWhoClicked() instanceof Player p && e.getClickedInventory() == e.getView().getTopInventory()) {
                library.clickMenu(p, menu, e.getSlot());
            }
        }
    }

    @EventHandler
    public void onMenuDrag(InventoryDragEvent e) {
        boolean notebookOut = kept(e.getOldCursor())
                && e.getView().getTopInventory().getType() != InventoryType.CRAFTING;
        if (notebookOut || e.getView().getTopInventory().getHolder(false) instanceof LibraryHall.ShelfMenu) {
            e.setCancelled(true);
        }
    }

    // Nothing in the museum can be broken, placed, hurt or starve, except by admins.

    private void protect(Player p, Cancellable e) {
        if (inMuseum(p) && !isAdmin(p)) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        protect(e.getPlayer(), e);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        protect(e.getPlayer(), e);
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketEmptyEvent e) {
        protect(e.getPlayer(), e);
    }

    @EventHandler
    public void onBucketFill(PlayerBucketFillEvent e) {
        protect(e.getPlayer(), e);
    }

    @EventHandler
    public void onHangingBreak(HangingBreakByEntityEvent e) {
        if (e.getRemover() instanceof Player p) {
            protect(p, e);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (inMuseum(e.getEntity())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onHunger(FoodLevelChangeEvent e) {
        if (inMuseum(e.getEntity())) {
            e.setCancelled(true);
        }
    }
}
