package io.github.aletheiamask.babelmuseum.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * The pocket notebook: a how-to, a map of the rooms, then one "อ๋อ!" sentence per room, written in as the player
 * earns it. Every visitor carries it as an item in the last hotbar slot; it cannot be dropped, stored or lost.
 */
public final class Notebook {

    public enum Entry {
        ROOM1("ห้อง 1 · ครบทุกแบบ",
                "ทุกแบบมีอยู่ก่อนแล้ว แต่จะชี้ไปที่แบบไหนได้ ต้องถามให้ครบเท่าจำนวนช่อง"),
        ROOM2("ห้อง 2 · เริ่มเกินมือ",
                "เพิ่มช่องนิดเดียว จำนวนแบบก็พุ่งขึ้นมาก และจะไปถึงแบบที่ต้องการได้ทันที ต้องรู้คำตอบครบทุกช่องก่อน"),
        ROOM3("ห้อง 3 · หอภาพ",
                "ทุกภาพมีอยู่ในหอแล้ว แต่ที่อยู่ของภาพยาวเท่าตัวภาพ จะหาภาพไหนเจอ ต้องวาดภาพนั้นขึ้นมาเองก่อน"),
        ROOM4("ห้อง 4 · ห้องสมุดแห่งบาเบล",
                "ลำดับเป็นแค่สิ่งที่เราตั้งขึ้น แต่จะเรียงแบบไหนก็ตาม การค้นหาในบาเบลก็คือการเขียนหนังสือเล่มนั้นขึ้นมาเองทั้งเล่ม"),
        ROOM5("ห้อง 5 · บทส่งท้าย",
                "ในห้องสมุดที่มีทุกอย่าง จะหาสิ่งที่มีความหมายให้เจอ ก็ยากพอ ๆ กับเขียนมันขึ้นมาเอง");

        final String heading;
        final String aha;

        Entry(String heading, String aha) {
            this.heading = heading;
            this.aha = aha;
        }
    }

    public static final String REPO = "https://github.com/aletheiamask/babel-museum";

    /** Hotbar slot the notebook goes back to when it is handed out. */
    public static final int SLOT = 8;

    private final NamespacedKey key;
    private final NamespacedKey itemKey;

    public Notebook(Plugin plugin) {
        this.key = new NamespacedKey(plugin, "notebook");
        this.itemKey = new NamespacedKey(plugin, "notebook_item");
    }

    public boolean isItem(ItemStack item) {
        return item != null && item.getType() == Material.WRITTEN_BOOK && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(itemKey, PersistentDataType.BYTE);
    }

    private ItemStack newItem() {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        book.editMeta(BookMeta.class, meta -> {
            meta.title(Component.text("สมุดพก"));
            meta.author(Component.text("พิพิธภัณฑ์บาเบล"));
            meta.addPages(Component.text("คลิกขวาเพื่อเปิดสมุดพก"));
            meta.lore(List.of(Component.text("คลิกขวาเพื่อเปิด", NamedTextColor.GRAY),
                    Component.text("วิธีเล่น คำสั่ง และสิ่งที่ได้จากแต่ละห้อง", NamedTextColor.GRAY)));
            meta.getPersistentDataContainer().set(itemKey, PersistentDataType.BYTE, (byte) 1);
        });
        return book;
    }

