package imagemapart;

import net.minecraft.world.level.material.MapColor;
import java.util.ArrayList;
import java.util.List;

/** A list of colours. rgb[i] is the colour, ids[i] is a block index or a map byte.. */
public record Palette(int[] rgb, int[] ids) {
    /** block name : Minecraft map colour id */
    static final String[] BLOCKS = ("grass_block:1 sandstone:2 mushroom_stem:3 redstone_block:4 packed_ice:5 "
        + "iron_block:6 white_concrete:8 clay:9 dirt:10 stone:11 oak_planks:13 quartz_block:14 orange_concrete:15 "
        + "magenta_concrete:16 light_blue_concrete:17 yellow_concrete:18 lime_concrete:19 pink_concrete:20 "
        + "gray_concrete:21 light_gray_concrete:22 cyan_concrete:23 purple_concrete:24 blue_concrete:25 "
        + "brown_concrete:26 green_concrete:27 red_concrete:28 black_concrete:29 gold_block:30 "
        + "prismarine_bricks:31 lapis_block:32 emerald_block:33 spruce_planks:34 netherrack:35 "
        + "white_terracotta:36 orange_terracotta:37 magenta_terracotta:38 light_blue_terracotta:39 "
        + "yellow_terracotta:40 lime_terracotta:41 pink_terracotta:42 gray_terracotta:43 "
        + "light_gray_terracotta:44 cyan_terracotta:45 purple_terracotta:46 blue_terracotta:47 "
        + "brown_terracotta:48 green_terracotta:49 red_terracotta:50 black_terracotta:51").split(" ");

    private static final int[] SHADES = {180, 220, 255, 135};

    static String blockName(int i) { return BLOCKS[i].split(":")[0]; }

    private static int shade(int color, int m) {
        return ((color >> 16 & 255) * m / 255) << 16 | ((color >> 8 & 255) * m / 255) << 8 | (color & 255) * m / 255;
    }

    static Palette flat() {
        int[] rgb = new int[BLOCKS.length], ids = new int[BLOCKS.length];
        for (int i = 0; i < BLOCKS.length; i++) {
            rgb[i] = shade(MapColor.byId(Integer.parseInt(BLOCKS[i].split(":")[1])).col, 220);
            ids[i] = i;
        }
        return new Palette(rgb, ids);
    }

    static Palette full() {
        List<int[]> list = new ArrayList<>();
        for (int c = 1; c < 62; c++) {
            int col = MapColor.byId(c).col;
            if (col == 0) continue;
            for (int s = 0; s < 4; s++) list.add(new int[]{shade(col, SHADES[s]), c * 4 + s});
        }
        return new Palette(list.stream().mapToInt(a -> a[0]).toArray(), list.stream().mapToInt(a -> a[1]).toArray());
    }

    byte mapByte(int id) { return (byte) id; }
}
