package io.github.aletheiamask.babelmuseum.room;

import static io.github.aletheiamask.babelmuseum.world.Layout.FLOOR;

import io.github.aletheiamask.babelmuseum.core.Fmt;
import io.github.aletheiamask.babelmuseum.ui.GuessGame;
import io.github.aletheiamask.babelmuseum.ui.Notebook;
import io.github.aletheiamask.babelmuseum.ui.Ui;
import io.github.aletheiamask.babelmuseum.world.Layout;
import io.github.aletheiamask.babelmuseum.world.MuseumGenerator;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

/**
 * Room 2, "เริ่มเกินมือ": the hall floor holds all 512 3x3 patterns. A race shows that walking around to find one is
 * slow, and that jumping straight to it needs the whole pattern known in advance. Past the hall, a corridor really
 * holds all 65,536 4x4 patterns, with a minecart to feel how long that is.
 */
public final class Room2 {

    static final String RACE = "room2_race";
    static final String GUIDE = "room2_guide";
    private static final String WHO = "ผู้คุมการแข่ง";

    /** Vanilla speeds in blocks per second, used for the corridor sign. */
    private static final double WALK = 4.317;
    private static final double SPRINT = 5.612;
    private static final double MINECART = 8.0;

    /** Speed II while walking the hall in round one, so 512 patterns take a run rather than a stroll. */
    private static final int SPEED_LEVEL = 1;
    private static final int SPEED_TICKS = 20 * 60 * 5;

    private final Exhibits exhibits;
    private final Notebook notebook;
    private final Function<Player, Visitor> visitors;

    public Room2(Exhibits exhibits, Notebook notebook, Function<Player, Visitor> visitors) {
        this.exhibits = exhibits;
        this.notebook = notebook;
        this.visitors = visitors;
    }

    public void spawn() {
        exhibits.panel(57.5, FLOOR + 3.2, 2.5, Component.text()
                .append(Ui.title("ห้อง 2 · เริ่มเกินมือ")).append(Component.newline())
                .append(Component.text("แค่เพิ่มจาก 2×2 เป็น 3×3 จะมีกี่แบบ?", Ui.INK)).append(Component.newline())
                .append(Component.text("พื้นห้องนี้ปูลวดลาย 3×3 ไว้ครบทุกแบบ ลองเดาก่อน แล้วเดินดูเลขที่ตรงแถบล่างจอ",
                        NamedTextColor.GRAY))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("คุยกับผู้คุมการแข่งเพื่อแข่งหาลวดลาย", NamedTextColor.GRAY))
                .build());
        exhibits.panel(57.5, FLOOR + 3.2, -3.5, Component.text()
                .append(Ui.title("เปรียบเทียบ")).append(Component.newline())
                .append(Component.text("กุญแจรหัสกระเป๋า 3 หลัก = " + Fmt.grouped(1000) + " แบบ", Ui.INK))
                .append(Component.newline())
                .append(Component.text("รหัส PIN 6 หลัก = " + Fmt.grouped(1_000_000) + " แบบ", Ui.INK))
                .append(Component.newline())
                .append(Component.text("ทุกแบบ \"มีอยู่\" แล้ว แต่ถ้าไม่รู้ล่วงหน้า ต้องลองทีละแบบ", NamedTextColor.GRAY))
                .build());
        for (int x = 72; x < Layout.HALL_WALL_E; x += 40) {
            exhibits.marker(x + 0.5, FLOOR + 2.4, Layout.HALL_WALL_N + 1.3,
                    Component.text("▲ ฝั่งนี้คือด้านบนของทุกลวดลาย", Ui.GOLD));
        }
        exhibits.marker(Layout.R2_BOARD_X + 1.5, FLOOR + 1.3, Layout.R2_BOARD_Z - 0.4,
                Component.text("▲ ด้านบน · กระดานของคุณ", Ui.GOLD));
        exhibits.marker(Layout.R2_TARGET_X + 1.5, FLOOR + 1.3, Layout.R2_TARGET_Z - 0.4,
                Component.text("▲ ด้านบน · ลวดลายที่ต้องหา", Ui.GOLD));
        exhibits.guide(57.5, 9.5, -90, WHO, RACE);
        exhibits.guide(57.5, -11.5, -90, "บรรณารักษ์ · เกมทายใจ", GUIDE);

