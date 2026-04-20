package com.pomelo.ynh.foundation.gui;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import com.pomelo.ynh.foundation.network.ConfigClientCache;
import com.pomelo.ynh.foundation.network.ConfigProfileActionPacket;
import com.pomelo.ynh.foundation.network.HydrationClientCache;
import com.pomelo.ynh.foundation.network.UpdateHydrationEntryPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

public class HydrationConfigScreen extends Screen {
    private static final int ENTRY_HEIGHT = 22;
    private static final int MARGIN = 10;
    private static final int SCROLLBAR_WIDTH = 8;
    
    private int scrollOffset = 0;
    private int maxVisibleEntries = 10;
    private List<HydrationEntry> entries = new ArrayList<>();
    private EditBox itemIdBox;
    private EditBox thirstBox;
    private EditBox quenchedBox;
    private EditBox durationBox;
    private Button backButton;
    private Button saveButton;
    private Button dirtyButton;
    private Button enabledButton;
    private Button addButton;
    private boolean isDirty = false;
    private boolean isEnabled = true;
    private boolean isDraggingScrollbar = false;
    private int listStartY;
    private int listHeight;
    private String copiedItemId = null;
    private long copyTime = 0;
    private String profileName;
    
    public HydrationConfigScreen() {
        this(null);
    }
    
    public HydrationConfigScreen(String profileName) {
        super(Component.translatable("gui.you_need_hydration.config_title"));
        this.profileName = profileName;
    }
    
    @Override
    protected void init() {
        super.init();
        
        entries = new ArrayList<>(HydrationClientCache.getEntries());
        
        int panelWidth = Math.min(this.width - MARGIN * 2, 400);
        int left = (this.width - panelWidth) / 2;
        int startY = 40;
        
        listStartY = startY + 60;
        maxVisibleEntries = Math.max(5, (this.height - listStartY - 40) / ENTRY_HEIGHT);
        listHeight = maxVisibleEntries * ENTRY_HEIGHT;
        
        backButton = Button.builder(
            Component.translatable("gui.you_need_hydration.back"),
            btn -> {
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new com.pomelo.ynh.foundation.network.OpenHydrationConfigPacket()
                );
                Minecraft.getInstance().setScreen(new ConfigSelectionScreen());
            }
        ).bounds(left, startY, 60, 18).build();
        this.addRenderableWidget(backButton);
        
        saveButton = Button.builder(
            Component.translatable("gui.you_need_hydration.save"),
            btn -> saveCurrentProfile()
        ).bounds(left + 65, startY, 60, 18).build();
        this.addRenderableWidget(saveButton);
        
        int fieldWidth = panelWidth - 220;
        itemIdBox = new EditBox(this.font, left, startY + 25, fieldWidth, 18, Component.literal("Item ID"));
        itemIdBox.setHint(Component.literal("modid:item_id"));
        this.addRenderableWidget(itemIdBox);
        
        int boxLeft = left + fieldWidth + 5;
        thirstBox = new EditBox(this.font, boxLeft, startY + 25, 35, 18, Component.literal("Thirst"));
        thirstBox.setValue("5");
        this.addRenderableWidget(thirstBox);
        
        quenchedBox = new EditBox(this.font, boxLeft + 40, startY + 25, 35, 18, Component.literal("Quenched"));
        quenchedBox.setValue("3");
        this.addRenderableWidget(quenchedBox);
        
        durationBox = new EditBox(this.font, boxLeft + 80, startY + 25, 35, 18, Component.literal("Duration"));
        durationBox.setValue(String.valueOf(HydrationEntry.DEFAULT_EFFECT_DURATION));
        this.addRenderableWidget(durationBox);
        
        dirtyButton = Button.builder(
            Component.literal(isDirty ? "§cDirty" : "§aClean"),
            btn -> {
                isDirty = !isDirty;
                dirtyButton.setMessage(Component.literal(isDirty ? "§cDirty" : "§aClean"));
            }
        ).bounds(boxLeft + 120, startY + 25, 45, 18).build();
        this.addRenderableWidget(dirtyButton);
        
        enabledButton = Button.builder(
            Component.literal(isEnabled ? "§aON" : "§cOFF"),
            btn -> {
                isEnabled = !isEnabled;
                enabledButton.setMessage(Component.literal(isEnabled ? "§aON" : "§cOFF"));
            }
        ).bounds(boxLeft + 170, startY + 25, 35, 18).build();
        this.addRenderableWidget(enabledButton);
        
        addButton = Button.builder(
            Component.literal("§a+"),
            btn -> addEntry()
        ).bounds(boxLeft + 210, startY + 25, 18, 18).build();
        this.addRenderableWidget(addButton);
        
