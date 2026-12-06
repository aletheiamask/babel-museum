package io.github.aletheiamask.babelmuseum.room;

import static io.github.aletheiamask.babelmuseum.world.Layout.FLOOR;

import io.github.aletheiamask.babelmuseum.core.Alphabet;
import io.github.aletheiamask.babelmuseum.core.BabelSpace;
import io.github.aletheiamask.babelmuseum.core.Fmt;
import io.github.aletheiamask.babelmuseum.core.Library;
import io.github.aletheiamask.babelmuseum.core.Shuffle;
import io.github.aletheiamask.babelmuseum.ui.Ui;
import io.github.aletheiamask.babelmuseum.world.Layout;
import io.github.aletheiamask.babelmuseum.world.MuseumGenerator;
import io.papermc.paper.math.Position;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

/**
 * Room 4's foyer in the museum world: the librarian's question, a lever that shuffles room 1's 16 patterns without
 * losing any, the odds of meeting words by chance, and the gate into the library world ({@link LibraryHall}).
 */
public final class Room4 {

    static final String GUIDE = "room4_guide";
    private static final String WHO = "บรรณารักษ์";
    private static final int DEMO = 16;
    /** The demo's own shuffle: the same P as the library, on room 1's tiny space of 2 colours × 4 cells. */
    private static final Shuffle DEMO_P = new Shuffle(new BabelSpace(2, 4), "room4-demo");

    private final Exhibits exhibits;
    private final LibraryHall library;
    private final Function<Player, Visitor> visitors;
    private final BlockData leverOn = Bukkit.createBlockData("minecraft:lever[face=floor,facing=north,powered=true]");
    private final BlockData leverOff = Bukkit.createBlockData("minecraft:lever[face=floor,facing=north,powered=false]");

    public Room4(Exhibits exhibits, LibraryHall library, Function<Player, Visitor> visitors) {
        this.exhibits = exhibits;
        this.library = library;
        this.visitors = visitors;
    }

    /** Pattern on demo slot {@code slot}: the slot itself in counting order, P(slot) when shuffled. */
    static int demoPattern(int slot, boolean shuffled) {
        return shuffled ? DEMO_P.forward(BigInteger.valueOf(slot)).intValue() : slot;
    }

