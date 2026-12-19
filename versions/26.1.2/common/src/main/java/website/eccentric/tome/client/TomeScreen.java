package website.eccentric.tome.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import website.eccentric.tome.TomeData;
import website.eccentric.tome.Tomes;
import website.eccentric.tome.network.SelectBookPayload;
import website.eccentric.tome.network.TomeNetwork;

import java.util.List;

public class TomeScreen extends Screen {
    private static final int PER_ROW = 6;
    private static final int CELL = 20;
    private static final int ICON = 16;
    private static final int PADDING = 4;

    private final InteractionHand hand;
    private TomeData.Entry hovered;

    public TomeScreen(InteractionHand hand) {
        super(Component.translatable("item.eccentrictome.tome"));
        this.hand = hand;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        ItemStack tome = minecraft.player.getItemInHand(hand);
        if (!Tomes.isTome(tome)) {
            onClose();
            return;
        }
        List<TomeData.Entry> entries = Tomes.data(tome).entries();
        int rows = Math.max(1, (entries.size() + PER_ROW - 1) / PER_ROW);
        int startX = width / 2 - PER_ROW * CELL / 2;
        int startY = height / 2 - rows * CELL + 45;
        graphics.fill(startX - PADDING, startY - PADDING, startX + PER_ROW * CELL + PADDING, startY + rows * CELL + PADDING, 0x22000000);
        hovered = null;
        for (int i = 0; i < entries.size(); i++) {
            TomeData.Entry entry = entries.get(i);
            int x = startX + (i % PER_ROW) * CELL;
            int y = startY + (i / PER_ROW) * CELL;
            graphics.item(entry.stack(), x, y);
            graphics.itemDecorations(font, entry.stack(), x, y);
            if (mouseX >= x && mouseY >= y && mouseX < x + ICON && mouseY < y + ICON) {
                hovered = entry;
            }
        }
        if (hovered != null) {
            graphics.setTooltipForNextFrame(font, hovered.stack(), mouseX, mouseY);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0 || hovered == null) {
            return super.mouseClicked(event, doubleClick);
        }
        TomeNetwork.sendToServer(new SelectBookPayload(hovered.key(), hovered.index()));
        onClose();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) {
            return true;
        }
        if (minecraft.options.keyInventory.matches(event)) {
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
