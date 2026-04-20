package com.pomelo.ynh.foundation.item;

import com.pomelo.ynh.content.purity.WaterPurity;
import com.pomelo.ynh.content.registry.DataComponentInit;
import com.pomelo.ynh.content.registry.EffectInit;
import com.pomelo.ynh.foundation.capability.ModCapabilities;
import com.pomelo.ynh.foundation.client.ThirstTooltipRenderer;
import com.pomelo.ynh.foundation.network.ThirstSyncPacket;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.Optional;

public class LeatherKettleItem extends Item {
    private static final int THIRST_RESTORE_DIRTY = 2;
    private static final int QUENCHED_RESTORE_DIRTY = 1;
    private static final int THIRST_RESTORE_PURIFIED = 6;
    private static final int QUENCHED_RESTORE_PURIFIED = 5;
    
    public LeatherKettleItem(Properties properties) {
        super(properties.stacksTo(1));
    }
    
    public static KettleData getData(ItemStack stack) {
        KettleData data = stack.get(DataComponentInit.KETTLE_DATA.get());
        return data != null ? data : KettleData.empty();
    }
    
    public static void setData(ItemStack stack, KettleData data) {
        stack.set(DataComponentInit.KETTLE_DATA.get(), data);
    }
    
    public static int getDrinksLeft(ItemStack stack) {
        return getData(stack).drinksLeft();
    }
    
    public static void setDrinksLeft(ItemStack stack, int drinks) {
        setData(stack, getData(stack).withDrinksLeft(drinks));
    }
    
    public static WaterPurity getWaterPurity(ItemStack stack) {
        return getData(stack).purity();
    }
    
    public static void setWaterPurity(ItemStack stack, WaterPurity purity) {
        setData(stack, getData(stack).withPurity(purity));
    }
    
    public static boolean isEmpty(ItemStack stack) {
        return getData(stack).isEmpty();
    }
    
    public static boolean isFull(ItemStack stack) {
        return getData(stack).isFull();
    }
    
    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        KettleData data = getData(stack);
        if (data.drinksLeft() > 0) {
            boolean isPurified = data.purity() == WaterPurity.PURIFIED;
            int thirstValue = isPurified ? THIRST_RESTORE_PURIFIED : THIRST_RESTORE_DIRTY;
            int quenchedValue = isPurified ? QUENCHED_RESTORE_PURIFIED : QUENCHED_RESTORE_DIRTY;
            return Optional.of(new ThirstTooltipRenderer.ThirstTooltip(
                thirstValue,
                quenchedValue,
                !isPurified
            ));
        }
        return Optional.empty();
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        
        KettleData data = getData(stack);
        int drinksLeft = data.drinksLeft();
        WaterPurity purity = data.purity();
        
        if (drinksLeft > 0) {
            tooltipComponents.add(Component.translatable("tooltip.you_need_hydration.kettle_drinks", drinksLeft, KettleData.MAX_DRINKS));
            
            if (purity == WaterPurity.DIRTY) {
                tooltipComponents.add(Component.translatable("tooltip.you_need_hydration.water_dirty"));
            } else {
                tooltipComponents.add(Component.translatable("tooltip.you_need_hydration.water_purified"));
            }
        } else {
            tooltipComponents.add(Component.translatable("tooltip.you_need_hydration.kettle_empty"));
        }
    }
    
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        Player player = livingEntity instanceof Player ? (Player) livingEntity : null;
        
        if (!level.isClientSide && player != null) {
            var thirst = ModCapabilities.getThirst(player);
            if (thirst != null) {
                KettleData data = getData(stack);
                WaterPurity purity = data.purity();
                int thirstRestore = purity == WaterPurity.PURIFIED ? THIRST_RESTORE_PURIFIED : THIRST_RESTORE_DIRTY;
                int quenchedRestore = purity == WaterPurity.PURIFIED ? QUENCHED_RESTORE_PURIFIED : QUENCHED_RESTORE_DIRTY;
                
                thirst.drink(thirstRestore, quenchedRestore);
                
                if (purity == WaterPurity.DIRTY) {
                    player.addEffect(new MobEffectInstance(EffectInit.THIRST, 600, 0, false, true));
                }
                
                player.awardStat(Stats.ITEM_USED.get(this));
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
                    ThirstSyncPacket.sendToClient(serverPlayer);
                }
            }
            
            setDrinksLeft(stack, getDrinksLeft(stack) - 1);
        }
        
        return stack;
    }
    
    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }
    
    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        
        HitResult hitResult = player.pick(5.0, 0.0F, true);
        
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult) hitResult).getBlockPos();
            BlockState blockState = level.getBlockState(blockPos);
            
            if (isWaterSource(level, blockPos, blockState)) {
                if (!level.isClientSide) {
                    setData(stack, KettleData.fullDirty());
                    level.playSound(null, player.getX(), player.getY(), player.getZ(), 
                        SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
        }
        
        if (isEmpty(stack)) {
            return InteractionResultHolder.fail(stack);
        }
        
        var thirst = ModCapabilities.getThirst(player);
        boolean canDrink = thirst != null && thirst.getThirst() < 20;
        if (!canDrink && !player.canEat(false)) {
            return InteractionResultHolder.fail(stack);
        }
        
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
    
    private boolean isWaterSource(Level level, BlockPos pos, BlockState state) {
        if (state.getFluidState().isSource() && state.getFluidState().getType().isSame(Fluids.WATER)) {
            return true;
        }
        return false;
    }
    
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }
    
    @Override
    public int getBarWidth(ItemStack stack) {
        int drinksLeft = getDrinksLeft(stack);
        return Math.round((float) drinksLeft / KettleData.MAX_DRINKS * 13.0F);
    }
    
    @Override
    public int getBarColor(ItemStack stack) {
        int drinksLeft = getDrinksLeft(stack);
        if (drinksLeft <= 1) {
            return 0xFF5555;
        } else if (drinksLeft <= 2) {
            return 0xFFAA00;
        }
        return 0x55FFFF;
    }
}