    public void spawn() {
        int door = (Layout.R4_DOOR_X0 + Layout.R4_DOOR_X1) / 2;
        exhibits.marker(door + 0.5, FLOOR + 2.6, Layout.R3_MAX_Z - 1.2,
                Component.text("ห้อง 4 · ห้องสมุดแห่งบาเบล ▼", Ui.GOLD));
        exhibits.panel(door + 0.5, FLOOR + 3.4, Layout.R4_MIN_Z + 2.5, Component.text()
                .append(Ui.title("ห้อง 4 · ห้องสมุดแห่งบาเบล")).append(Component.newline())
                .append(Component.text("ถ้าทำแบบเดียวกับหอภาพ แต่ใช้ตัวอักษรแทนสี จะได้หนังสือทุกเล่มที่ยาวเท่านี้ครบไหม?",
                        Ui.INK)).append(Component.newline()).append(Component.newline())
                .append(Component.text("อักษรไทย " + Alphabet.SIZE + " ตัว · หนังสือเล่มละ " + Library.PAGES + " หน้า × "
                        + Library.LINES + " บรรทัด × " + Library.PER_LINE + " ตัว = " + Fmt.grouped(Library.LETTERS)
                        + " ตัวอักษร", Ui.GOLD)).append(Component.newline())
                .append(Component.text("ทั้งหมด 32^" + Fmt.grouped(Library.LETTERS) + " ≈ " + Fmt.approx(Library.books())
                        + " เล่ม ในห้องหกเหลี่ยม ≈ " + Fmt.approx(Library.rooms()) + " ห้อง", Ui.GOLD))
                .append(Component.newline())
                .append(Component.text("คุยกับบรรณารักษ์ ลองโยกคันโยก แล้วคลิกขวาหินนำทางเพื่อเข้าห้องสมุด", NamedTextColor.GRAY))
                .build());
        exhibits.guide(door + 4.5, Layout.R4_MIN_Z + 3.5, 180, "บรรณารักษ์ · ห้องสมุด", GUIDE);

        exhibits.panel(Layout.R4_LEVER_X + 0.5, FLOOR + 3.0, Layout.R4_LEVER_Z + 1.5, Component.text()
                .append(Ui.title("คันโยก \"เรียงตามเลข / สับ\"")).append(Component.newline())
                .append(Component.text("ชั้นจำลองนี้มีลวดลาย 2×2 ครบ 16 แบบเหมือนห้อง 1 โยกคันโยกดู ลวดลายจะย้ายที่ "
                        + "แต่ยังครบ 16 แบบ และที่อยู่ยังยาว 4 ช่องเท่าเดิม", Ui.INK)).append(Component.newline())
                .append(Component.text("ห้องสมุดจริงก็สับแบบนี้ เล่มที่วางติดกันจึงดูไม่เกี่ยวกันเลย", NamedTextColor.GRAY))
                .build());
        for (int slot = 0; slot < DEMO; slot++) {
            int[] c = Layout.room4DemoCell(slot, 0);
            exhibits.marker(c[0] + 1.0, FLOOR + 1.15, c[1] - 0.45, Component.text("ช่องที่ " + slot, Ui.INK));
        }

        exhibits.panel(Layout.R4_MIN_X + 3.5, FLOOR + 3.2, Layout.R4_MIN_Z + 14.5, Component.text()
                .append(Ui.title("สุ่มหยิบมาอ่าน จะเจออะไร")).append(Component.newline())
                .append(Component.text("คำ 2 ตัวอย่าง \"มา\" มีในทุกเล่ม เล่มละราว "
                        + Math.round((Library.LETTERS - 1) / Math.pow(Alphabet.SIZE, 2)) + " ที่", Ui.INK))
                .append(Component.newline())
                .append(Component.text("ชื่อเล่น 4 ตัว: 1 ใน " + Fmt.approx(Library.oneBookIn(4)) + " เล่ม", Ui.INK))
                .append(Component.newline())
                .append(Component.text("ข้อความ 10 ตัว: 1 ใน " + Fmt.approx(Library.oneBookIn(10)) + " เล่ม", Ui.INK))
                .append(Component.newline())
                .append(Component.text("ประโยค 40 ตัว: 1 ใน " + Fmt.approx(Library.oneBookIn(40)) + " เล่ม", Ui.GOLD))
                .append(Component.newline())
                .append(Component.text("คิดจาก 32^(ความยาว) หารด้วยจำนวนตำแหน่งที่ข้อความวางได้ในเล่ม", NamedTextColor.GRAY))
                .build());
        exhibits.panel(Layout.R4_MAX_X - 2.5, FLOOR + 3.2, Layout.R4_MIN_Z + 14.5, Component.text()
                .append(Ui.title("เปรียบเทียบ")).append(Component.newline())
                .append(Component.text("ร้านหนังสือที่มีทุกเล่ม: ต่อให้มีสารบัญ สารบัญก็หนาเท่าทั้งร้าน", Ui.INK))
                .append(Component.newline())
                .append(Component.text("บ้านเลขที่สั้นได้เพราะหมู่บ้านมีบ้านไม่กี่ร้อยหลัง ถ้ามีบ้านครบทุกแบบที่เป็นไปได้ "
                        + "บ้านเลขที่จะยาวเท่าแบบแปลนบ้าน", Ui.INK)).append(Component.newline())
                .append(Component.text("seed ของโลก Minecraft สั้นได้เพราะมีให้เลือกแค่ 2^64 ≈ "
                        + Fmt.approx(BigInteger.ONE.shiftLeft(64)) + " โลก ไม่ใช่ทุกโลกที่เป็นไปได้ "
                        + "แค่นี้ทีม Minecraft@Home ก็ยังต้องใช้คอมพิวเตอร์อาสาสมัครมากมายกว่าจะหา seed "
                        + "ของภาพหน้าเมนูเจอ", Ui.INK))
                .build());
        exhibits.marker(Layout.R4_GATE_X + 0.5, FLOOR + 2.6, Layout.R4_GATE_Z + 0.5,
                Component.text("◆ คลิกขวาเพื่อเข้าห้องสมุด", Ui.GOLD));
        exhibits.panel(Layout.R4_GATE_X + 0.5, FLOOR + 3.6, Layout.R4_GATE_Z - 2.5, Component.text()
                .append(Ui.title("ค้นหาในห้องสมุด")).append(Component.newline())
                .append(Component.text("พิมพ์ /ค้นหา <ข้อความ> เช่น /ค้นหา มาหาเรา", Ui.INK)).append(Component.newline())
                .append(Component.text("ใช้ได้เฉพาะ 32 ตัวนี้: " + Alphabet.LETTERS.trim() + " และช่องว่าง "
                        + "(ไม่มีวรรณยุกต์และสระบนล่าง เพราะ Minecraft วางตำแหน่งให้ไม่ได้)", NamedTextColor.GRAY))
                .build());
        int w = Layout.R5_DOOR_WIDTH;
        exhibits.marker(Layout.R5_WRITE_X0 + w / 2.0, FLOOR + 3.3, Layout.R4_MAX_Z - 0.8,
                Component.text("ห้อง 5 · เขียนเอง ▼", Ui.GOLD));
        exhibits.marker(Layout.R5_SEARCH_X0 + w / 2.0, FLOOR + 3.3, Layout.R4_MAX_Z - 0.8,
                Component.text("ห้อง 5 · ค้นหาในบาเบล ▼", Ui.GOLD));
    }

