package website.eccentric.tome.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import website.eccentric.tome.Tomes;
import website.eccentric.tome.network.RevertToTomePayload;
import website.eccentric.tome.network.TomeNetwork;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public HitResult hitResult;

    @Shadow
    public LocalPlayer player;

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void eccentrictome$revertActiveBook(CallbackInfoReturnable<Boolean> cir) {
        if (player != null && hitResult != null && hitResult.getType() == HitResult.Type.MISS && Tomes.isActiveBook(player.getMainHandItem())) {
            TomeNetwork.sendToServer(RevertToTomePayload.INSTANCE);
        }
    }
}
