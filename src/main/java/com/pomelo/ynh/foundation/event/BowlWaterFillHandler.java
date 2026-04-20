package com.pomelo.ynh.foundation.event;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.content.registry.ItemInit;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = YouNeedHydration.MODID)
public class BowlWaterFillHandler {
    
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        
        ItemStack heldItem = event.getItemStack();
        if (!heldItem.is(Items.BOWL)) {
            return;
        }
        
        HitResult hitResult = event.getEntity().pick(5.0, 0.0F, true);
        
        if (hitResult.getType() != HitResult.Type.BLOCK) {
            return;
        }
        
        BlockPos blockPos = ((BlockHitResult) hitResult).getBlockPos();
        Level level = event.getLevel();
        BlockState blockState = level.getBlockState(blockPos);
        
        if (!isWaterSource(level, blockPos, blockState)) {
            return;
        }
        
        heldItem.shrink(1);
        
        ItemStack dirtyWaterBowl = new ItemStack(ItemInit.DIRTY_WATER_BOWL.get());
        if (!event.getEntity().getInventory().add(dirtyWaterBowl)) {
            event.getEntity().drop(dirtyWaterBowl, false);
        }
        
        event.setCanceled(true);
    }
    
    private static boolean isWaterSource(Level level, BlockPos pos, BlockState state) {
        return state.getFluidState().isSource() && state.getFluidState().getType().isSame(Fluids.WATER);
    }
}
