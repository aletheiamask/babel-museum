package io.github.aletheiamask.babelmuseum.world;

import net.kyori.adventure.text.format.TextColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;

/** The 16 wool colours in Minecraft's dye order, which is also their digit 0-f in room 3. */
public final class Palette {

    private static final String[] NAMES = {
        "ขาว", "ส้ม", "บานเย็น", "ฟ้าอ่อน", "เหลือง", "เขียวอ่อน", "ชมพู", "เทา",
        "เทาอ่อน", "เขียวหัวเป็ด", "ม่วง", "น้ำเงิน", "น้ำตาล", "เขียว", "แดง", "ดำ",
    };
    private static final Material[] WOOL = new Material[16];
    private static final BlockData[] DATA = new BlockData[16];

    static {
        for (DyeColor d : DyeColor.values()) {
            WOOL[d.ordinal()] = Material.valueOf(d.name() + "_WOOL");
        }
    }

    private Palette() {
    }

    public static Material wool(int colour) {
        return WOOL[colour];
    }

    public static BlockData data(int colour) {
        if (DATA[colour] == null) {
            DATA[colour] = WOOL[colour].createBlockData();
        }
        return DATA[colour];
    }

    public static String name(int colour) {
        return NAMES[colour];
    }

    /** Chat colour for a wool colour; white is greyed so it still shows on a book's pale page. */
    public static TextColor ink(int colour) {
        if (colour == 0) {
            return TextColor.color(0xA8A8A8);
        }
        return TextColor.color(DyeColor.values()[colour].getColor().asRGB());
    }
}
