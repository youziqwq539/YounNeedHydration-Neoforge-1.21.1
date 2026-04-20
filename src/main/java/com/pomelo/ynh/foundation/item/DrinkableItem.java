package com.pomelo.ynh.foundation.item;

import com.pomelo.ynh.content.purity.WaterPurity;
import com.pomelo.ynh.content.registry.EffectInit;
import com.pomelo.ynh.foundation.capability.ModCapabilities;
import com.pomelo.ynh.foundation.client.ThirstTooltipRenderer;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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

import java.util.Optional;

public class DrinkableItem extends Item {
    private final Item container;
    private final WaterPurity waterPurity;
    
    public DrinkableItem(Properties properties, Item container, WaterPurity waterPurity) {
        super(properties);
        this.container = container;
        this.waterPurity = waterPurity;
    }
    
    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new ThirstTooltipRenderer.ThirstTooltip(
            waterPurity.getThirstRestoration(),
            waterPurity.getQuenchedRestoration(),
            waterPurity == WaterPurity.DIRTY
        ));
    }
    
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        Player player = livingEntity instanceof Player ? (Player) livingEntity : null;
        
        if (!level.isClientSide && player != null) {
            var thirst = ModCapabilities.getThirst(player);
            if (thirst != null) {
                int thirstRestored = waterPurity.getThirstRestoration();
                int quenchedValue = waterPurity.getQuenchedRestoration();
                
                thirst.drink(thirstRestored, quenchedValue);
                
                if (waterPurity == WaterPurity.DIRTY) {
                    player.addEffect(new MobEffectInstance(EffectInit.THIRST, 600, 0, false, true));
                }
                
                player.awardStat(Stats.ITEM_USED.get(this));
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
                    com.pomelo.ynh.foundation.network.ThirstSyncPacket.sendToClient(serverPlayer);
                }
            }
        }
        
        if (player != null && container != null && !player.getAbilities().instabuild) {
            ItemStack containerStack = new ItemStack(container);
            if (stack.getCount() == 1) {
                return containerStack;
            } else {
                if (!player.getInventory().add(containerStack)) {
                    player.drop(containerStack, false);
                }
                stack.shrink(1);
                return stack;
            }
        }
        
        return super.finishUsingItem(stack, level, livingEntity);
    }
    
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }
    
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }
    
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        var thirst = ModCapabilities.getThirst(player);
        boolean canDrink = thirst != null && thirst.getThirst() < 20;
        if (canDrink || player.canEat(false)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(itemstack);
        } else {
            return InteractionResultHolder.fail(itemstack);
        }
    }
    
    public WaterPurity getWaterPurity() {
        return waterPurity;
    }
}