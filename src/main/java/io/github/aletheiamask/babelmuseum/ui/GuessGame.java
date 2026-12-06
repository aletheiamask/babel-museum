package io.github.aletheiamask.babelmuseum.ui;

import io.github.aletheiamask.babelmuseum.core.Fmt;
import io.github.aletheiamask.babelmuseum.world.Layout;
import java.math.BigInteger;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

/**
 * The yes/no guessing game that runs through every room (docs/concept.md, "เกมทายใจ"). The librarian hides one
 * pattern; the player may only ask "is this cell black?". Knowing it for sure always takes one question per cell,
 * which is exactly the length of the pattern's address.
 */
public final class GuessGame {

    private static final String WHO = "บรรณารักษ์";

    private final int width;
    private final int cells;
    private final int secret;
    private final boolean[] asked;
    private final IntSupplier board;
    private final Supplier<GuessGame> current;
    private final Runnable onSolved;
    private int questions;
    private boolean over;

    /**
     * @param board   the player's own board, used when they try to answer early
     * @param current which game the player is playing now; buttons of an older game do nothing
     */
    public GuessGame(int width, IntSupplier board, Supplier<GuessGame> current, Runnable onSolved) {
        this.width = width;
        this.cells = width * width;
        this.secret = ThreadLocalRandom.current().nextInt(1 << cells);
        this.asked = new boolean[cells];
        this.board = board;
        this.current = current;
        this.onSolved = onSolved;
    }

    public void begin(Player p) {
        p.sendMessage(Component.empty());
        p.sendMessage(Ui.title("เกมทายใจ · " + width + "×" + width));
        p.sendMessage(Ui.say(WHO, "ฉันแอบเลือกลวดลายไว้หนึ่งแบบจาก " + Fmt.grouped(1L << cells)
                + " แบบ คุณถามได้แค่คำถามที่ตอบ 'ใช่' หรือ 'ไม่ใช่' คลิก [?] เพื่อถามว่าช่องนั้นเป็นสีดำไหม"));
        show(p);
    }

    private void show(Player p) {
        TextComponent.Builder out = Component.text();
        for (int row = 0; row < width; row++) {
            out.append(Component.text("  "));
            for (int col = 0; col < width; col++) {
                int k = row * width + col;
                if (asked[k]) {
                    // Same width as a "[?]" button so the grid stays square.
                    out.append(Component.text("[", NamedTextColor.DARK_GRAY))
                            .append(Ui.square(Layout.bit(secret, k)))
                            .append(Component.text("]", NamedTextColor.DARK_GRAY));
                } else {
                    String where = "แถว " + (row + 1) + " ช่อง " + (col + 1);
                    out.append(Ui.button("?", "ถาม: " + where + " เป็นสีดำใช่ไหม", pl -> ask(pl, k)));
                }
                out.append(Component.text(" "));
            }
            out.append(Component.newline());
        }
        out.append(Component.text("ถามไปแล้ว " + questions + " ข้อ  ", NamedTextColor.GRAY));
        out.append(Ui.button("ตอบด้วยลวดลายบนกระดาน", "เทียบลวดลายบนกระดานของคุณกับที่ฉันเลือก", this::answer));
        p.sendMessage(out.build());
    }

    private boolean live() {
        return !over && current.get() == this;
    }

    private void ask(Player p, int k) {
        if (!live() || asked[k]) {
            return;
        }
        asked[k] = true;
        questions++;
        p.sendMessage(Ui.say(WHO, Layout.bit(secret, k) ? "ใช่ ช่องนั้นสีดำ" : "ไม่ใช่ ช่องนั้นสีขาว"));
        if (questions == cells) {
            finish(p, "ครบแล้ว! ถาม " + cells + " ข้อ คุณก็รู้ลวดลายแน่นอน เท่ากับจำนวนช่องพอดี "
                    + "ไม่ว่าฉันจะเลือกแบบไหน ก็ต้องถามเท่านี้เสมอ");
        } else {
            show(p);
        }
    }

    private void answer(Player p) {
        if (!live()) {
            return;
        }
        if (board.getAsInt() != secret) {
            p.sendMessage(Ui.say(WHO, "ยังไม่ใช่ ลวดลายบนกระดานของคุณไม่ตรงกับที่ฉันเลือก ถามต่อได้เลย"));
            show(p);
            return;
        }
        int guessed = cells - questions;
        if (guessed == 0) {
            finish(p, "ถูกต้อง! คุณถามครบ " + cells + " ข้อ จึงรู้แน่นอน");
        } else {
            BigInteger odds = BigInteger.ONE.shiftLeft(guessed);
            finish(p, "ถูก! แต่คุณถามแค่ " + questions + " ข้อ อีก " + guessed + " ช่องคุณเดาเอา "
                    + "โอกาสเดาถูกแบบนี้มี 1 ใน " + Fmt.grouped(odds) + " ถ้าจะรู้แน่นอนต้องถามครบ "
                    + cells + " ข้อ");
        }
    }

    private void finish(Player p, String text) {
        over = true;
        p.sendMessage(Ui.say(WHO, text));
        p.sendMessage(Component.text("ลวดลายที่ฉันเลือก (เลขที่ " + secret + "):", NamedTextColor.GRAY));
        p.sendMessage(Ui.grid(secret, width));
        onSolved.run();
    }
}
