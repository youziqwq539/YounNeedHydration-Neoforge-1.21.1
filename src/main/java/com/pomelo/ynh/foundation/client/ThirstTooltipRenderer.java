package com.pomelo.ynh.foundation.client;

import com.pomelo.ynh.content.purity.WaterPurity;
import com.pomelo.ynh.content.registry.ItemInit;
import com.pomelo.ynh.foundation.item.KettleData;
import com.pomelo.ynh.foundation.item.LeatherKettleItem;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;

public class ThirstTooltipRenderer {
    
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ThirstTooltip.class, ThirstClientTooltip::new);
    }
    
    public record ThirstTooltip(int thirstValue, int quenchedValue, boolean isDirty) implements TooltipComponent {}
    
    public static class ThirstClientTooltip implements ClientTooltipComponent {
        private static final ResourceLocation THIRST_ICONS = 
            ResourceLocation.fromNamespaceAndPath("you_need_hydration", "textures/gui/thirst_icons.png");
        private static final ResourceLocation THIRSTY_ICONS = 
            ResourceLocation.fromNamespaceAndPath("you_need_hydration", "textures/gui/thirsty_icons.png");
        private static final ResourceLocation QUENCHED_ICONS = 
            ResourceLocation.fromNamespaceAndPath("you_need_hydration", "textures/gui/quenched_icons.png");
        private static final int ICON_SIZE = 9;
        
        private final int thirstValue;
        private final int quenchedValue;
        private final boolean isDirty;
        
        public ThirstClientTooltip(ThirstTooltip tooltip) {
            this.thirstValue = tooltip.thirstValue();
            this.quenchedValue = tooltip.quenchedValue();
            this.isDirty = tooltip.isDirty();
        }
        
        @Override
        public int getHeight() {
            int height = 12;
            if (quenchedValue > 0) {
                height += 10;
            }
            return height;
        }
        
        @Override
        public int getWidth(Font font) {
            int thirstIcons = (thirstValue + 1) / 2;
            int quenchedIcons = (quenchedValue + 1) / 2;
            int width = Math.max(thirstIcons, quenchedIcons) * 6;
            if (isDirty) {
                width += 10;
            }
            return width;
        }
        
        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
            ResourceLocation thirstTexture = isDirty ? THIRSTY_ICONS : THIRST_ICONS;
            
            renderIcons(guiGraphics, x, y, thirstValue, thirstTexture);
            
            if (quenchedValue > 0) {
                renderIcons(guiGraphics, x, y + 10, quenchedValue, QUENCHED_ICONS);
            }
            
            if (isDirty) {
                int thirstCount = (thirstValue + 1) / 2;
                int quenchedCount = (quenchedValue + 1) / 2;
                int dirtyX = x + Math.max(thirstCount, quenchedCount) * 6 + 2;
                guiGraphics.blit(THIRSTY_ICONS, dirtyX, y, 0, 0, ICON_SIZE, ICON_SIZE, 25, 9);
            }
        }
        
        private void renderIcons(GuiGraphics guiGraphics, int x, int y, int value, ResourceLocation texture) {
            int fullIcons = value / 2;
            boolean hasHalf = value % 2 == 1;
            
            for (int i = 0; i < fullIcons; i++) {
                guiGraphics.blit(texture, x + i * 6, y, 16, 0, ICON_SIZE, ICON_SIZE, 25, 9);
            }
            
            if (hasHalf) {
                guiGraphics.blit(texture, x + fullIcons * 6, y, 8, 0, ICON_SIZE, ICON_SIZE, 25, 9);
            }
        }
    }
    
    public static int getThirstRestore(ItemStack stack) {
        if (stack.is(ItemInit.DIRTY_WATER_BOWL.get())) {
            return WaterPurity.DIRTY.getThirstRestoration();
        }
        if (stack.is(ItemInit.PURIFIED_WATER_BOWL.get())) {
            return WaterPurity.PURIFIED.getThirstRestoration();
        }
        if (stack.is(ItemInit.DIRTY_WATER_BOTTLE.get())) {
            return WaterPurity.DIRTY.getThirstRestoration();
        }
        if (stack.is(ItemInit.PURIFIED_WATER_BOTTLE.get())) {
            return WaterPurity.PURIFIED.getThirstRestoration();
        }
        if (stack.is(ItemInit.LEATHER_KETTLE.get())) {
            KettleData data = LeatherKettleItem.getData(stack);
            if (data.drinksLeft() > 0) {
                return data.purity() == WaterPurity.PURIFIED ? 6 : 2;
            }
        }
        return 0;
    }
}
