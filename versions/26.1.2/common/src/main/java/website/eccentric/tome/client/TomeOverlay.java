package website.eccentric.tome.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import website.eccentric.tome.ModNames;
import website.eccentric.tome.TomeData;
import website.eccentric.tome.Tomes;
import website.eccentric.tome.config.TomeConfig;

import java.util.Optional;

public final class TomeOverlay {
    private TomeOverlay() {
    }

    public static void render(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (TomeConfig.disableOverlay() || minecraft.options.hideGui || minecraft.screen != null || minecraft.player == null || minecraft.level == null
                || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        InteractionHand hand = Tomes.hand(minecraft.player, Tomes::isTome);
        BlockState state = minecraft.level.getBlockState(hit.getBlockPos());
        if (hand == null || state.isAir()) {
            return;
        }
        Optional<TomeData.Entry> entry = Tomes.data(minecraft.player.getItemInHand(hand)).find(ModNames.of(state));
        if (entry.isEmpty()) {
            return;
        }
        int x = graphics.guiWidth() / 2 - 17;
        int y = graphics.guiHeight() / 2 + 2;
        graphics.item(entry.get().stack(), x, y);
        graphics.text(minecraft.font, entry.get().stack().getHoverName(), x + 20, y + 4, 0xFFFFFFFF);
        graphics.text(minecraft.font, Component.translatable("eccentrictome.convert").withStyle(ChatFormatting.GRAY), x + 25, y + 14, 0xFFFFFFFF);
    }
}
