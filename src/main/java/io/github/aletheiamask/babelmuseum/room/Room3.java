package io.github.aletheiamask.babelmuseum.room;

import static io.github.aletheiamask.babelmuseum.world.Layout.FLOOR;

import io.github.aletheiamask.babelmuseum.core.Fmt;
import io.github.aletheiamask.babelmuseum.core.Picture;
import io.github.aletheiamask.babelmuseum.ui.Notebook;
import io.github.aletheiamask.babelmuseum.ui.Ui;
import io.github.aletheiamask.babelmuseum.world.Layout;
import io.github.aletheiamask.babelmuseum.world.Palette;
import io.papermc.paper.math.Position;
import java.math.BigInteger;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;

/**
 * Room 3, "หอภาพ": every 16x16 picture in the 16 wool colours. One wool block at the door shows that 16 colours on
 * one cell give as many patterns as room 1's whole board. Inside, a machine on the north wall counts through every
 * picture like Every Icon, the player paints on a floor canvas that is copied upright beside it, and the printer
 * hands back an address card exactly as long as the picture, because in counting order the address is the picture.
 */
public final class Room3 {

    static final String GUIDE = "room3_guide";
    static final String PRINTER = "room3_printer";
    private static final String WHO = "บรรณารักษ์";
    private static final String PRINTER_NAME = "ช่างพิมพ์";

    /** The machine was switched on at midnight, 26 Oct 2026, Bangkok time, and counts from there across restarts. */
    static final long EPOCH_MILLIS = Instant.parse("2026-10-25T17:00:00Z").toEpochMilli();
    static final String EPOCH_THAI = "26 ต.ค. 2569";
    static final int STEPS_PER_SECOND = 20;
    /** Cells of the machine that can ever change before the counter (a long) runs out: the rest stay white. */
    private static final int MOVING_CELLS = 16;
    private static final BigInteger UNIVERSE_YEARS = BigInteger.valueOf(13_800_000_000L);

    private final Exhibits exhibits;
    private final Notebook notebook;
    private final Function<Player, Visitor> visitors;
    private TextDisplay meter;

    public Room3(Exhibits exhibits, Notebook notebook, Function<Player, Visitor> visitors) {
        this.exhibits = exhibits;
        this.notebook = notebook;
        this.visitors = visitors;
    }

    public void spawn() {
        int door = (Layout.R3_DOOR_X0 + Layout.R3_DOOR_X1) / 2;
        exhibits.marker(door + 0.5, FLOOR + 2.6, Layout.HALL_WALL_S - 1.2,
                Component.text("ห้อง 3 · หอภาพ ▼", Ui.GOLD));
        exhibits.panel(door + 0.5, FLOOR + 3.2, Layout.R3_MIN_Z + 3.5, Component.text()
                .append(Ui.title("ห้อง 3 · หอภาพ")).append(Component.newline())
                .append(Component.text("ถ้าช่องหนึ่งมีได้ 16 สี ไม่ใช่แค่ขาวกับดำ จะเป็นยังไง?", Ui.INK))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("คลิกขวาขนแกะกลางกรอบดำทางขวาเพื่อเปลี่ยนสี แล้วคุยกับบรรณารักษ์", NamedTextColor.GRAY))
                .build());
        exhibits.guide(Layout.R3_PEDESTAL_X - 2.5, Layout.R3_PEDESTAL_Z + 0.5, -90, "บรรณารักษ์ · ช่องเดียว 16 สี", GUIDE);

        String[] labels = {"เครื่องไล่ทุกแบบ", "ภาพของคุณ (จากพื้น)", "ภาพข้างบ้าน"};
        int[] x0s = {Layout.R3_MACHINE_X0, Layout.R3_MIRROR_X0, Layout.R3_NEIGHBOUR_X0};
        for (int i = 0; i < 3; i++) {
            exhibits.marker(x0s[i] + 8.0, Layout.R3_PIC_TOP_Y + 2.2, Layout.R3_MIN_Z + 1.2,
                    Component.text(labels[i], Ui.GOLD));
        }
        meter = exhibits.panel(Layout.R3_MACHINE_X0 + 8.0, FLOOR + 1.6, Layout.R3_MIN_Z + 1.6, meterText());