    /** Re-sends this player's demo shelf and lever. */
    public void redraw(Player p, Visitor v) {
        Map<Position, BlockData> out = new HashMap<>();
        for (int slot = 0; slot < DEMO; slot++) {
            int pattern = demoPattern(slot, v.room4Shuffled);
            for (int cell = 0; cell < 4; cell++) {
                int[] at = Layout.room4DemoCell(slot, cell);
                out.put(Position.block(at[0], FLOOR, at[1]),
                        MuseumGenerator.wool(Layout.bit(pattern, cell)).createBlockData());
            }
        }
        out.put(Position.block(Layout.R4_LEVER_X, FLOOR + 1, Layout.R4_LEVER_Z), v.room4Shuffled ? leverOn : leverOff);
        exhibits.fake(p, out);
    }

    public static boolean isLever(Block b) {
        return b.getX() == Layout.R4_LEVER_X && b.getY() == FLOOR + 1 && b.getZ() == Layout.R4_LEVER_Z;
    }

    public static boolean isGate(Block b) {
        return b.getX() == Layout.R4_GATE_X && b.getY() == FLOOR + 1 && b.getZ() == Layout.R4_GATE_Z;
    }

    public static boolean onDemo(Block b) {
        return b.getY() == FLOOR && Layout.room4DemoAt(b.getX(), b.getZ()) != null;
    }

    public void pull(Player p, Visitor v) {
        v.room4Shuffled = !v.room4Shuffled;
        p.playSound(p.getLocation(), Sound.BLOCK_LEVER_CLICK, 1f, v.room4Shuffled ? 0.6f : 0.5f);
        p.sendActionBar(Component.text(v.room4Shuffled
                ? "สับแล้ว: ลวดลายย้ายที่ แต่ยังมีครบ 16 แบบ ไม่มีแบบไหนซ้ำหรือหาย"
                : "เรียงตามเลข: ช่องที่ n คือลวดลายเลขที่ n เหมือนผนังห้อง 1", Ui.GOLD));
    }

