package website.eccentric.tome.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

public final class TomeClient {
    private TomeClient() {
    }

    public static void open(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new TomeScreen(hand));
    }
}