        BigInteger all = Picture.count();
        exhibits.panel(Layout.R3_MACHINE_X0 + 8.0, FLOOR + 3.0, Layout.R3_CANVAS_Z0 + 4.5, Component.text()
                .append(Ui.title("เครื่องไล่ทุกแบบ")).append(Component.newline())
                .append(Component.text("ไล่แสดงภาพ 16×16 ทีละภาพ วินาทีละ " + STEPS_PER_SECOND
                        + " ภาพ เหมือนงานศิลปะ Every Icon (1997)", Ui.INK)).append(Component.newline())
                .append(Component.text("ช่องซ้ายบนเปลี่ยนทุกภาพ ช่องถัดไปเปลี่ยนเมื่อช่องก่อนหน้าวนครบ 16 สี "
                        + "ช่องที่ 6 จึงเปลี่ยนทุก " + Fmt.duration(Math.pow(16, 5) / STEPS_PER_SECOND), Ui.INK))
                .append(Component.newline())
                .append(Component.text("ช่องมุมขวาล่างจะเปลี่ยนครั้งแรกในอีก ≈ "
                        + Fmt.years(BigInteger.valueOf(16).pow(Picture.CELLS - 1)
                        .divide(BigInteger.valueOf(STEPS_PER_SECOND))), Ui.GOLD))
                .build());
        exhibits.panel(Layout.R3_CANVAS_X0 - 4.5, FLOOR + 3.0, Layout.R3_CANVAS_Z0 + 12.5, Component.text()
                .append(Ui.title("ผนังวาดภาพ 16×16")).append(Component.newline())
                .append(Component.text(Picture.CELLS + " ช่อง ช่องละ 16 สี = 16^" + Picture.CELLS + " ≈ "
                        + Fmt.approx(all) + " ภาพ", Ui.GOLD)).append(Component.newline())
                .append(Component.text("คลิกขวาจานสีด้านใต้เพื่อเลือกสีแปรง แล้วคลิกขวาช่องบนพื้นเพื่อระบาย "
                        + "(กดค้างแล้วลากได้) ภาพจะขึ้นบนผนังด้วย", NamedTextColor.GRAY))
                .append(Component.newline())
                .append(Component.text("วาดเสร็จแล้วคุยกับช่างพิมพ์", NamedTextColor.GRAY))
                .build());
        exhibits.guide(Layout.R3_CANVAS_X0 + 19.5, Layout.R3_CANVAS_Z0 + 8.5, 90, PRINTER_NAME + " · ใบที่อยู่", PRINTER);
        exhibits.panel(Layout.R3_CANVAS_X0 + 20.5, FLOOR + 3.0, Layout.R3_CANVAS_Z0 + 13.5, Component.text()
                .append(Ui.title("เปรียบเทียบ")).append(Component.newline())
                .append(Component.text("ถ้ามีเครื่องพิมพ์ที่ไล่พิมพ์ทุกภาพ ในกองกระดาษจะมีรูปหน้าคุณ "
                        + "รูปหน้าคุณมีหนวด และรูปที่จมูกเบี้ยวไปจุดเดียว", Ui.INK))
                .append(Component.newline())
                .append(Component.text("ทุกรูปอยู่ในกองนั้น แต่จะชี้ไปที่รูปไหน ต้องบอกสีให้ครบทุกจุด",
                        NamedTextColor.GRAY))
                .build());
    }

    // The every-picture machine

    /** How many pictures the machine has shown since it was switched on. */
    static long steps() {
        return Math.max(0, (System.currentTimeMillis() - EPOCH_MILLIS) / (1000 / STEPS_PER_SECOND));
    }

    /** Called every tick: sets the machine's real wool to the current picture, only where it changed. */
    public void tickMachine() {
        World w = exhibits.world();
        if (w.getPlayers().isEmpty() || !w.isChunkLoaded(Layout.R3_MACHINE_X0 >> 4, Layout.R3_MIN_Z >> 4)
                || !w.isChunkLoaded((Layout.R3_MACHINE_X0 + 15) >> 4, Layout.R3_MIN_Z >> 4)) {
            return;
        }
        long now = steps();
        for (int cell = 0; cell < MOVING_CELLS; cell++) {
            int[] at = Layout.room3WallCell(Layout.R3_MACHINE_X0, cell);
            Material want = Palette.wool((int) (now >>> 4 * cell & 15));
            Block b = w.getBlockAt(at[0], at[1], at[2]);
            if (b.getType() != want) {
                b.setType(want, false);
            }
        }
    }

    /** Called about once a second. */
    public void tickMeter() {
        if (meter != null && meter.isValid()) {
            meter.text(meterText());
        }
    }

    private static Component meterText() {
        BigInteger shown = BigInteger.valueOf(steps());
        BigInteger left = Picture.count().subtract(shown).divide(BigInteger.valueOf(STEPS_PER_SECOND));
        return Component.text()
                .append(Component.text("เปิดเครื่อง " + EPOCH_THAI + " · ถึงภาพที่ " + Fmt.grouped(shown) + " แล้ว", Ui.INK))
                .append(Component.newline())
                .append(Component.text("ครบทุกภาพในอีก ≈ " + Fmt.years(left)
                        + " (จักรวาลมีอายุ ≈ " + Fmt.approx(UNIVERSE_YEARS) + " ปี)", Ui.GOLD))
                .build();
    }

    // Fake blocks: each player's canvas, its copy on the wall, the neighbour picture, the door block and brush mark

    /** Coalesces the many redraw requests a room full of chunk loads makes into one, on the next tick. */
    public void requestRedraw(Player p) {
        Visitor v = visitors.apply(p);
        if (v.room3RedrawPending) {
            return;
        }
        v.room3RedrawPending = true;
        exhibits.later(() -> {
            v.room3RedrawPending = false;
            if (p.isOnline() && p.getWorld().equals(exhibits.world())) {
                redraw(p, v);
            }
        });
    }

    private void redraw(Player p, Visitor v) {
        Map<Position, BlockData> out = new HashMap<>();
        for (int cell = 0; cell < Picture.CELLS; cell++) {
            int colour = v.room3Canvas[cell];
            out.put(Position.block(Layout.R3_CANVAS_X0 + cell % 16, FLOOR, Layout.R3_CANVAS_Z0 + cell / 16),
                    Palette.data(colour));
            int[] m = Layout.room3WallCell(Layout.R3_MIRROR_X0, cell);
            out.put(Position.block(m[0], m[1], m[2]), Palette.data(colour));
            int[] n = Layout.room3WallCell(Layout.R3_NEIGHBOUR_X0, cell);
            if (v.room3NeighbourCell < 0) {
                out.put(Position.block(n[0], n[1], n[2]), exhibits.realData(n[0], n[1], n[2]));
            } else {
                int shift = cell == v.room3NeighbourCell ? v.room3NeighbourShift : 0;
                out.put(Position.block(n[0], n[1], n[2]), Palette.data((colour + shift) % 16));
            }
        }
        out.put(Position.block(Layout.R3_PEDESTAL_X, FLOOR, Layout.R3_PEDESTAL_Z), Palette.data(v.room3Pedestal));
        for (int k = 0; k < 16; k++) {
            int x = Layout.R3_CANVAS_X0 + k;
            int z = Layout.R3_PALETTE_Z + 1;
            out.put(Position.block(x, FLOOR, z),
                    k == v.room3Brush ? Material.GOLD_BLOCK.createBlockData() : exhibits.realData(x, FLOOR, z));
        }
        exhibits.fake(p, out);
    }

    /** Called a few times a second for players in room 3. */
    public void tick(Player p, Visitor v, int now) {
        int x = p.getLocation().getBlockX();
        int z = p.getLocation().getBlockZ();
        boolean atCanvas = x >= Layout.R3_CANVAS_X0 - 2 && x <= Layout.R3_CANVAS_X0 + 17
                && z >= Layout.R3_CANVAS_Z0 - 2 && z <= Layout.R3_PALETTE_Z + 2;
        if (atCanvas && now - v.lastClickTick > 40) {
            p.sendActionBar(Component.text("แปรง: ", Ui.GOLD).append(Component.text("■ ", Palette.ink(v.room3Brush)))
                    .append(Component.text(Palette.name(v.room3Brush) + " · คลิกขวาช่องบนพื้นเพื่อระบาย", Ui.GOLD)));
        }
    }

    public static boolean onCanvas(Block b) {
        return b.getY() == FLOOR && Layout.room3CanvasCell(b.getX(), b.getZ()) >= 0;
    }

    public static boolean onPalette(Block b) {
        return b.getY() == FLOOR && Layout.room3PaletteColour(b.getX(), b.getZ()) >= 0;
    }

    public static boolean onPedestal(Block b) {
        return b.getY() == FLOOR && b.getX() == Layout.R3_PEDESTAL_X && b.getZ() == Layout.R3_PEDESTAL_Z;
    }

    /** Paints one cell. Painting is idempotent, so a held mouse button may sweep across the canvas. */
    public void paint(Player p, Visitor v, Block b) {
        int cell = Layout.room3CanvasCell(b.getX(), b.getZ());
        if (v.room3Canvas[cell] == v.room3Brush) {
            return;
        }
        v.room3Canvas[cell] = (byte) v.room3Brush;
        p.playSound(p.getLocation(), Sound.BLOCK_WOOL_PLACE, 0.6f, 1f);
        p.sendActionBar(Component.text("ภาพของคุณ = ภาพที่ ≈ " + Fmt.approx(Picture.number(v.room3Canvas))
                + " ในหอนี้", Ui.GOLD));
    }

    public void pickBrush(Player p, Visitor v, Block b) {
        v.room3Brush = Layout.room3PaletteColour(b.getX(), b.getZ());
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.4f);
        p.sendActionBar(Component.text("แปรง: ", Ui.GOLD).append(Component.text("■ ", Palette.ink(v.room3Brush)))
                .append(Component.text(Palette.name(v.room3Brush) + " (ตัวอักษร " + Picture.digit(v.room3Brush) + ")",
                        Ui.GOLD)));
    }

    public void turnPedestal(Player p, Visitor v) {
        v.room3Pedestal = (v.room3Pedestal + 1) % 16;
        p.playSound(p.getLocation(), Sound.BLOCK_WOOL_PLACE, 1f, 1f);
        p.sendActionBar(Component.text("สีที่ " + (v.room3Pedestal + 1) + " จาก 16: " + Palette.name(v.room3Pedestal)
                + " · ช่องเดียว 16 สี = 16 แบบ เท่ากับทั้งกระดาน 2×2 ขาวดำในห้อง 1", Ui.GOLD));
    }

    // Talking

    public boolean talk(Player p, String id) {
        if (GUIDE.equals(id)) {
            ColourQuiz quiz = new ColourQuiz();
            visitors.apply(p).colourQuiz = quiz;
            quiz.begin(p);
            return true;
        }
        if (!PRINTER.equals(id)) {
            return false;
        }
        p.sendMessage(Component.empty());
        p.sendMessage(Ui.say(PRINTER_NAME, "ภาพที่คุณวาดบนพื้น มีอยู่ในหอนี้ตั้งแต่ก่อนคุณวาดแล้ว จะให้ฉันช่วยอะไรดี"));
        p.sendMessage(Component.text("  ")
                .append(Ui.button("พิมพ์ใบที่อยู่", "ค้นหาภาพบนพื้น แล้วพิมพ์ใบที่อยู่ให้", this::print))
                .append(Component.text(" "))
                .append(Ui.button("ภาพข้างบ้าน", "แสดงภาพที่ต่างจากของคุณแค่ช่องเดียว", this::neighbour)));
        p.sendMessage(Component.text("  ")
                .append(Ui.button("เทสีแปรงทั้งภาพ", "ทาทุกช่องด้วยสีแปรงที่เลือกอยู่", this::fill))
                .append(Component.text(" "))
                .append(Ui.button("ล้างเป็นสีขาว", "กลับไปที่ภาพที่ 0", pl -> {
                    Visitor v = visitors.apply(pl);
                    Arrays.fill(v.room3Canvas, (byte) 0);
                    requestRedraw(pl);
                })));
        return true;
    }

    private void fill(Player p) {
        Visitor v = visitors.apply(p);
        Arrays.fill(v.room3Canvas, (byte) v.room3Brush);
        requestRedraw(p);
    }

    private void neighbour(Player p) {
        Visitor v = visitors.apply(p);
        ThreadLocalRandom r = ThreadLocalRandom.current();
        v.room3NeighbourCell = r.nextInt(Picture.CELLS);
        v.room3NeighbourShift = 1 + r.nextInt(15);
        requestRedraw(p);
        int cell = v.room3NeighbourCell;
        int mine = v.room3Canvas[cell];
        int theirs = (mine + v.room3NeighbourShift) % 16;
        p.sendMessage(Ui.say(PRINTER_NAME, "ภาพข้างบ้านบนผนังขวาสุด ต่างจากภาพของคุณแค่แถว " + (cell / 16 + 1)
                + " ช่อง " + (cell % 16 + 1) + " (สี" + Palette.name(theirs) + "แทนสี" + Palette.name(mine)
                + ") ภาพที่ต่างจากของคุณแค่ช่องเดียวมีทั้งหมด " + Picture.CELLS + " × 15 = "
                + Fmt.grouped(Picture.CELLS * 15L) + " ภาพ และอยู่ในหอนี้ครบทุกภาพ"));
        p.sendMessage(Component.text("  ").append(Ui.button("ภาพข้างบ้านอีกภาพ", "สุ่มช่องใหม่", this::neighbour)));
    }

    private void print(Player p) {
        Visitor v = visitors.apply(p);
        byte[] cells = v.room3Canvas.clone();
        BigInteger number = Picture.number(cells);
        BigInteger shown = BigInteger.valueOf(steps());
        String machine;
        if (number.compareTo(shown) <= 0) {
            machine = "เครื่องไล่ทุกแบบผ่านภาพนี้ไปแล้ว เพราะภาพนี้อยู่ต้น ๆ ของหอ";
        } else {
            machine = "เครื่องไล่ทุกแบบจะไล่มาถึงภาพนี้ในอีก ≈ "
                    + Fmt.years(number.subtract(shown).divide(BigInteger.valueOf(STEPS_PER_SECOND)));
        }
        p.openBook(card(cells, number, machine));
        p.sendMessage(Ui.say(PRINTER_NAME, "เจอแล้ว ภาพของคุณคือภาพที่ ≈ " + Fmt.approx(number) + " " + machine
                + " ใบที่อยู่ยาว " + Picture.CELLS + " ตัวอักษร เท่ากับจำนวนช่องพอดี ลองเทียบใบที่อยู่กับภาพบนพื้นดู"));
        notebook.unlock(p, Notebook.Entry.ROOM3);
    }

    /** The address card: what each letter means, the address in 16 rows like the picture, and its number in full. */
    private static Book card(byte[] cells, BigInteger number, String machine) {
        List<Component> pages = new ArrayList<>();
        pages.add(heading("ใบที่อยู่\nหอภาพ")
                .append(Component.text("ภาพของคุณอยู่ในหอนี้แล้ว\nที่ภาพเลขที่ ≈ " + Fmt.approx(number)
                        + "\n\nใบที่อยู่เต็มยาว " + Picture.CELLS + " ตัวอักษร ช่องละ 1 ตัว "
                        + "เท่ากับจำนวนช่องบนผนังพอดี", NamedTextColor.BLACK)));

        TextComponent.Builder legend = Component.text();
        legend.append(heading("ตัวอักษรแทนสี"));
        for (int c = 0; c < 16; c += 2) {
            legend.append(swatch(c)).append(Component.text("   ")).append(swatch(c + 1))
                    .append(Component.newline());
        }
        pages.add(legend.build());

        for (int half = 0; half < 2; half++) {
            TextComponent.Builder page = Component.text();
            page.append(heading("ใบที่อยู่ แถว " + (half * 8 + 1) + "–" + (half * 8 + 8)));
            for (int row = half * 8; row < half * 8 + 8; row++) {
                for (int col = 0; col < 16; col++) {
                    int c = cells[row * 16 + col];
                    page.append(Component.text(Picture.digit(c), Palette.ink(c), TextDecoration.BOLD));
                }
                page.append(Component.newline());
            }
            pages.add(page.build());
        }

        String digits = number.toString();
        int perPage = 200;
        for (int from = 0; from < digits.length(); from += perPage) {
            String head = from == 0 ? "เลขที่เต็ม (" + Fmt.grouped(digits.length()) + " หลัก)" : "เลขที่ (ต่อ)";
            pages.add(heading(head).append(Component.text(
                    digits.substring(from, Math.min(digits.length(), from + perPage)), NamedTextColor.BLACK)));
        }

        pages.add(heading("สังเกตไหม")
                .append(Component.text("ใบที่อยู่ก็คือภาพของคุณ เขียนเป็นตัวอักษรทีละช่อง ถ้าไม่วาดภาพขึ้นมาก่อน "
                        + "ก็เขียนใบที่อยู่ไม่ได้\n\n" + machine, NamedTextColor.BLACK)));
        return Book.book(Component.text("ใบที่อยู่"), Component.text("หอภาพ"), pages);
    }

    private static Component heading(String text) {
        return Component.text(text + "\n\n", NamedTextColor.DARK_RED, TextDecoration.BOLD);
    }

    private static Component swatch(int c) {
        return Component.textOfChildren(Component.text(Picture.digit(c) + " ", Palette.ink(c), TextDecoration.BOLD),
                Component.text(Palette.name(c), NamedTextColor.BLACK));
    }

    /**
     * The door's guessing game: one hidden colour out of 16, yes/no questions only. Halving the colours left always
     * takes 4 questions, like room 1's four cells; naming colours one by one can take 15.
     */
    public final class ColourQuiz {

        private final int secret = ThreadLocalRandom.current().nextInt(16);
        private int lo;
        private int hi = 16;
        private int questions;
        private boolean halvedOnly = true;

        void begin(Player p) {
            p.sendMessage(Component.empty());
            p.sendMessage(Ui.title("เกมทายใจ · ช่องเดียว 16 สี"));
            p.sendMessage(Ui.say(WHO, "ฉันแอบเลือกสีไว้หนึ่งสีจาก 16 สี คุณถามได้แค่คำถามที่ตอบ 'ใช่' หรือ 'ไม่ใช่' "
                    + "จะถามทีละสี หรือถามทีละครึ่งก็ได้"));
            show(p);
        }

        private boolean live(Player p) {
            return visitors.apply(p).colourQuiz == this && hi - lo > 1;
        }

        private void show(Player p) {
            TextComponent.Builder row = Component.text().append(Component.text("  ยังเป็นไปได้: ", NamedTextColor.GRAY));
            for (int c = lo; c < hi; c++) {
                row.append(Component.text("■", Palette.ink(c)));
            }
            p.sendMessage(row.build());
            int mid = (lo + hi) / 2;
            p.sendMessage(Component.text("  ")
                    .append(Ui.button("ถามครึ่งหนึ่ง", "เป็นหนึ่งในสีเหล่านี้ใช่ไหม: " + names(lo, mid),
                            pl -> ask(pl, mid, true)))
                    .append(Component.text(" "))
                    .append(Ui.button("ถามทีละสี", "เป็นสี" + Palette.name(lo) + " ใช่ไหม", pl -> ask(pl, lo + 1, false)))
                    .append(Component.text("  ถามไปแล้ว " + questions + " ข้อ", NamedTextColor.GRAY)));
        }

        private static String names(int from, int to) {
            List<String> out = new ArrayList<>();
            for (int c = from; c < to; c++) {
                out.add(Palette.name(c));
            }
            return String.join(" ", out);
        }

        /** Asks "is it below {@code cut}?" over the colours still possible. */
        private void ask(Player p, int cut, boolean halving) {
            // Old chat buttons stay clickable; only a question that splits what is still possible counts.
            if (!live(p) || cut <= lo || cut >= hi || !halving && cut != lo + 1) {
                return;
            }
            questions++;
            halvedOnly &= halving;
            boolean yes = secret < cut;
            String asked = halving ? "เป็นหนึ่งในสี " + names(lo, cut) : "เป็นสี" + Palette.name(lo);
            p.sendMessage(Ui.say(WHO, (yes ? "ใช่ " : "ไม่ใช่ ไม่ได้") + asked));
            if (yes) {
                hi = cut;
            } else {
                lo = cut;
            }
            if (hi - lo > 1) {
                show(p);
                return;
            }
            String how = halvedOnly && questions == 4
                    ? "ถามทีละครึ่งใช้ 4 ข้อพอดี เท่ากับห้อง 1 เพราะมี 16 แบบเท่ากัน"
                    : "ถามทีละสีอาจโชคดีได้ แต่ถ้าโชคร้ายต้องถามถึง 15 ข้อ ส่วนถามทีละครึ่งใช้ 4 ข้อเสมอ";
            p.sendMessage(Ui.say(WHO, "ได้แล้ว! สีที่ฉันเลือกคือสี" + Palette.name(lo) + " คุณถาม " + questions + " ข้อ "
                    + how + " ทีนี้ผนังวาดภาพข้างในมี " + Picture.CELLS + " ช่อง ช่องละ 4 ข้อ ภาพหนึ่งจึงต้องถาม "
                    + Picture.CELLS + " × 4 = " + Fmt.grouped(Picture.CELLS * 4L) + " ข้อ"));
        }
    }
}
