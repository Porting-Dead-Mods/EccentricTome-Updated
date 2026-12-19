package website.eccentric.tome;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import website.eccentric.tome.client.TomeClient;
import website.eccentric.tome.network.SelectBookPayload;
import website.eccentric.tome.network.TomeNetwork;

import java.util.List;
import java.util.Optional;

public class TomeItem extends Item {
    public TomeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        Optional<TomeData.Entry> entry = Tomes.data(context.getItemInHand()).find(ModNames.of(level.getBlockState(context.getClickedPos())));
        if (entry.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            TomeNetwork.sendToServer(new SelectBookPayload(entry.get().key(), entry.get().index()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            TomeClient.open(hand);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String group = null;
        for (TomeData.Entry entry : Tomes.data(stack).entries()) {
            if (!entry.group().equals(group)) {
                group = entry.group();
                tooltip.add(Component.literal(ModNames.name(group)));
            }
            tooltip.add(Component.literal("  ").append(entry.stack().getHoverName()).withStyle(ChatFormatting.GRAY));
        }
    }
}
