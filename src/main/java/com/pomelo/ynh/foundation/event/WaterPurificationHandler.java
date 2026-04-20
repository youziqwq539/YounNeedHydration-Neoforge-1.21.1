package com.pomelo.ynh.foundation.event;

import com.pomelo.ynh.content.purity.WaterPurity;
import com.pomelo.ynh.content.registry.ItemInit;
import com.pomelo.ynh.foundation.item.LeatherKettleItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = "you_need_hydration")
public class WaterPurificationHandler {
    
    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        Level level = event.getLevel();
        
        if (level.isClientSide()) {
            return;
        }
        
        if (level.getGameTime() % 20 != 0) {
            return;
        }
        
        double worldSize = 30000000.0;
        AABB searchBox = new AABB(-worldSize, -worldSize, -worldSize, worldSize, worldSize, worldSize);
        
        for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, searchBox)) {
            ItemStack itemStack = itemEntity.getItem();
            
            if (isDirtyWaterItem(itemStack)) {
                BlockPos itemPos = itemEntity.blockPosition();
                
                if (hasHeatSourceNearby(level, itemPos)) {
                    ItemStack purifiedStack = purifyWaterItem(itemStack);
                    if (purifiedStack != null) {
                        itemEntity.setItem(purifiedStack);
                    }
                }
            }
        }
    }
    
    private static boolean isDirtyWaterItem(ItemStack itemStack) {
        if (itemStack.is(ItemInit.DIRTY_WATER_BOWL.get()) || 
            itemStack.is(ItemInit.DIRTY_WATER_BOTTLE.get())) {
            return true;
        }
        if (itemStack.is(ItemInit.LEATHER_KETTLE.get())) {
            return !LeatherKettleItem.isEmpty(itemStack) && 
                   LeatherKettleItem.getWaterPurity(itemStack) == WaterPurity.DIRTY;
        }
        return false;
    }
    
    private static boolean hasHeatSourceNearby(Level level, BlockPos pos) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockState blockState = level.getBlockState(checkPos);
                    
                    if (isHeatSource(blockState)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    private static boolean isHeatSource(BlockState blockState) {
        return blockState.is(Blocks.FIRE) ||
               blockState.is(Blocks.SOUL_FIRE) ||
               blockState.is(Blocks.CAMPFIRE) ||
               blockState.is(Blocks.SOUL_CAMPFIRE) ||
               (blockState.is(Blocks.LAVA) && blockState.getFluidState().isSource()) ||
               blockState.is(Blocks.MAGMA_BLOCK) ||
               (blockState.getBlock() instanceof FireBlock) ||
               (blockState.getBlock() instanceof CampfireBlock && blockState.getValue(CampfireBlock.LIT));
    }
    
    private static ItemStack purifyWaterItem(ItemStack dirtyStack) {
        if (dirtyStack.is(ItemInit.DIRTY_WATER_BOWL.get())) {
            return new ItemStack(ItemInit.PURIFIED_WATER_BOWL.get(), dirtyStack.getCount());
        } else if (dirtyStack.is(ItemInit.DIRTY_WATER_BOTTLE.get())) {
            ItemStack waterBottle = new ItemStack(Items.POTION, dirtyStack.getCount());
            waterBottle.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER));
            return waterBottle;
        } else if (dirtyStack.is(ItemInit.LEATHER_KETTLE.get())) {
            LeatherKettleItem.setWaterPurity(dirtyStack, WaterPurity.PURIFIED);
            return dirtyStack;
        }
        return null;
    }
}
