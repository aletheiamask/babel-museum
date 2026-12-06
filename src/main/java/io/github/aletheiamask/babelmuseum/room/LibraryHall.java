package io.github.aletheiamask.babelmuseum.room;

import io.github.aletheiamask.babelmuseum.core.Alphabet;
import io.github.aletheiamask.babelmuseum.core.Fmt;
import io.github.aletheiamask.babelmuseum.core.Library;
import io.github.aletheiamask.babelmuseum.ui.Notebook;
import io.github.aletheiamask.babelmuseum.ui.Ui;
import io.github.aletheiamask.babelmuseum.world.LibraryLayout;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * Room 4 proper, the library world: a row of hexagons whose room numbers belong to whoever is looking. Each player
 * carries a base room number; the hexagon q steps east of the first one is room (base + q) mod rooms, so search only
 * has to change the base (docs/algorithm.md §4). Books are computed off the main thread when opened.
 */
public final class LibraryHall {

    private static final String WHO = "บรรณารักษ์";
    /** Pages of a book sent at once; 41 × 10 = 410. */
    private static final int CHUNK = 41;
    private static final String[] WALLS = {"ตะวันออกเฉียงเหนือ", "ตะวันออกเฉียงใต้", "ตะวันตกเฉียงใต้", "ตะวันตกเฉียงเหนือ"};
    private static final int[] MA = Alphabet.encode("มา");
    private static final Random RANDOM = new SecureRandom();

    private final Plugin plugin;
    private final World world;
    private final Exhibits exhibits;
    private final Notebook notebook;
    private final Function<Player, Visitor> visitors;
    private final NamespacedKey baseKey;
    private final NamespacedKey cardKey;
    /** foundQuery for a book reached through an address card rather than a search. */
    private static final String CARD_QUERY = "\u0000card";
    /** Each card holds the whole book number (about 93 KB), so a player carries only a few. */
    public static final int MAX_CARDS = 4;

    public LibraryHall(Plugin plugin, World world, Exhibits exhibits, Notebook notebook,
            Function<Player, Visitor> visitors) {
        this.plugin = plugin;
        this.world = world;
        this.exhibits = exhibits;
        this.notebook = notebook;
        this.visitors = visitors;
        this.baseKey = new NamespacedKey(plugin, "library_base");
        this.cardKey = new NamespacedKey(plugin, "address_card");
    }

    public World world() {
        return world;
    }

