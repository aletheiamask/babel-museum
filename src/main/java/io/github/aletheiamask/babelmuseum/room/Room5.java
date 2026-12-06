package io.github.aletheiamask.babelmuseum.room;

import static io.github.aletheiamask.babelmuseum.world.Layout.FLOOR;

import io.github.aletheiamask.babelmuseum.core.Fmt;
import io.github.aletheiamask.babelmuseum.ui.Notebook;
import io.github.aletheiamask.babelmuseum.ui.Ui;
import io.github.aletheiamask.babelmuseum.world.Layout;
import java.math.BigInteger;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;

/**
 * Room 5, the epilogue: two doors, "write it yourself" and "search Babel", open into the same room. Three signs look
 * at the internet, text-generating AI and passwords through the library, and the last notebook page links the repo.
 */
public final class Room5 {

    static final String GUIDE = "room5_guide";
    private static final String WHO = "บรรณารักษ์ใหญ่";
    /** Characters a US keyboard can type, space excluded. */
    static final int KEYBOARD = 94;
    static final int PASSWORD = 8;

    private final Exhibits exhibits;
    private final Notebook notebook;

    public Room5(Exhibits exhibits, Notebook notebook) {
        this.exhibits = exhibits;
        this.notebook = notebook;
    }

    /** 94^8. */
    static BigInteger passwords(int length) {
        return BigInteger.valueOf(KEYBOARD).pow(length);
    }

    /** Yes/no questions to pin down one password: the smallest q with 2^q ≥ 94^length. */
    static int questions(int length) {
        BigInteger n = passwords(length);
        int q = n.bitLength();
        return BigInteger.ONE.shiftLeft(q - 1).equals(n) ? q - 1 : q;
    }

    public void spawn() {
        double mid = (Layout.R5_MIN_X + Layout.R5_MAX_X) / 2.0 + 0.5;
        exhibits.panel(mid, FLOOR + 3.4, Layout.R5_MIN_Z + 3.5, Component.text()
                .append(Ui.title("ห้อง 5 · บทส่งท้าย")).append(Component.newline())
                .append(Component.text("ประตู \"เขียนเอง\" กับประตู \"ค้นหาในบาเบล\" พาคุณมาที่ห้องเดียวกัน", Ui.INK))
                .append(Component.newline())
                .append(Component.text("ในห้องสมุดที่มีทุกอย่าง จะหาของที่มีความหมายให้เจอ ก็ยากพอ ๆ กับเขียนขึ้นมาเอง",
                        Ui.GOLD))
                .build());
        exhibits.panel(Layout.R5_MIN_X + 7.5, FLOOR + 3.2, Layout.R5_MIN_Z + 11.5, Component.text()
                .append(Ui.title("1 · อินเทอร์เน็ตไม่ใช่บาเบล")).append(Component.newline())
                .append(Component.text("อินเทอร์เน็ตดูเหมือนมีทุกอย่าง แต่ทุกหน้ามีคนเลือกเขียน หรือสั่งให้เครื่องเขียน "
                        + "ถ้าเทียบกับห้องสมุดเมื่อกี้ อินเทอร์เน็ตทั้งหมดเล็กจิ๋ว และเกือบทุกหน้าอ่านออก", Ui.INK))
                .build());
        exhibits.panel(mid, FLOOR + 3.2, Layout.R5_MIN_Z + 15.5, Component.text()
                .append(Ui.title("2 · AI ที่สร้างข้อความ \"เขียน\" หรือ \"หา\"?")).append(Component.newline())
                .append(Component.text("AI เหมือนบรรณารักษ์ที่เดาว่าคุณอยากได้เล่มไหน แล้วเขียนเล่มนั้นออกมาทีละคำ "
                        + "มันไม่ได้เดินสุ่มในห้องสมุด เพราะถ้าสุ่มก็แทบไม่มีทางเจอ", Ui.INK)).append(Component.newline())
                .append(Component.text("คุณว่าการเดาทีละคำแบบนี้ นับเป็นการเขียนหรือการค้นหา?", NamedTextColor.GRAY))
                .build());
        BigInteger all = passwords(PASSWORD);
        exhibits.panel(Layout.R5_MAX_X - 6.5, FLOOR + 3.2, Layout.R5_MIN_Z + 11.5, Component.text()
                .append(Ui.title("3 · รหัสผ่านก็อยู่ในบาเบล")).append(Component.newline())
                .append(Component.text("แป้นพิมพ์อังกฤษพิมพ์ได้ " + KEYBOARD + " ตัว รหัส " + PASSWORD + " ตัวมี " + KEYBOARD + "^"
                        + PASSWORD + " ≈ " + Fmt.approx(all) + " แบบ", Ui.INK)).append(Component.newline())
                .append(Component.text("เกมทายใจรหัส " + PASSWORD + " ตัวต้องถามราว " + questions(PASSWORD) + " ข้อ ยาวขึ้น 1 ตัว "
                        + "จำนวนแบบเพิ่ม " + KEYBOARD + " เท่า (รหัส 12 ตัวต้องถาม " + questions(12) + " ข้อ)", Ui.INK))
                .append(Component.newline())
                .append(Component.text("รหัสของคุณ \"มีอยู่\" แล้วเสมอ ที่มันปลอดภัยก็เพราะหายากมาก",
                        NamedTextColor.GRAY))
                .build());
        exhibits.guide(mid, Layout.R5_MAX_Z - 4.5, 180, WHO + " · หน้าสุดท้ายของสมุดพก", GUIDE);
    }

    /** Called when a player walks in; says that both doors led here. */
    public void enter(Player p, Visitor v) {
        int door = Layout.room5Door(p.getLocation().getBlockX());
        if (door == 0) {
            return;
        }
        String came = door == 1 ? "เขียนเอง" : "ค้นหาในบาเบล";
        String other = door == 1 ? "ค้นหาในบาเบล" : "เขียนเอง";
        p.sendActionBar(Component.text("คุณเข้าประตู \"" + came + "\" มา แต่ประตู \"" + other + "\" ก็พามาห้องนี้เหมือนกัน",
                Ui.GOLD));
        v.room5Door = door;
    }

    public boolean talk(Player p, String id) {
        if (!GUIDE.equals(id)) {
            return false;
        }
        p.sendMessage(Component.empty());
        p.sendMessage(Ui.say(WHO, "คุณเดินมาตั้งแต่กระดาน 16 แบบ จนถึงห้องสมุดที่มีหนังสือมากกว่าอะตอมในจักรวาลไม่รู้กี่เท่า "
                + "ทุกห้องเล่าเรื่องเดียวกัน ของทุกชิ้นมีอยู่แล้ว แต่จะชี้ไปที่ชิ้นที่ต้องการได้ ต้องบอกรายละเอียดยาวพอ ๆ กับตัวมันเอง"));
        p.sendMessage(Ui.say(WHO, "ประตูสองบานถึงพามาที่เดียวกัน จะค้นหาในบาเบลให้เจอ หรือเขียนขึ้นมาเอง ก็ใช้แรงเท่ากัน"));
        notebook.unlock(p, Notebook.Entry.ROOM5);
        p.sendMessage(Component.text("  ")
                .append(Ui.button("เปิดสมุดพก", "สมุดพกของคุณ", notebook::open))
                .append(Component.text(" "))
                .append(Component.text("[โค้ดของพิพิธภัณฑ์]", NamedTextColor.AQUA, TextDecoration.UNDERLINED)
                        .clickEvent(ClickEvent.openUrl(Notebook.REPO))
                        .hoverEvent(HoverEvent.showText(Component.text(Notebook.REPO)))));
        return true;
    }
}