        rebuildEntryButtons(listStartY);
    }
    
    private void rebuildEntryButtons(int startY) {
        List<net.minecraft.client.gui.components.AbstractWidget> toRemove = new ArrayList<>();
        for (var child : this.children()) {
            if (child instanceof Button btn) {
                if (btn != backButton && btn != saveButton && btn != dirtyButton && btn != enabledButton && btn != addButton) {
                    toRemove.add(btn);
                }
            }
        }
        for (var widget : toRemove) {
            this.removeWidget(widget);
        }
        
        int panelWidth = Math.min(this.width - MARGIN * 2, 400);
        int left = (this.width - panelWidth) / 2;
        
        int visibleCount = Math.min(entries.size() - scrollOffset, maxVisibleEntries);
        for (int i = 0; i < visibleCount; i++) {
            int index = i + scrollOffset;
            if (index >= entries.size()) break;
            
            HydrationEntry entry = entries.get(index);
            int y = startY + i * ENTRY_HEIGHT;
            
            Button copyBtn = Button.builder(
                Component.literal("§b📋"),
                btn -> copyItemId(entry.itemId().toString())
            ).bounds(left + panelWidth - 100, y, 18, 18).build();
            this.addRenderableWidget(copyBtn);
            
            Button toggleBtn = Button.builder(
                Component.literal(entry.enabled() ? "§aON" : "§cOFF"),
                btn -> toggleEntry(entry.itemId())
            ).bounds(left + panelWidth - 60, y, 35, 18).build();
            this.addRenderableWidget(toggleBtn);
            
            Button removeBtn = Button.builder(
                Component.literal("§cX"),
                btn -> removeEntry(entry.itemId())
            ).bounds(left + panelWidth - 20, y, 18, 18).build();
            this.addRenderableWidget(removeBtn);
        }
    }
    
    private void copyItemId(String itemId) {
        Minecraft.getInstance().keyboardHandler.setClipboard(itemId);
        copiedItemId = itemId;
        copyTime = System.currentTimeMillis();
    }
    
    private void addEntry() {
        String itemIdStr = itemIdBox.getValue().trim();
        if (itemIdStr.isEmpty()) return;
        
        try {
            ResourceLocation itemId = ResourceLocation.parse(itemIdStr);
            int thirst = Integer.parseInt(thirstBox.getValue().trim());
            int quenched = Integer.parseInt(quenchedBox.getValue().trim());
            int duration = Integer.parseInt(durationBox.getValue().trim());
            
            UpdateHydrationEntryPacket packet = new UpdateHydrationEntryPacket(
                itemId, thirst, quenched, isDirty, isEnabled, duration, false
            );
            PacketDistributor.sendToServer(packet);
            
            HydrationEntry newEntry = new HydrationEntry(itemId, thirst, quenched, isDirty, isEnabled, duration);
            entries.removeIf(e -> e.itemId().equals(itemId));
            entries.add(newEntry);
            HydrationClientCache.setEntries(entries);
            
            itemIdBox.setValue("");
            thirstBox.setValue("5");
            quenchedBox.setValue("3");
            durationBox.setValue(String.valueOf(HydrationEntry.DEFAULT_EFFECT_DURATION));
            isDirty = false;
            isEnabled = true;
            dirtyButton.setMessage(Component.literal("§aClean"));
            enabledButton.setMessage(Component.literal("§aON"));
            
            rebuildEntryButtons(listStartY);
        } catch (Exception e) {
            YouNeedHydration.LOGGER.error("Failed to add hydration entry", e);
        }
    }
    
    private void removeEntry(ResourceLocation itemId) {
        UpdateHydrationEntryPacket packet = new UpdateHydrationEntryPacket(
            itemId, 0, 0, false, false, 0, true
        );
        PacketDistributor.sendToServer(packet);
        
        entries.removeIf(e -> e.itemId().equals(itemId));
        HydrationClientCache.setEntries(entries);
        
        int maxScroll = Math.max(0, entries.size() - maxVisibleEntries);
        scrollOffset = Math.min(scrollOffset, maxScroll);
        
        rebuildEntryButtons(listStartY);
    }
    
    private void toggleEntry(ResourceLocation itemId) {
        for (int i = 0; i < entries.size(); i++) {
            HydrationEntry entry = entries.get(i);
            if (entry.itemId().equals(itemId)) {
                HydrationEntry newEntry = entry.withEnabled(!entry.enabled());
                UpdateHydrationEntryPacket packet = new UpdateHydrationEntryPacket(
                    newEntry.itemId(),
                    newEntry.thirstRestoration(),
                    newEntry.quenchedRestoration(),
                    newEntry.isDirty(),
                    newEntry.enabled(),
                    newEntry.thirstEffectDuration(),
                    false
                );
                PacketDistributor.sendToServer(packet);
                
                entries.set(i, newEntry);
                HydrationClientCache.setEntries(entries);
                break;
            }
        }
        rebuildEntryButtons(listStartY);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        int maxScroll = Math.max(0, entries.size() - maxVisibleEntries);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) deltaY));
        rebuildEntryButtons(listStartY);
        return true;
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelWidth = Math.min(this.width - MARGIN * 2, 400);
        int left = (this.width - panelWidth) / 2;
        int scrollbarX = left + panelWidth + 4;
        
        if (entries.size() > maxVisibleEntries) {
            int scrollbarHeight = getScrollbarHeight();
            int scrollbarY = getScrollbarY();
            
            if (mouseX >= scrollbarX && mouseX <= scrollbarX + SCROLLBAR_WIDTH &&
                mouseY >= scrollbarY && mouseY <= scrollbarY + scrollbarHeight) {
                isDraggingScrollbar = true;
                return true;
            }
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        isDraggingScrollbar = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (isDraggingScrollbar && entries.size() > maxVisibleEntries) {
            int maxScroll = entries.size() - maxVisibleEntries;
            double scrollableArea = listHeight - getScrollbarHeight();
            
            if (scrollableArea > 0) {
                double scrollRatio = (mouseY - listStartY) / scrollableArea;
                scrollOffset = Math.max(0, Math.min(maxScroll, (int) (scrollRatio * maxScroll)));
                rebuildEntryButtons(listStartY);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }
    
    private int getScrollbarHeight() {
        if (entries.size() <= maxVisibleEntries) {
            return listHeight;
        }
        return Math.max(20, (int) ((double) maxVisibleEntries / entries.size() * listHeight));
    }
    
    private int getScrollbarY() {
        if (entries.size() <= maxVisibleEntries) {
            return listStartY;
        }
        int maxScroll = entries.size() - maxVisibleEntries;
        double scrollRatio = (double) scrollOffset / maxScroll;
        int scrollbarHeight = getScrollbarHeight();
        return (int) (listStartY + scrollRatio * (listHeight - scrollbarHeight));
    }
    
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        
        int panelWidth = Math.min(this.width - MARGIN * 2, 400);
        int left = (this.width - panelWidth) / 2;
        
        String displayName = profileName != null ? profileName : ConfigClientCache.getActiveProfileName();
        if (displayName != null) {
            graphics.drawCenteredString(this.font, 
                Component.translatable("gui.you_need_hydration.config_title_with_profile", displayName), 
                this.width / 2, 15, 0x55FF55);
        } else {
            graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        }
        
        graphics.drawString(this.font, "Item ID", left, 53, 0xAAAAAA);
        
        int visibleCount = Math.min(entries.size() - scrollOffset, maxVisibleEntries);
        
        for (int i = 0; i < visibleCount; i++) {
            int index = i + scrollOffset;
            if (index >= entries.size()) break;
            
            HydrationEntry entry = entries.get(index);
            int y = listStartY + i * ENTRY_HEIGHT;
            
            graphics.fill(left, y, left + panelWidth, y + 18, 0x80000000);
            
            String itemId = entry.itemId().toString();
            int maxLen = (panelWidth - 100) / 6;
            if (itemId.length() > maxLen) {
                itemId = itemId.substring(0, maxLen - 2) + "...";
            }
            graphics.drawString(this.font, itemId, left + 5, y + 5, 0xFFFFFF);
            
            String stats = String.format("T:%d Q:%d D:%ds %s", 
                entry.thirstRestoration(), 
                entry.quenchedRestoration(),
                entry.thirstEffectDuration(),
                entry.isDirty() ? "§cDirty" : "§aClean"
            );
            graphics.drawString(this.font, stats, left + panelWidth - 200, y + 5, 0xFFFFFF);
        }
        
        if (entries.size() > maxVisibleEntries) {
            int scrollbarX = left + panelWidth + 4;
            int scrollbarHeight = getScrollbarHeight();
            int scrollbarY = getScrollbarY();
            
            graphics.fill(scrollbarX, listStartY, scrollbarX + SCROLLBAR_WIDTH, listStartY + listHeight, 0x40404040);
            
            int scrollbarColor = isDraggingScrollbar ? 0xFFAAAAAA : 0xFF808080;
            graphics.fill(scrollbarX, scrollbarY, scrollbarX + SCROLLBAR_WIDTH, scrollbarY + scrollbarHeight, scrollbarColor);
            
            String scrollInfo = String.format("%d/%d", scrollOffset + 1, entries.size() - maxVisibleEntries + 1);
            graphics.drawCenteredString(this.font, scrollInfo, this.width / 2, this.height - 15, 0xAAAAAA);
        }
        
        if (copiedItemId != null && System.currentTimeMillis() - copyTime < 2000) {
            graphics.drawCenteredString(this.font, "§aCopied: " + copiedItemId, this.width / 2, this.height - 30, 0x55FF55);
        }
    }
    
    private void saveCurrentProfile() {
        String activeProfile = profileName != null ? profileName : ConfigClientCache.getActiveProfileName();
        if (activeProfile == null) {
            return;
        }
        
        ConfigProfileActionPacket packet = new ConfigProfileActionPacket(
            ConfigProfileActionPacket.Action.SAVE_CURRENT, activeProfile, null
        );
        PacketDistributor.sendToServer(packet);
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