    /** Derives P's constants and warms the JIT so the first visitor's first book opens quickly. */
    public void warmUp() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> Library.read(BigInteger.ZERO));
    }

    /** Removes every label left in the library world, e.g. after /reload. */
    public void clear() {
        for (Entity e : world.getEntities()) {
            if (exhibits.idOf(e) != null) {
                e.remove();
            }
        }
    }

    // Moving around

    public void enter(Player p) {
        Visitor v = visitors.apply(p);
        base(p, v);
        v.libraryRoom = Integer.MIN_VALUE;
        p.teleport(world.getSpawnLocation());
        p.playSound(p.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 0.6f, 0.8f);
    }

    private BigInteger base(Player p, Visitor v) {
        if (v.libraryBase == null) {
            byte[] saved = p.getPersistentDataContainer().get(baseKey, PersistentDataType.BYTE_ARRAY);
            v.libraryBase = saved != null ? new BigInteger(1, saved).mod(Library.rooms()) : Library.randomRoom(RANDOM);
            saveBase(p, v);
        }
        return v.libraryBase;
    }

    private void saveBase(Player p, Visitor v) {
        p.getPersistentDataContainer().set(baseKey, PersistentDataType.BYTE_ARRAY, v.libraryBase.toByteArray());
    }

    /** The room number of the hexagon a player stands in. */
    private BigInteger roomHere(Player p, Visitor v) {
        return Library.roomAt(base(p, v), LibraryLayout.roomOf(p.getLocation().getBlockX()));
    }

    /** Makes the hexagon the player stands in (or the first one, from outside the library) hold {@code room}. */
    private void moveTo(Player p, Visitor v, BigInteger room) {
        boolean here = p.getWorld().equals(world);
        long q = here ? LibraryLayout.roomOf(p.getLocation().getBlockX()) : 0;
        v.libraryBase = room.subtract(BigInteger.valueOf(q)).mod(Library.rooms());
        saveBase(p, v);
        v.libraryRoom = Integer.MIN_VALUE;
        if (!here) {
            p.teleport(world.getSpawnLocation());
        }
    }

    /** Called a few times a second for every player in the library world. */
    public void tick(Player p, Visitor v) {
        Location at = p.getLocation();
        if (at.getY() < LibraryLayout.FLOOR - 24) {
            p.teleport(world.getSpawnLocation());
            return;
        }
        int q = LibraryLayout.roomOf(at.getBlockX());
        if (q == v.libraryRoom && v.libraryLabel != null && v.libraryLabel.isValid()) {
            return;
        }
        v.libraryRoom = q;
        BigInteger room = Library.roomAt(base(p, v), q);
        Component text = Component.text()
                .append(Ui.title("ห้อง " + roomName(room))).append(Component.newline())
                .append(Component.text("เลขห้องยาว " + Fmt.grouped(Library.roomLetters())
                        + " ตัวอักษร เห็นแค่ต้นกับท้าย (_ คือช่องว่าง)", Ui.INK)).append(Component.newline())
                .append(Component.text(room.equals(Library.rooms().subtract(BigInteger.ONE))
                        ? "ห้องสุดท้ายของห้องสมุด มีหนังสือแค่ " + Library.lastRoomBooks() + " เล่ม ห้องถัดไปวนกลับไปห้องแรก"
                        : "4 ผนัง × 5 ชั้น × 32 เล่ม = " + Library.PER_ROOM + " เล่ม · คลิกขวาชั้นหนังสือเพื่อเลือกเล่ม",
                        NamedTextColor.GRAY)).append(Component.newline())
                .append(Component.text("/ค้นหา <ข้อความ> · /museum กลับพิพิธภัณฑ์", NamedTextColor.GRAY))
                .build();
        Location where = new Location(world, LibraryLayout.centreX(q) + 0.5, LibraryLayout.FLOOR + 3.6, 0.5);
        if (v.libraryLabel == null || !v.libraryLabel.isValid()) {
            v.libraryLabel = world.spawn(where, TextDisplay.class, t -> {
                exhibits.tag(t, "library_label");
                t.setVisibleByDefault(false);
                t.setBillboard(Display.Billboard.VERTICAL);
                t.setLineWidth(300);
                t.setAlignment(TextDisplay.TextAlignment.CENTER);
                t.setBackgroundColor(Color.fromARGB(170, 20, 16, 12));
                t.text(text);
            });
            p.showEntity(plugin, v.libraryLabel);
        } else {
            v.libraryLabel.teleport(where);
            v.libraryLabel.text(text);
        }
    }

    /** Drops the player's label; called when they leave the library or the server. */
    public void forget(Visitor v) {
        if (v.libraryLabel != null) {
            v.libraryLabel.remove();
            v.libraryLabel = null;
        }
        v.libraryRoom = Integer.MIN_VALUE;
    }

    /** "ก_มา…ไๆ": the first and last six letters of a room number. */
    static String roomName(BigInteger room) {
        int[] d = Library.roomDigits(room);
        return show(Alphabet.decode(d, 0, 6)) + "…" + show(Alphabet.decode(d, d.length - 6, d.length));
    }

    private static String show(String letters) {
        return letters.replace(' ', '_');
    }

    private static String place(Library.Address a) {
        return "ผนัง" + WALLS[a.wall()] + " ชั้น " + (a.shelf() + 1) + " เล่ม " + (a.volume() + 1);
    }

    // Shelves

    public static boolean isShelf(Block b) {
        return LibraryLayout.wallAt(b.getX(), b.getZ()) >= 0 && LibraryLayout.shelfAt(b.getY()) >= 0;
    }

    /** One shelf of one wall, as a chest of its 32 books. */
    public static final class ShelfMenu implements InventoryHolder {
        final BigInteger room;
        final int wall;
        final int shelf;
        private Inventory inventory;

        ShelfMenu(BigInteger room, int wall, int shelf) {
            this.room = room;
            this.wall = wall;
            this.shelf = shelf;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public void openShelf(Player p, Block b) {
        Visitor v = visitors.apply(p);
        int wall = LibraryLayout.wallAt(b.getX(), b.getZ());
        int shelf = LibraryLayout.shelfAt(b.getY());
        BigInteger room = Library.roomAt(base(p, v), LibraryLayout.roomOf(b.getX()));
        ShelfMenu menu = new ShelfMenu(room, wall, shelf);
        menu.inventory = Bukkit.createInventory(menu, 36,
                Component.text("ผนัง" + WALLS[wall] + " · ชั้น " + (shelf + 1) + " จาก 5"));
        Library.Address found = v.found == null ? null : Library.address(v.found.book());
        for (int vol = 0; vol < Library.VOLUMES; vol++) {
            Library.Address a = new Library.Address(room, wall, shelf, vol);
            if (!a.exists()) {
                menu.inventory.setItem(vol, item(Material.GRAY_STAINED_GLASS_PANE, "ที่ว่าง",
                        "ห้องสุดท้ายมีหนังสือแค่ " + Library.lastRoomBooks() + " เล่ม"));
                continue;
            }
            boolean mine = a.equals(found);
            ItemStack book = item(mine ? Material.ENCHANTED_BOOK : Material.BOOK, "เล่ม " + (vol + 1),
                    mine ? (CARD_QUERY.equals(v.foundQuery) ? "เล่มจากใบที่อยู่ของคุณ"
                            : "เล่มที่คุณค้นหา: \"" + v.foundQuery + "\"") : "คลิกเพื่อเปิดอ่าน");
            menu.inventory.setItem(vol, book);
        }
        menu.inventory.setItem(35, item(Material.PAPER, "ชั้นนี้มี 32 เล่ม",
                "ทุกห้องมี 4 ผนัง ผนังละ 5 ชั้น ชั้นละ 32 เล่ม เหมือนในเรื่องสั้น",
                "ไม่มีหนังสือเก็บไว้จริง ทุกหน้าคำนวณขึ้นตอนคุณเปิด"));
        p.openInventory(menu.inventory);
        p.playSound(p.getLocation(), Sound.BLOCK_CHISELED_BOOKSHELF_PICKUP, 0.8f, 1f);
    }

    private static ItemStack item(Material m, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        it.editMeta(meta -> {
            meta.displayName(Component.text(name, Ui.GOLD).decoration(TextDecoration.ITALIC, false));
            List<Component> lines = new ArrayList<>();
            for (String l : lore) {
                lines.add(Component.text(l, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            }
            meta.lore(lines);
        });
        return it;
    }

    /** A click inside a shelf menu; the caller has already cancelled the event. */
    public void clickMenu(Player p, ShelfMenu menu, int slot) {
        if (slot < 0 || slot >= Library.VOLUMES) {
            return;
        }
        Library.Address a = new Library.Address(menu.room, menu.wall, menu.shelf, slot);
        if (!a.exists()) {
            return;
        }
        Visitor v = visitors.apply(p);
        BigInteger book = a.book();
        boolean found = v.found != null && v.found.book().equals(book);
        int chunk = found && v.found.at() >= 0 ? v.found.at() / Library.PAGE_LETTERS / CHUNK : 0;
        // Close first, on the next tick: a close sent after the book would shut the book too.
        Bukkit.getScheduler().runTask(plugin, () -> {
            p.closeInventory();
            read(p, book, chunk, !found);
        });
    }

    // Reading

    /** Opens pages chunk·41 .. chunk·41+40 of a book, computing its text first if it is not the cached one. */
    private void read(Player p, BigInteger book, int chunk, boolean firstLook) {
        Visitor v = visitors.apply(p);
        if (book.equals(v.openBook) && v.openText != null) {
            show(p, v, book, chunk);
            return;
        }
        compute(p, v, () -> Library.read(book), text -> {
            v.openBook = book;
            v.openText = text;
            show(p, v, book, chunk);
            if (firstLook) {
                commentOnRandomBook(p, text);
            }
        });
    }

    /** Runs a slow step off the main thread and hands the result back on it, one at a time per player. */
    private <T> void compute(Player p, Visitor v, java.util.function.Supplier<T> work, Consumer<T> then) {
        if (v.libraryBusy) {
            p.sendActionBar(Component.text("กำลังคำนวณหนังสืออยู่ รอสักครู่…", Ui.GOLD));
            return;
        }
        v.libraryBusy = true;
        p.sendActionBar(Component.text("กำลังคำนวณหนังสือ " + Fmt.grouped(Library.LETTERS) + " ตัวอักษร…", Ui.GOLD));
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            T result;
            try {
                result = work.get();
            } catch (RuntimeException e) {
                plugin.getLogger().warning("library computation failed: " + e);
                Bukkit.getScheduler().runTask(plugin, () -> v.libraryBusy = false);
                return;
            }
            Bukkit.getScheduler().runTask(plugin, () -> {
                v.libraryBusy = false;
                if (p.isOnline()) {
                    then.accept(result);
                }
            });
        });
    }

    private void show(Player p, Visitor v, BigInteger book, int chunk) {
        Library.Address a = Library.address(book);
        int[] text = v.openText;
        Library.Found f = v.found != null && v.found.book().equals(book) ? v.found : null;
        int first = chunk * CHUNK;
        int last = Math.min(Library.PAGES, first + CHUNK) - 1;

        List<Component> pages = new ArrayList<>();
        pages.add(heading("ห้อง " + roomName(a.room()))
                .append(Component.text(place(a) + "\n\nหน้า " + (first + 1) + "–" + (last + 1) + " จาก "
                        + Library.PAGES + "\n\n", NamedTextColor.BLACK))
                .append(nav(p, book, chunk))
                .append(f != null && f.at() >= 0 ? Component.text("\n\nข้อความที่คุณค้นหาอยู่หน้า "
                        + (f.at() / Library.PAGE_LETTERS + 1) + " เป็นตัวสีแดง", NamedTextColor.DARK_RED) : Component.empty()));
        for (int page = first; page <= last; page++) {
            pages.add(page(text, page, f));
        }
        pages.add(heading("หน้า " + (last + 1) + " จบช่วงนี้").append(nav(p, book, chunk))
                .append(Component.text("\n\n").append(Ui.button("รับใบที่อยู่ของเล่มนี้",
                        "ใบที่อยู่หนาเท่าหนังสือทั้งเล่ม ส่งต่อให้เพื่อนได้", pl -> giveCard(pl, book)))));
        p.openBook(Book.book(Component.text("เล่ม " + (a.volume() + 1)), Component.text("ห้องสมุดแห่งบาเบล"), pages));

        if (f != null) {
            notebook.unlock(p, Notebook.Entry.ROOM4);
        }
    }

    private Component nav(Player p, BigInteger book, int chunk) {
        TextComponent.Builder out = Component.text();
        if (chunk > 0) {
            out.append(Ui.button("◀ หน้า " + ((chunk - 1) * CHUNK + 1) + "–" + (chunk * CHUNK), "ช่วงก่อนหน้า",
                    pl -> read(pl, book, chunk - 1, false)));
            out.append(Component.text(" "));
        }
        if ((chunk + 1) * CHUNK < Library.PAGES) {
            out.append(Ui.button("หน้า " + ((chunk + 1) * CHUNK + 1) + "–" + Math.min(Library.PAGES, (chunk + 2) * CHUNK)
                    + " ▶", "ช่วงถัดไป", pl -> read(pl, book, chunk + 1, false)));
        }
        return out.build();
    }

    /** One page: 14 lines of 26 letters, the searched text in red. */
    private static Component page(int[] text, int page, Library.Found f) {
        TextComponent.Builder out = Component.text();
        int from = page * Library.PAGE_LETTERS;
        StringBuilder run = new StringBuilder();
        boolean runRed = false;
        for (int i = 0; i < Library.PAGE_LETTERS; i++) {
            int k = from + i;
            boolean red = f != null && f.at() >= 0 && k >= f.at() && k < f.at() + f.length();
            if (red != runRed && run.length() > 0) {
                out.append(letters(run.toString(), runRed));
                run.setLength(0);
            }
            runRed = red;
            if (i > 0 && i % Library.PER_LINE == 0) {
                run.append('\n');
            }
            run.append(Alphabet.letter(text[k]));
        }
        out.append(letters(run.toString(), runRed));
        return out.build();
    }

    private static Component letters(String s, boolean red) {
        // Not bold: bold adds a pixel per letter and a full line would wrap.
        return red ? Component.text(s, NamedTextColor.RED, TextDecoration.UNDERLINED) : Component.text(s, NamedTextColor.BLACK);
    }

    private static Component heading(String text) {
        return Component.text(text + "\n\n", NamedTextColor.DARK_RED, TextDecoration.BOLD);
    }

    /** The "random pick" activity: short words turn up all the time, meaningful sentences essentially never. */
    private void commentOnRandomBook(Player p, int[] text) {
        double expected = (Library.LETTERS - 1) / Math.pow(Alphabet.SIZE, 2);
        p.sendMessage(Ui.say(WHO, "เล่มนี้มีคำว่า \"มา\" อยู่ " + Fmt.grouped(Library.count(text, MA))
                + " ที่ (เล่มทั่วไปมีราว " + Math.round(expected) + " ที่) คำสั้น ๆ เจอบ่อย "
                + "แต่ข้อความที่ตั้งใจเขียนยาว 10 ตัวอักษร จะเจอแค่ราว 1 ใน " + Fmt.approx(Library.oneBookIn(10))
                + " เล่ม ส่วนประโยค 40 ตัวอักษร เจอ 1 ใน " + Fmt.approx(Library.oneBookIn(40)) + " เล่ม"));
    }

    // Search

    public void search(Player p, String query, boolean exact) {
        Visitor v = visitors.apply(p);
        Set<Character> missing = Alphabet.missing(query);
        if (query.isEmpty()) {
            p.sendMessage(Ui.say(WHO, "พิมพ์ /ค้นหา ตามด้วยข้อความ เช่น /ค้นหา มาหาเรา"));
            return;
        }
        if (!missing.isEmpty()) {
            String list = missing.stream().map(c -> c == ' ' ? "ช่องว่าง" : "\"" + c + "\"")
                    .collect(Collectors.joining(" "));
            String kept = query.chars().filter(c -> Alphabet.digit((char) c) >= 0)
                    .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString().trim();
            p.sendMessage(Ui.say(WHO, "ห้องสมุดนี้ไม่มีตัวอักษร " + list + " มีแค่ 32 ตัวนี้: "
                    + Alphabet.LETTERS.trim() + " กับช่องว่าง ในเรื่องสั้นก็ใช้ตัวอักษรชุดจำกัดเหมือนกัน "
                    + "อะไรที่เขียนด้วยตัวอื่นจึงหาในนี้ไม่เจอ"));
            if (!kept.isEmpty()) {
                p.sendMessage(Component.text("  ").append(Ui.button("ค้นหา \"" + kept + "\" แทน",
                        "ตัดตัวอักษรที่ไม่มีออก", pl -> search(pl, kept, exact))));
            }
            return;
        }
        int[] letters = Alphabet.encode(query);
        compute(p, v, () -> Library.search(letters, exact, RANDOM), found -> {
            v.found = found;
            v.foundQuery = query;
            v.openBook = null;
            v.openText = null;
            Library.Address a = Library.address(found.book());
            moveTo(p, v, a.room());
            int page = found.at() / Library.PAGE_LETTERS;
            int line = found.at() % Library.PAGE_LETTERS / Library.PER_LINE;
            p.playSound(p.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.7f, 1.2f);
            p.sendMessage(Component.empty());
            p.sendMessage(Ui.say(WHO, "เจอแล้ว! \"" + query + "\" อยู่ในห้อง " + roomName(a.room()) + " " + place(a)
                    + " หน้า " + (page + 1) + " บรรทัด " + (line + 1)
                    + (exact ? " ตั้งแต่ตัวแรก และที่เหลือทั้งเล่มเป็นช่องว่าง" : " ปนอยู่กับตัวอักษรมั่ว ๆ")
                    + " ตอนนี้คุณยืนอยู่ในห้องนั้นแล้ว เปิดชั้นนั้นดู เล่มนั้นจะเป็นสีม่วง"));
            p.sendMessage(Ui.say(WHO, "สังเกตไหม ฉันไม่ได้เดินหาเลย ฉันเอาข้อความของคุณ"
                    + (exact ? "มาเติมช่องว่าง" : "มาเติมตัวอักษรสุ่ม") + "จนเต็มเล่ม แล้วคำนวณย้อนกลับว่าเล่มนี้อยู่ตรงไหน "
                    + "ที่อยู่ที่ได้จึงยาวเกือบเท่าหนังสือ แค่เลขห้องก็ยาว " + Fmt.grouped(Library.roomLetters()) + " ตัวอักษร"));
            p.sendMessage(Component.text("  ")
                    .append(Ui.button("เปิดเล่มนี้", "เปิดไปที่หน้าที่มีข้อความ", pl -> read(pl, found.book(),
                            found.at() / Library.PAGE_LETTERS / CHUNK, false)))
                    .append(Component.text(" "))
                    .append(Ui.button("อีกเล่มที่มีข้อความนี้", "ข้อความเดิม แต่ตัวอักษรรอบ ๆ ต่างไป",
                            pl -> search(pl, query, false)))
                    .append(Component.text(" "))
                    .append(Ui.button("แบบตรงตัว", "ข้อความอยู่ต้นเล่ม ที่เหลือเป็นช่องว่าง", pl -> search(pl, query, true)))
                    .append(Component.text(" "))
                    .append(Ui.button("รับใบที่อยู่", "ใบที่อยู่ของเล่มนี้ ส่งต่อให้เพื่อนได้", pl -> giveCard(pl, found.book()))));
        });
    }

    // Address cards

    /** A written book that carries a book number; right-clicking it opens the full address. */
    /**
     * Why this player cannot take a card for this book right now, or null if they can. A card carries the whole book
     * number (about 93 KB), so a player holds at most a few, never two of the same, and only inside the museum.
     */
    private String cardRefusal(Player p, BigInteger book) {
        if (!p.getWorld().equals(world) && !p.getWorld().equals(exhibits.world())) {
            return "ใบที่อยู่ใช้ได้ในพิพิธภัณฑ์บาเบลเท่านั้น";
        }
        int cards = 0;
        for (ItemStack held : p.getInventory().getContents()) {
            BigInteger has = cardBook(held);
            if (book.equals(has)) {
                return "มีใบที่อยู่ของเล่มนี้อยู่แล้วในกระเป๋า";
            }
            if (has != null) {
                cards++;
            }
        }
        if (cards >= MAX_CARDS) {
            return "ถือใบที่อยู่ได้ครั้งละ " + MAX_CARDS + " ใบ ส่งต่อให้เพื่อนสักใบก่อน";
        }
        if (p.getInventory().firstEmpty() < 0) {
            return "กระเป๋าเต็ม ต้องมีที่ว่างสักช่อง";
        }
        return null;
    }

    private void giveCard(Player p, BigInteger book) {
        String refusal = cardRefusal(p, book);
        if (refusal != null) {
            p.sendMessage(Ui.say(WHO, refusal));
            return;
        }
        p.getInventory().addItem(newCard(book));
        p.sendMessage(Ui.say(WHO, "ใส่ใบที่อยู่ไว้ในกระเป๋าคุณแล้ว ส่งให้เพื่อนได้โดยถือใบไว้แล้วคลิกขวาที่เพื่อน "
                + "เพื่อนถือแล้วคลิกขวาก็จะไปที่เล่มเดียวกัน เลขห้องในใบยาว " + Fmt.grouped(Library.roomLetters())
                + " ตัวอักษร หนาพอ ๆ กับหนังสือหนึ่งเล่ม"));
    }

    /** Moves the card in the giver's hand to a friend, if the friend can take it. Cards are never dropped. */
    public void handCard(Player from, Player to, EquipmentSlot hand) {
        ItemStack held = from.getInventory().getItem(hand);
        BigInteger book = cardBook(held);
        if (book == null) {
            return;
        }
        String refusal = cardRefusal(to, book);
        if (refusal != null) {
            from.sendMessage(Ui.say(WHO, "ส่งให้ " + to.getName() + " ไม่ได้: " + refusal));
            return;
        }
        from.getInventory().setItem(hand, null);
        to.getInventory().addItem(newCard(book));
        from.sendMessage(Ui.say(WHO, "ส่งใบที่อยู่ให้ " + to.getName() + " แล้ว"));
        to.sendMessage(Ui.say(WHO, from.getName() + " ส่งใบที่อยู่ให้คุณ ถือไว้แล้วคลิกขวาเพื่อไปที่เล่มนั้น"));
    }

    private ItemStack newCard(BigInteger book) {
        Library.Address a = Library.address(book);
        ItemStack card = new ItemStack(Material.WRITTEN_BOOK);
        card.editMeta(BookMeta.class, meta -> {
            meta.title(Component.text("ใบที่อยู่"));
            meta.author(Component.text("ห้องสมุดแห่งบาเบล"));
            meta.addPages(Component.text("ใบที่อยู่\n\nถือไว้แล้วคลิกขวา เพื่ออ่านที่อยู่เต็มและไปที่เล่มนี้ "
                    + "(ใช้ได้ในพิพิธภัณฑ์บาเบล)"));
            meta.lore(List.of(Component.text("ห้อง " + roomName(a.room()), NamedTextColor.GRAY),
                    Component.text(place(a), NamedTextColor.GRAY)));
            meta.getPersistentDataContainer().set(cardKey, PersistentDataType.BYTE_ARRAY, book.toByteArray());
        });
        return card;
    }

    public boolean isCard(ItemStack item) {
        return cardBook(item) != null;
    }

    /** Takes every address card back, so the big cards never leave the museum worlds. */
    public void takeCards(Player p) {
        PlayerInventory inv = p.getInventory();
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (cardBook(contents[i]) != null) {
                inv.setItem(i, null);
            }
        }
        if (cardBook(p.getItemOnCursor()) != null) {
            p.setItemOnCursor(null);
        }
    }

    /** The book number on an address card, or null if the item is not one. */
    public BigInteger cardBook(ItemStack item) {
        if (item == null || item.getType() != Material.WRITTEN_BOOK || !item.hasItemMeta()) {
            return null;
        }
        byte[] raw = item.getItemMeta().getPersistentDataContainer().get(cardKey, PersistentDataType.BYTE_ARRAY);
        if (raw == null) {
            return null;
        }
        BigInteger b = new BigInteger(1, raw);
        return Library.space().contains(b) ? b : null;
    }

    /** Pages chunk·41 .. of the address card: the room number written out, 224 letters a page. */
    public void readCard(Player p, BigInteger book, int chunk) {
        Library.Address a = Library.address(book);
        int[] digits = Library.roomDigits(a.room());
        int cardPages = (digits.length + Library.PAGE_LETTERS - 1) / Library.PAGE_LETTERS;
        int first = chunk * CHUNK;
        int last = Math.min(cardPages, first + CHUNK) - 1;
        List<Component> pages = new ArrayList<>();
        TextComponent.Builder head = Component.text();
        head.append(heading("ใบที่อยู่"))
                .append(Component.text("ห้อง " + roomName(a.room()) + "\n" + place(a) + "\n\nเลขห้องเต็มยาว "
                        + Fmt.grouped(digits.length) + " ตัวอักษร (" + cardPages + " หน้า) นี่คือหน้า "
                        + (first + 1) + "–" + (last + 1) + "\n\n", NamedTextColor.BLACK))
                .append(Ui.button("ไปที่ห้องนี้", "ห้องที่คุณยืนอยู่ในห้องสมุดจะกลายเป็นห้องนี้", pl -> goTo(pl, book)))
                .append(Component.newline());
        if (chunk > 0) {
            head.append(Ui.button("◀ ก่อนหน้า", "หน้าก่อนหน้า", pl -> readCard(pl, book, chunk - 1))).append(Component.text(" "));
        }
        if (last + 1 < cardPages) {
            head.append(Ui.button("ถัดไป ▶", "หน้าถัดไป", pl -> readCard(pl, book, chunk + 1)));
        }
        pages.add(head.build());
        for (int page = first; page <= last; page++) {
            StringBuilder s = new StringBuilder();
            int from = page * Library.PAGE_LETTERS;
            for (int i = 0; i < Library.PAGE_LETTERS && from + i < digits.length; i++) {
                if (i > 0 && i % Library.PER_LINE == 0) {
                    s.append('\n');
                }
                s.append(Alphabet.letter(digits[from + i]));
            }
            pages.add(Component.text(s.toString(), NamedTextColor.BLACK));
        }
        p.openBook(Book.book(Component.text("ใบที่อยู่"), Component.text("ห้องสมุดแห่งบาเบล"), pages));
    }

    private void goTo(Player p, BigInteger book) {
        if (!p.getWorld().equals(world) && !p.getWorld().equals(exhibits.world())) {
            p.sendMessage(Ui.say(WHO, "ใบที่อยู่ใช้ได้ในพิพิธภัณฑ์บาเบลเท่านั้น พิมพ์ /museum ก่อน"));
            return;
        }
        Visitor v = visitors.apply(p);
        Library.Address a = Library.address(book);
        v.found = new Library.Found(book, -1, 0);
        v.foundQuery = CARD_QUERY;
        moveTo(p, v, a.room());
        p.sendMessage(Ui.say(WHO, "ตอนนี้คุณอยู่ในห้อง " + roomName(a.room()) + " แล้ว เล่มนั้นอยู่" + place(a)
                + " เปิดชั้นนั้นดู จะเป็นเล่มสีม่วง"));
    }
}
