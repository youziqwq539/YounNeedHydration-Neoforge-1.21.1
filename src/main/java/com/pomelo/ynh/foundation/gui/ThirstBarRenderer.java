package com.pomelo.ynh.foundation.gui;

import com.pomelo.ynh.content.registry.EffectInit;
import com.pomelo.ynh.foundation.capability.ModCapabilities;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public class ThirstBarRenderer implements LayeredDraw.Layer {
    private static final ResourceLocation THIRST_ICONS = 
        ResourceLocation.fromNamespaceAndPath("you_need_hydration", "textures/gui/thirst_icons.png");
    
    private static final ResourceLocation THIRSTY_ICONS = 
        ResourceLocation.fromNamespaceAndPath("you_need_hydration", "textures/gui/thirsty_icons.png");
    
    private static final int ICON_SIZE = 9;
    private static final int ICON_SPACING = 8;
    private static final int ICON_COUNT = 10;
    private static final int TEXTURE_WIDTH = 25;
    private static final int TEXTURE_HEIGHT = 9;
    
    private static final int X_OFFSET = 91;
    private static final int Y_OFFSET = 49;
    
    private static final RandomSource random = RandomSource.create();
    
    public static void registerThirstOverlay(RegisterGuiLayersEvent event) {
        event.registerBelow(
            VanillaGuiLayers.FOOD_LEVEL, 
            ResourceLocation.fromNamespaceAndPath("you_need_hydration", "thirst_bar"), 
            new ThirstBarRenderer()
        );
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        Player player = minecraft.player;
        
        if (player == null || minecraft.options.hideGui || player.getAbilities().invulnerable) {
            return;
        }
        
        var thirst = ModCapabilities.getThirst(player);
        if (thirst == null) {
            return;
        }
        
        boolean hasThirstEffect = player.hasEffect(EffectInit.THIRST);
        ResourceLocation currentIcons = hasThirstEffect ? THIRSTY_ICONS : THIRST_ICONS;
        
        int thirstLevel = thirst.getThirst();
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        
        int left = screenWidth / 2 + X_OFFSET;
        int top = screenHeight - Y_OFFSET;
        
        for (int i = 0; i < ICON_COUNT; ++i) {
            int idx = i * 2 + 1;
            int x = left - i * ICON_SPACING - ICON_SIZE;
            int y = top;
            
            if (thirst.getQuenched() <= 0.0F && player.tickCount % (thirstLevel * 3 + 1) == 0) {
                y = top + (random.nextInt(3) - 1);
            }
            
            guiGraphics.blit(currentIcons, x, y, 0, 0, ICON_SIZE, ICON_SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT);
            
            if (idx < thirstLevel) {
                guiGraphics.blit(currentIcons, x, y, 16, 0, ICON_SIZE, ICON_SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT);
            } else if (idx == thirstLevel) {
                guiGraphics.blit(currentIcons, x, y, 8, 0, ICON_SIZE, ICON_SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT);
            }
        }
    }
}