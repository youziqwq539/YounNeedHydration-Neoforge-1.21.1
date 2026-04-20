package com.pomelo.ynh.foundation.client;

import com.pomelo.ynh.YouNeedHydration;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;

public class HydrationTooltipHandler {
    
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(HydrationTooltip.class, HydrationClientTooltip::new);
    }
    
    public record HydrationTooltip(int thirstValue, int quenchedValue, boolean isDirty) implements TooltipComponent {}
    
    public static class HydrationClientTooltip implements ClientTooltipComponent {
        private static final ResourceLocation THIRST_ICONS = 
            ResourceLocation.fromNamespaceAndPath("you_need_hydration", "textures/gui/thirst_icons.png");
        private static final ResourceLocation THIRSTY_ICONS = 
            ResourceLocation.fromNamespaceAndPath("you_need_hydration", "textures/gui/thirsty_icons.png");
        private static final ResourceLocation QUENCHED_ICONS = 
            ResourceLocation.fromNamespaceAndPath("you_need_hydration", "textures/gui/quenched_icons.png");
        
        private static final int ICON_SIZE = 9;
        
        private static final int THIRST_FULL_U = 16;
        private static final int THIRST_HALF_U = 8;
        private static final int THIRST_V = 0;
        
        private static final int QUENCHED_FULL_U = 16;
        private static final int QUENCHED_HALF_U = 8;
        private static final int QUENCHED_V = 0;
        
        private static final int DIRTY_U = 0;
        private static final int DIRTY_V = 0;
        
        private final int thirstValue;
        private final int quenchedValue;
        private final boolean isDirty;
        
        public HydrationClientTooltip(HydrationTooltip tooltip) {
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
            return Math.max(thirstIcons, quenchedIcons) * 6 + (isDirty ? 10 : 0);
        }
        
        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
            ResourceLocation thirstTexture = isDirty ? THIRSTY_ICONS : THIRST_ICONS;
            renderThirstIcons(x, y, guiGraphics, thirstTexture);
            if (quenchedValue > 0) {
                renderQuenchedIcons(x, y + 10, guiGraphics);
            }
            if (isDirty) {
                renderDirtyIcon(x, y, guiGraphics);
            }
        }
        
        private void renderThirstIcons(int x, int y, GuiGraphics guiGraphics, ResourceLocation texture) {
            int fullIcons = thirstValue / 2;
            boolean hasHalf = thirstValue % 2 == 1;
            
            for (int i = 0; i < fullIcons; i++) {
                guiGraphics.blit(texture, x + i * 6, y, THIRST_FULL_U, THIRST_V, ICON_SIZE, ICON_SIZE, 25, 9);
            }
            if (hasHalf) {
                guiGraphics.blit(texture, x + fullIcons * 6, y, THIRST_HALF_U, THIRST_V, ICON_SIZE, ICON_SIZE, 25, 9);
            }
        }
        
        private void renderQuenchedIcons(int x, int y, GuiGraphics guiGraphics) {
            int fullIcons = quenchedValue / 2;
            boolean hasHalf = quenchedValue % 2 == 1;
            
            for (int i = 0; i < fullIcons; i++) {
                guiGraphics.blit(QUENCHED_ICONS, x + i * 6, y, QUENCHED_FULL_U, QUENCHED_V, ICON_SIZE, ICON_SIZE, 25, 9);
            }
            if (hasHalf) {
                guiGraphics.blit(QUENCHED_ICONS, x + fullIcons * 6, y, QUENCHED_HALF_U, QUENCHED_V, ICON_SIZE, ICON_SIZE, 25, 9);
            }
        }
        
        private void renderDirtyIcon(int x, int y, GuiGraphics guiGraphics) {
            int thirstCount = (thirstValue + 1) / 2;
            int quenchedCount = (quenchedValue + 1) / 2;
            int dirtyX = x + Math.max(thirstCount, quenchedCount) * 6 + 2;
            guiGraphics.blit(THIRSTY_ICONS, dirtyX, y, DIRTY_U, DIRTY_V, ICON_SIZE, ICON_SIZE, 25, 9);
        }
    }
}