    /** Makes sure the player carries exactly one notebook, putting it in {@link #SLOT} when it has to be added. */
    public void give(Player p) {
        PlayerInventory inv = p.getInventory();
        boolean have = false;
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (isItem(contents[i])) {
                if (have) {
                    inv.setItem(i, null);
                }
                have = true;
            }
        }
        if (isItem(p.getItemOnCursor())) {
            if (have) {
                p.setItemOnCursor(null);
            }
            have = true;
        }
        if (have) {
            return;
        }
        ItemStack old = inv.getItem(SLOT);
        inv.setItem(SLOT, newItem());
        if (old != null && !old.getType().isAir()) {
            // Keep whatever was there; if the bag is full it waits in the player's spot rather than vanishing.
            inv.addItem(old).values().forEach(left -> p.getWorld().dropItem(p.getLocation(), left));
        }
    }

    /** Takes every notebook away, for players leaving the museum for another world. */
    public void take(Player p) {
        PlayerInventory inv = p.getInventory();
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (isItem(contents[i])) {
                inv.setItem(i, null);
            }
        }
        if (isItem(p.getItemOnCursor())) {
            p.setItemOnCursor(null);
        }
    }

    public boolean has(Player p, Entry entry) {
        return read(p).contains(entry.name());
    }

    public void unlock(Player p, Entry entry) {
        Set<String> have = read(p);
        if (!have.add(entry.name())) {
            return;
        }
        p.getPersistentDataContainer().set(key, PersistentDataType.STRING, String.join(",", have));
        p.playSound(p.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1f, 1f);
        p.sendMessage(Component.text("จดลงสมุดพกแล้ว: ", Ui.GOLD)
                .append(Component.text("\"" + entry.aha + "\"", Ui.INK))
                .append(Component.text("  "))
                .append(Ui.button("เปิดสมุดพก", "อ่านทุกหน้าที่บันทึกไว้", this::open)));
    }

    public void open(Player p) {
        Set<String> have = read(p);
        List<Component> pages = new ArrayList<>();
        pages.add(Component.text("สมุดพก\nพิพิธภัณฑ์บาเบล", NamedTextColor.DARK_RED, TextDecoration.BOLD)
                .append(Component.text("\n\nทุกห้องมีประโยค \"อ๋อ!\" หนึ่งประโยค เดินครบแล้วสมุดเล่มนี้จะเต็ม\n\n"
                        + "บันทึกแล้ว " + have.size() + " จาก " + Entry.values().length + " ห้อง",
                        NamedTextColor.BLACK)));
        pages.add(Component.text("วิธีใช้\n\n", NamedTextColor.DARK_RED, TextDecoration.BOLD)
                .append(Component.text("เดินเข้าห้องตามเลข 1 ถึง 5\n\n"
                        + "คลิกขวาที่คนในห้องเพื่อคุย\n\n"
                        + "ข้อความสีฟ้าในแชตคือปุ่ม กด T เปิดแชตแล้วคลิกได้\n\n"
                        + "สมุดเล่มนี้อยู่ช่องขวาสุดของแถบล่าง ทิ้งไม่ได้ ตายก็ไม่หาย", NamedTextColor.BLACK)));
        pages.add(Component.text("คำสั่ง\n\n", NamedTextColor.DARK_RED, TextDecoration.BOLD)
                .append(Component.text("/museum\n", NamedTextColor.DARK_BLUE))
                .append(Component.text("กลับห้องโถง\n\n", NamedTextColor.BLACK))
                .append(Component.text("/notebook\n", NamedTextColor.DARK_BLUE))
                .append(Component.text("เปิดสมุดพก\n\n", NamedTextColor.BLACK))
                .append(Component.text("/ค้นหา ข้อความ\n", NamedTextColor.DARK_BLUE))
                .append(Component.text("หาข้อความในห้องสมุด (ห้อง 4)\n\n", NamedTextColor.BLACK))
                .append(Component.text("ค้นได้แค่อักษร 32 ตัว ดูว่ามีตัวไหนบ้างที่ป้ายในห้อง 4", NamedTextColor.GRAY)));
        pages.add(Component.text("แผนผัง\n\n", NamedTextColor.DARK_RED, TextDecoration.BOLD)
                .append(Component.text("โถง → ห้อง 1 กระดาน 2×2\n"
                        + "→ ห้อง 2 พื้น 3×3 และรถราง\n"
                        + "→ ห้อง 3 หอภาพ (ประตูทิศใต้)\n"
                        + "→ ห้อง 4 ห้องสมุด (ทิศใต้ของหอภาพ)\n"
                        + "→ ห้อง 5 บทส่งท้าย (ประตูทิศใต้ของห้อง 4)\n\n"
                        + "หลงทางเมื่อไรก็พิมพ์ /museum", NamedTextColor.BLACK)));
        for (Entry e : Entry.values()) {
            boolean got = have.contains(e.name());
            pages.add(Component.text(e.heading + "\n\n", NamedTextColor.DARK_RED, TextDecoration.BOLD)
                    .append(Component.text(got ? "อ๋อ!\n" + e.aha : "ยังไม่ได้บันทึก\nเล่นกิจกรรมในห้องนี้ให้ครบก่อน",
                            got ? NamedTextColor.BLACK : NamedTextColor.GRAY)));
        }
        if (have.size() == Entry.values().length) {
            pages.add(Component.text("ครบเล่มแล้ว\n\n", NamedTextColor.DARK_RED, TextDecoration.BOLD)
                    .append(Component.text("ขอบคุณที่เดินชมจนจบ\n\nโค้ดและเอกสารของพิพิธภัณฑ์นี้เปิดให้ทุกคนอ่าน "
                            + "รวมถึงวิธีที่ห้องสมุดมีหนังสือทุกเล่มโดยไม่ต้องเก็บไว้สักเล่ม\n\n", NamedTextColor.BLACK))
                    .append(Component.text("[เปิด repo บน GitHub]", NamedTextColor.DARK_BLUE, TextDecoration.UNDERLINED)
                            .clickEvent(ClickEvent.openUrl(REPO))
                            .hoverEvent(HoverEvent.showText(Component.text(REPO)))));
        }
        p.openBook(Book.book(Component.text("สมุดพก"), Component.text("พิพิธภัณฑ์บาเบล"), pages));
    }

    private Set<String> read(Player p) {
        String raw = p.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        Set<String> out = new LinkedHashSet<>();
        if (raw != null && !raw.isEmpty()) {
            out.addAll(Arrays.asList(raw.split(",")));
        }
        return out;
    }
}
