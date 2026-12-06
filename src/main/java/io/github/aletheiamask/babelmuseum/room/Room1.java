package io.github.aletheiamask.babelmuseum.room;

import static io.github.aletheiamask.babelmuseum.world.Layout.FLOOR;

import io.github.aletheiamask.babelmuseum.ui.GuessGame;
import io.github.aletheiamask.babelmuseum.ui.Notebook;
import io.github.aletheiamask.babelmuseum.ui.Ui;
import io.github.aletheiamask.babelmuseum.world.Layout;
import io.github.aletheiamask.babelmuseum.world.MuseumGenerator;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/**
 * Room 1, "ครบทุกแบบ": a 2x2 board with two colours has 16 patterns, and all 16 hang on the north wall. Whatever the
 * player makes is already there, and the guessing game shows it takes 4 questions to name one.
 */
public final class Room1 {

    static final String GUIDE = "room1_guide";
    private static final int CELLS = 4;
    private static final int PATTERNS = 1 << CELLS;

    private final Exhibits exhibits;
    private final Notebook notebook;
    private final Function<Player, Visitor> visitors;

    public Room1(Exhibits exhibits, Notebook notebook, Function<Player, Visitor> visitors) {
        this.exhibits = exhibits;
        this.notebook = notebook;
        this.visitors = visitors;
    }

    public void spawn() {
        exhibits.panel(18.5, FLOOR + 3.2, 0.5, Component.text()
                .append(Ui.title("ห้อง 1 · ครบทุกแบบ")).append(Component.newline())
                .append(Component.text("กระดาน 2×2 กับขนแกะ 2 สี ทำลวดลายได้กี่แบบ?", Ui.INK))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("ยืนหน้ากระดานกลางห้อง หันไปทางผนังลวดลาย แล้วคลิกขวาที่ช่องเพื่อสลับสี "
                        + "ลองหาลวดลายของคุณบนผนัง", NamedTextColor.GRAY))
                .build());
        exhibits.panel(37.5, FLOOR + 3.2, 9.5, Component.text()
                .append(Ui.title("เปรียบเทียบ")).append(Component.newline())
                .append(Component.text("ไฟ " + CELLS + " ดวง แต่ละดวงเปิดหรือปิดได้", Ui.INK))
                .append(Component.newline())
                .append(Component.text("2 × 2 × 2 × 2 = " + PATTERNS + " แบบ", Ui.GOLD))
                .build());
        exhibits.marker(Layout.R1_BOARD_X + 1.0, FLOOR + 1.3, Layout.R1_BOARD_Z - 0.6,
                Component.text("▲ ด้านบนของลวดลาย", Ui.GOLD));
        for (int p = 0; p < PATTERNS; p++) {
            int[] a = Layout.room1WallCell(p, 0);
            exhibits.marker(a[0] + 1.0, Layout.room1PatternTopY(p) + 1.15, Layout.R1_MIN_Z + 1.3,
                    Component.text("เลขที่ " + p, Ui.INK));
        }
        exhibits.guide(40.5, 6.5, 90, "บรรณารักษ์ · เกมทายใจ", GUIDE);
    }

    /** Re-sends this player's board and frame; safe to call any time. */
    public void redraw(Player p, Visitor v) {
        for (int cell = 0; cell < CELLS; cell++) {
            exhibits.fake(p, Layout.R1_BOARD_X + cell % 2, FLOOR, Layout.R1_BOARD_Z + cell / 2,
                    MuseumGenerator.wool(Layout.bit(v.room1Board, cell)));
        }
        if (v.room1Highlighted >= 0 && v.room1Highlighted != v.room1Board) {
            frame(p, v.room1Highlighted, false);
        }
        frame(p, v.room1Board, true);
        v.room1Highlighted = v.room1Board;
    }

    public static boolean onBoard(Block b) {
        return b.getY() == FLOOR && Layout.room1BoardCell(b.getX(), b.getZ()) >= 0;
    }

    /** Flips one cell. The caller redraws a tick later, after the server's own block update for the click. */
    public void click(Player p, Visitor v, Block b) {
        int cell = Layout.room1BoardCell(b.getX(), b.getZ());
        v.room1Board ^= 1 << cell;
        p.playSound(p.getLocation(), Sound.BLOCK_WOOL_PLACE, 1f, 1f);
        p.sendActionBar(Component.text("ลวดลายของคุณคือเลขที่ " + v.room1Board + " ดูกรอบทองบนผนัง", Ui.GOLD));
        if (!v.room1Matched) {
            v.room1Matched = true;
            p.sendMessage(Ui.say("บรรณารักษ์", "ลวดลายนี้อยู่บนผนังมาก่อนคุณจะทำเสียอีก ลองเปลี่ยนเป็นแบบอื่นดู ก็มีอยู่แล้วเหมือนกัน "
                    + "ผนังมีครบทั้ง " + PATTERNS + " แบบ ไม่ขาดสักแบบ"));
        }
    }

    public boolean talk(Player p, String id) {
        if (!GUIDE.equals(id)) {
            return false;
        }
        GuessGame game = new GuessGame(2, () -> visitors.apply(p).room1Board, () -> visitors.apply(p).guess,
                () -> notebook.unlock(p, Notebook.Entry.ROOM1));
        visitors.apply(p).guess = game;
        game.begin(p);
        return true;
    }

    /** Gold frame around one wall pattern, for this player only. */
    private void frame(Player p, int pattern, boolean on) {
        int[] first = Layout.room1WallCell(pattern, 0);
        int minX = first[0] - 1;
        int maxX = first[0] + 2;
        int top = Layout.room1PatternTopY(pattern) + 1;
        int bottom = top - 3;
        int z = Layout.R1_MIN_Z;
        for (int x = minX; x <= maxX; x++) {
            for (int y = bottom; y <= top; y++) {
                if (x != minX && x != maxX && y != bottom && y != top) {
                    continue;
                }
                if (on) {
                    exhibits.fake(p, x, y, z, Material.GOLD_BLOCK);
                } else {
                    exhibits.real(p, x, y, z);
                }
            }
        }
    }
}