    /** Tells which pattern a demo slot holds, in both orders. */
    public void inspect(Player p, Visitor v, Block b) {
        int slot = Layout.room4DemoAt(b.getX(), b.getZ())[0];
        int shuffled = demoPattern(slot, true);
        p.sendActionBar(Component.text("ช่องที่ " + slot + ": " + (v.room4Shuffled
                ? "ตอนสับเป็นลวดลายเลขที่ " + shuffled + " (ถ้าเรียงตามเลขจะเป็นเลขที่ " + slot + ")"
                : "ตอนเรียงเป็นลวดลายเลขที่ " + slot + " (ถ้าสับจะเป็นเลขที่ " + shuffled + ")"), Ui.GOLD));
    }

    public void enterLibrary(Player p) {
        library.enter(p);
        p.sendMessage(Ui.say(WHO, "ยินดีต้อนรับสู่ห้องสมุด ห้องหกเหลี่ยมต่อกันไปทางตะวันออกและตะวันตก มีทางเดินแคบ ๆ คั่น "
                + "คลิกขวาที่ชั้นหนังสือเพื่อเลือกเล่ม หรือพิมพ์ /ค้นหา ตามด้วยข้อความ จะกลับก็พิมพ์ /museum"));
    }

    public boolean talk(Player p, String id) {
        if (!GUIDE.equals(id)) {
            return false;
        }
        p.sendMessage(Component.empty());
        p.sendMessage(Ui.title("ห้องสมุดแห่งบาเบล"));
        p.sendMessage(Ui.say(WHO, "ในเรื่องสั้นของบอร์เฆส ห้องสมุดเป็นห้องหกเหลี่ยมต่อกันไม่รู้จบ แต่ละห้องมีชั้นหนังสือ 4 ด้าน "
                + "ด้านละ 5 ชั้น ชั้นละ 32 เล่ม และมีหนังสือทุกเล่มที่เขียนได้ด้วยตัวอักษรชุดหนึ่ง ห้องสมุดข้างในนี้ก็ทำแบบเดียวกัน "
                + "แต่ใช้อักษรไทย " + Alphabet.SIZE + " ตัว"));
        p.sendMessage(Ui.say(WHO, "บอกตรง ๆ ว่าหนังสือของเราบางกว่าต้นฉบับ เล่มละ " + Fmt.grouped(Library.LETTERS)
                + " ตัวอักษร ส่วนของบอร์เฆส " + Fmt.grouped(Library.ORIGINAL_LETTERS) + " ตัว (หนากว่าราว "
                + Math.round((double) Library.ORIGINAL_LETTERS / Library.LETTERS)
                + " เท่า) เพราะหน้าหนังสือใน Minecraft เล็กกว่ากระดาษจริงมาก ส่วนอักษร 32 ตัวก็ไม่ครบทั้งภาษา "
                + "เหมือนที่บอร์เฆสใช้แค่ 25 ตัว"));
        p.sendMessage(Ui.say(WHO, "เกมทายใจของห้องนี้: ถ้าฉันแอบเลือกหนังสือไว้เล่มหนึ่ง คุณต้องถามใช่/ไม่ใช่ถึง "
                + Fmt.grouped(Library.space().totalBits()) + " ข้อ (ตัวอักษรละ 5 ข้อ เพราะ 2×2×2×2×2 = 32) "
                + "ถามวินาทีละข้อไม่หยุดเลย ก็ยังต้องใช้เวลา " + Fmt.duration(Library.space().totalBits())));
        p.sendMessage(Component.text("  ")
                .append(Ui.button("เข้าห้องสมุด", "ไปที่ห้องหกเหลี่ยม", this::enterLibrary))
                .append(Component.text(" "))
                .append(Ui.button("ค้นหา \"มาหาเรา\"", "ลองค้นหาข้อความตัวอย่าง", pl -> library.search(pl, "มาหาเรา", false))));
        return true;
    }
}
