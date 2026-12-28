package imagemapart;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.List;

final class MapScreen extends Screen {
    private final ImageMapart mod;
    private String status = "Hold a filled map, then drop a photo here.";

    MapScreen(ImageMapart mod) {
        super(Component.literal("Map Image"));
        this.mod = mod;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Remove image"), b -> status = mod.clear())
            .bounds(width / 2 - 102, height / 2 + 40, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(width / 2 + 2, height / 2 + 40, 100, 20).build());
    }

    @Override
    public void onFilesDrop(List<Path> files) {
        if (!files.isEmpty()) status = mod.apply(files.get(0));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.fill(width / 2 - 120, height / 2 - 50, width / 2 + 120, height / 2 + 25, 0x80000000);
        g.drawCenteredString(font, title, width / 2, height / 2 - 40, 0xFFFFFFFF);
        g.drawCenteredString(font, "Drag a PNG or JPG into this window", width / 2, height / 2 - 18, 0xFFAAAAAA);
        g.drawCenteredString(font, status, width / 2, height / 2 + 5, 0xFF55FF55);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