        long length = (long) Layout.COR_PITCH * Layout.COR_COUNT;
        int extraCells = 16 - 9;
        exhibits.panel(Layout.COR_MIN_X + 2.5, FLOOR + 3.2, -1.5, Component.text()
                .append(Ui.title("ทางเดิน 4×4 · " + Fmt.grouped(Layout.COR_COUNT) + " แบบ")).append(Component.newline())
                .append(Component.text("ทางเดินนี้มีลวดลาย 4×4 ครบทุกแบบจริง ไม่ได้ย่อ", Ui.INK)).append(Component.newline())
                .append(Component.text("ยาว " + Fmt.grouped(length) + " บล็อก", Ui.GOLD)).append(Component.newline())
                .append(Component.text("เดินไม่หยุดพัก " + Fmt.duration(length / WALK) + " · วิ่ง "
                        + Fmt.duration(length / SPRINT) + " · รถราง (minecart) " + Fmt.duration(length / MINECART), Ui.INK))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("เหมือนข้าวบนกระดานหมากรุก เพิ่ม 1 ช่อง จำนวนแบบคูณ 2 · จาก 3×3 เป็น 4×4 เพิ่ม "
                        + extraCells + " ช่อง จึงคูณ 2^" + extraCells + " = " + (1 << extraCells), NamedTextColor.GRAY))
                .append(Component.newline())
                .append(Component.text("คลิกขวาหินแม่เหล็ก (lodestone) เพื่อขึ้นรถราง กด Shift เพื่อลง", NamedTextColor.GRAY))
                .build());
        exhibits.panel(Layout.COR_MAX_X - 1.5, FLOOR + 3.2, 0.5, Component.text()
                .append(Ui.title("ปลายทาง")).append(Component.newline())
                .append(Component.text("คุณผ่านลวดลาย 4×4 มาครบทั้ง " + Fmt.grouped(Layout.COR_COUNT) + " แบบแล้ว", Ui.INK))
                .append(Component.newline())
                .append(Component.text("พิมพ์ /museum เพื่อกลับห้องโถง", NamedTextColor.GRAY))
                .build());
    }

    /** Re-sends this player's board and race target; safe to call any time. */
    public void redraw(Player p, Visitor v) {
        for (int cell = 0; cell < 9; cell++) {
            exhibits.fake(p, Layout.R2_BOARD_X + cell % 3, FLOOR, Layout.R2_BOARD_Z + cell / 3,
                    MuseumGenerator.wool(Layout.bit(v.room2Board, cell)));
            int tx = Layout.R2_TARGET_X + cell % 3;
            int tz = Layout.R2_TARGET_Z + cell / 3;
            if (v.race != null && v.race.stage != Visitor.Race.Stage.DONE) {
                exhibits.fake(p, tx, FLOOR, tz, MuseumGenerator.wool(Layout.bit(v.race.target, cell)));
            } else {
                exhibits.real(p, tx, FLOOR, tz);
            }
        }
    }

    /** Called a few times a second for players in the hall or the corridor. */
    public void tick(Player p, Visitor v) {
        Location at = p.getLocation();
        int x = at.getBlockX();
        int z = at.getBlockZ();
        if (v.region == Layout.Region.CORRIDOR) {
            int pattern = Layout.corridorProgress(x);
            if (pattern < 0) {
                p.sendActionBar(Component.text("สถานีรถราง · ลวดลายเลขที่ 0 อยู่ข้างหน้า", Ui.GOLD));
                return;
            }
            double percent = 100.0 * (pattern + 1) / Layout.COR_COUNT;
            p.sendActionBar(Component.text(String.format(Locale.US, "ลวดลาย 4×4 เลขที่ %s (เลข 0 ถึง %s) ผ่านมาแล้ว %.3f%%",
                    Fmt.grouped(pattern), Fmt.grouped(Layout.COR_COUNT - 1), percent), Ui.GOLD));
            return;
        }
        int[] under = Layout.hallAt(x, z);
        if (under == null) {
            return;
        }
        p.sendActionBar(Component.text("คุณยืนอยู่บนลวดลายเลขที่ " + under[0] + " (เลข 0 ถึง " + (Layout.HALL_COUNT - 1) + ")", Ui.GOLD));
        Visitor.Race race = v.race;
        if (race != null && race.stage == Visitor.Race.Stage.WALK && under[0] == race.target) {
            race.walkSeconds = (System.nanoTime() - race.started) / 1e9;
            race.stage = Visitor.Race.Stage.BUILD;
            clearSpeed(p);
            p.playSound(at, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
            p.sendMessage(Ui.say(WHO, "เจอแล้ว! ใช้เวลา " + Fmt.duration(race.walkSeconds)
                    + " รอบสองลองวิธีใหม่ สร้างลวดลายเดียวกันบนกระดานข้างบรรณารักษ์ แล้วกด [ไปเลย]"));
            p.sendMessage(Component.text("  ").append(Ui.button("เริ่มรอบสอง", "พาไปที่กระดาน แล้วจับเวลาใหม่",
                    pl -> roundTwo(pl, race))));
        }
    }

    public static boolean onBoard(Block b) {
        return b.getY() == FLOOR && Layout.room2BoardCell(b.getX(), b.getZ()) >= 0;
    }

    public static boolean isStation(Block b) {
        return b.getX() == Layout.COR_STATION_X && b.getY() == FLOOR + 1 && b.getZ() == Layout.COR_STATION_Z;
    }

    /** Flips one cell. The caller redraws a tick later, after the server's own block update for the click. */
    public void click(Player p, Visitor v, Block b) {
        int cell = Layout.room2BoardCell(b.getX(), b.getZ());
        v.room2Board ^= 1 << cell;
        p.playSound(p.getLocation(), Sound.BLOCK_WOOL_PLACE, 1f, 1f);
        p.sendActionBar(Component.text("กระดานของคุณ = ลวดลายเลขที่ " + v.room2Board, Ui.GOLD));
    }

    public boolean talk(Player p, String id) {
        if (GUIDE.equals(id)) {
            GuessGame game = new GuessGame(3, () -> visitors.apply(p).room2Board, () -> visitors.apply(p).guess, () -> { });
            visitors.apply(p).guess = game;
            game.begin(p);
            return true;
        }
        if (!RACE.equals(id)) {
            return false;
        }
        Visitor v = visitors.apply(p);
        Visitor.Race race = new Visitor.Race(ThreadLocalRandom.current().nextInt(Layout.HALL_COUNT));
        v.race = race;
        redraw(p, v);
        p.sendMessage(Component.empty());
        p.sendMessage(Ui.title("แข่งหาลวดลาย · รอบแรก"));
        p.sendMessage(Ui.say(WHO, "หาลวดลายนี้บนพื้นห้องให้เจอ แล้วไปยืนบนนั้น ตัวอย่างอยู่บนพื้นข้างฉัน "
                + "ด้านบนของลวดลายคือฝั่งที่มีป้าย ▲ เริ่มจับเวลา!"));
        p.sendMessage(Ui.grid(race.target, 3));
        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, SPEED_TICKS, SPEED_LEVEL, false, false, true));
        p.sendMessage(Component.text("  ระหว่างเดินหา คุณจะวิ่งเร็วขึ้น (Speed II) หายเองเมื่อเจอลวดลาย ออกจากห้อง หรือครบ 5 นาที", NamedTextColor.GRAY));
        return true;
    }

    /** Removes the Speed this room gave, and only that: a Speed of another level or source is left alone. */
    public static void clearSpeed(Player p) {
        PotionEffect speed = p.getPotionEffect(PotionEffectType.SPEED);
        if (speed != null && speed.getAmplifier() == SPEED_LEVEL && !speed.hasParticles() && !speed.isAmbient()
                && speed.getDuration() <= SPEED_TICKS) {
            p.removePotionEffect(PotionEffectType.SPEED);
        }
    }

    /** Leaving the hall mid-race ends the walk: the Speed goes, and the race has to be started again. */
    public void leftRoom(Player p, Visitor v) {
        if (v.race != null && v.race.stage == Visitor.Race.Stage.WALK) {
            v.race = null;
            clearSpeed(p);
            redraw(p, v);
            p.sendMessage(Ui.say(WHO, "ออกจากห้องแล้ว การแข่งรอบนี้ยกเลิกนะ อยากเล่นใหม่ก็มาคุยกับฉันได้"));
        }
    }

    private void roundTwo(Player p, Visitor.Race race) {
        Visitor v = visitors.apply(p);
        if (v.race != race || race.stage != Visitor.Race.Stage.BUILD) {
            return;
        }
        // Stand south of the board facing north, so the board reads like the hall floor.
        p.teleport(new Location(exhibits.world(), Layout.R2_BOARD_X + 1.5, FLOOR + 1, Layout.R2_BOARD_Z + 4.5, 180, 30));
        race.started = System.nanoTime();
        p.sendMessage(Ui.say(WHO, "สร้างลวดลายนี้บนกระดานตรงหน้า แล้วกด [ไปเลย] เริ่มจับเวลา!"));
        p.sendMessage(Ui.grid(race.target, 3));
        p.sendMessage(Component.text("  ").append(Ui.button("ไปเลย", "พาไปยืนบนลวดลายที่ตรงกับกระดานของคุณทันที",
                pl -> jump(pl, race))));
    }

    private void jump(Player p, Visitor.Race race) {
        Visitor v = visitors.apply(p);
        if (v.race != race || race.stage != Visitor.Race.Stage.BUILD) {
            return;
        }
        if (v.room2Board != race.target) {
            p.sendMessage(Ui.say(WHO, "กระดานของคุณยังไม่ตรงกับตัวอย่าง ต้องรู้ครบทุกช่องก่อนถึงจะไปถูกที่"));
            p.sendMessage(Ui.grid(race.target, 3));
            return;
        }
        double seconds = (System.nanoTime() - race.started) / 1e9;
        int[] centre = Layout.hallCell(race.target, 4);
        Location to = new Location(exhibits.world(), centre[0] + 0.5, FLOOR + 1, centre[1] + 0.5, 180, 0);
        p.teleport(to);
        p.playSound(to, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.2f);
        race.stage = Visitor.Race.Stage.DONE;
        redraw(p, v);
        String compare = seconds < race.walkSeconds
                ? "รอบสองเร็วกว่า เพราะพอรู้ลวดลายครบแล้ว ก็ไปถึงได้ทันที"
                : "รอบสองไม่ได้เร็วกว่าเสมอไป ห้องเล็กแค่นี้ เดินหาเอาก็ยังไหว";
        p.sendMessage(Ui.say(WHO, "รอบแรกเดินหา " + Fmt.duration(race.walkSeconds) + " รอบสอง " + Fmt.duration(seconds)
                + " " + compare + " แต่สังเกตไหม ก่อนจะสร้างลวดลายได้ คุณต้องรู้ทั้ง 9 ช่องก่อน "
                + "รู้ 9 ช่องก็เท่ากับถาม 9 ข้อในเกมทายใจ ห้องยิ่งใหญ่ ยิ่งเดินหาไม่ไหว "
                + "ลองไปดูทางเดิน 4×4 ทางตะวันออก แล้วไปต่อห้อง 3 ที่ประตูทางใต้ตรงมุมห้องนี้"));
        notebook.unlock(p, Notebook.Entry.ROOM2);
    }

    public void ride(Player p) {
        if (p.isInsideVehicle()) {
            return;
        }
        Location start = new Location(exhibits.world(), Layout.COR_STATION_X + 1.5, FLOOR + 1, Layout.COR_RAIL_Z + 0.5, -90, 0);
        if (!exhibits.world().getNearbyEntitiesByType(Minecart.class, start, 2).isEmpty()) {
            p.sendMessage(Ui.say("พนักงานรถราง", "ยังมีรถรางจอดอยู่ที่สถานี รอให้คันนั้นออกไปก่อนนะ"));
            return;
        }
        Minecart cart = exhibits.world().spawn(start, Minecart.class, c -> exhibits.tag(c, "cart"));
        if (!cart.addPassenger(p)) {
            cart.remove();
            return;
        }
        cart.setVelocity(new Vector(0.4, 0, 0));
        p.sendMessage(Ui.say("พนักงานรถราง", "รถรางวิ่งวินาทีละ " + Fmt.grouped((long) MINECART)
                + " บล็อก เร็วสุดเท่าที่รถรางในเกมทำได้ ดูแถบล่างจอว่าผ่านไปกี่แบบแล้ว กด Shift เพื่อลง"));
    }
}
