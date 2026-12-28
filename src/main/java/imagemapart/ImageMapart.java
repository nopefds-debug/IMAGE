package imagemapart;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class ImageMapart implements ClientModInitializer {
    private record Skin(byte[] image, byte[] original) {}

    private final Map<MapId, Skin> skins = new HashMap<>();

    @Override
    public void onInitializeClient() {
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.imagemapart.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick())
                if (mc.player != null && mc.screen == null) mc.setScreen(new MapScreen(this));
        });

        // server map updates would draw over the picture, so put it back
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.level == null) return;
            skins.forEach((id, skin) -> {
                MapItemSavedData data = mc.level.getMapData(id);
                if (data != null && !Arrays.equals(data.colors, skin.image())) paint(mc, id, data, skin.image());
            });
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> skins.clear());
    }

    private static void paint(Minecraft mc, MapId id, MapItemSavedData data, byte[] colors) {
        System.arraycopy(colors, 0, data.colors, 0, colors.length);
        mc.getMapTextureManager().update(id, data);
    }

    private static MapId heldMap(Minecraft mc) {
        MapId id = mc.player.getMainHandItem().get(DataComponents.MAP_ID);
        return id != null ? id : mc.player.getOffhandItem().get(DataComponents.MAP_ID);
    }

    /** Puts the image on the held map and returns a message for the menu. */
    String apply(Path file) {
        Minecraft mc = Minecraft.getInstance();
        MapId id = heldMap(mc);
        MapItemSavedData data = id == null ? null : mc.level.getMapData(id);
        if (data == null) return "Hold a filled map first.";
        try {
            BufferedImage source = ImageIO.read(file.toFile());
            if (source == null) return "Use a PNG or JPG file.";
            Palette palette = Palette.full();
            int[][] px = Dither.run(fit(source), palette);
            byte[] image = new byte[128 * 128];
            for (int y = 0; y < 128; y++)
                for (int x = 0; x < 128; x++) image[y * 128 + x] = palette.mapByte(px[y][x]);

            Skin old = skins.get(id);
            skins.put(id, new Skin(image, old != null ? old.original() : data.colors.clone()));
            paint(mc, id, data, image);
            return "Done! Only you can see it.";
        } catch (Exception e) {
            return "Failed: " + e.getMessage();
        }
    }

    String clear() {
        Minecraft mc = Minecraft.getInstance();
        MapId id = heldMap(mc);
        Skin skin = id == null ? null : skins.remove(id);
        if (skin == null) return "That map has no image on it.";
        MapItemSavedData data = mc.level.getMapData(id);
        if (data != null) paint(mc, id, data, skin.original());
        return "Removed.";
    }

    /** Crops from the centre to a 128x128 square. */
    private static BufferedImage fit(BufferedImage src) {
        int side = Math.min(src.getWidth(), src.getHeight());
        int x = (src.getWidth() - side) / 2, y = (src.getHeight() - side) / 2;
        BufferedImage out = new BufferedImage(128, 128, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setColor(java.awt.Color.WHITE);
        g.fillRect(0, 0, 128, 128);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, 128, 128, x, y, x + side, y + side, null);
        g.dispose();
        return out;
    }
}
