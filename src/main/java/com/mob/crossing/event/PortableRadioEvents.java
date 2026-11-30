package com.mob.crossing.event;

import com.mob.crossing.MobCrossing;
import com.mob.crossing.block.PortableRadioBlock;
import net.minecraft.world.InteractionHand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = MobCrossing.MODID)
public class PortableRadioEvents {
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() == InteractionHand.MAIN_HAND
                && event.getItemStack().isEmpty()
                && event.getUseBlock().isDefault()
                && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof PortableRadioBlock) {
            event.setUseBlock(TriState.TRUE);
        }
    }
}
