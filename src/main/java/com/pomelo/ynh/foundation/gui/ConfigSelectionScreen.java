package com.pomelo.ynh.foundation.gui;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.network.ConfigClientCache;
import com.pomelo.ynh.foundation.network.ConfigProfileActionPacket;
import com.pomelo.ynh.foundation.network.ConfigProfileListPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ConfigSelectionScreen extends Screen {
    private static final int ENTRY_HEIGHT = 28;
    private static final int MARGIN = 10;
    private static final int SCROLLBAR_WIDTH = 8;
    
    private int scrollOffset = 0;
    private int maxVisibleEntries = 8;
    private boolean isDraggingScrollbar = false;
    private int listStartY;
    private int listHeight;
    
    private EditBox newProfileBox;
    private Button createButton;
    private Button openFolderButton;
    private Button importDatapackButton;
    
    private String selectedProfile = null;
    private long exportTime = 0;
    private String message = null;
    private long messageTime = 0;
    private int messageColor = 0xFFFFFF;
    
    public ConfigSelectionScreen() {
        super(Component.translatable("gui.you_need_hydration.config_selection_title"));
    }
    
    @Override
    protected void init() {
        super.init();
        
        int panelWidth = Math.min(this.width - MARGIN * 2, 450);
        int left = (this.width - panelWidth) / 2;
        int startY = 40;
        
        listStartY = startY + 80;
        maxVisibleEntries = Math.max(4, (this.height - listStartY - 60) / ENTRY_HEIGHT);
        listHeight = maxVisibleEntries * ENTRY_HEIGHT;
        
        newProfileBox = new EditBox(this.font, left, startY, panelWidth - 280, 18, Component.literal("New Profile Name"));
        newProfileBox.setHint(Component.translatable("gui.you_need_hydration.new_profile_hint"));
        this.addRenderableWidget(newProfileBox);
        
        createButton = Button.builder(
            Component.translatable("gui.you_need_hydration.create_profile"),
            btn -> createProfile()
        ).bounds(left + panelWidth - 270, startY, 60, 18).build();
        this.addRenderableWidget(createButton);
        
        openFolderButton = Button.builder(
            Component.translatable("gui.you_need_hydration.open_folder"),
            btn -> openConfigFolder()
        ).bounds(left + panelWidth - 200, startY, 60, 18).build();
        this.addRenderableWidget(openFolderButton);
        
        importDatapackButton = Button.builder(
            Component.translatable("gui.you_need_hydration.import_datapack"),
            btn -> openImportScreen()
        ).bounds(left + panelWidth - 130, startY, 60, 18).build();
        this.addRenderableWidget(importDatapackButton);
        
        rebuildEntryButtons(listStartY);
    }
    
    private void openConfigFolder() {
        ConfigProfileActionPacket packet = new ConfigProfileActionPacket(
            ConfigProfileActionPacket.Action.OPEN_FOLDER, null, null
        );
        PacketDistributor.sendToServer(packet);
    }
    
    private void openImportScreen() {
        Minecraft.getInstance().setScreen(new DatapackImportScreen(this));
    }
    
    public void refreshList() {
        scrollOffset = 0;
        rebuildEntryButtons(listStartY);
    }
    
    private void createProfile() {
        String name = newProfileBox.getValue().trim();
        if (name.isEmpty()) {
            message = "§c请输入配置名称";
            messageTime = System.currentTimeMillis();
            messageColor = 0xFF5555;
            return;
        }
        
        if (ConfigClientCache.getProfileNames().contains(name)) {
            message = "§c配置名称已存在";
            messageTime = System.currentTimeMillis();
            messageColor = 0xFF5555;
            return;
        }
        
        ConfigProfileActionPacket packet = new ConfigProfileActionPacket(
            ConfigProfileActionPacket.Action.CREATE, name, null
        );
        PacketDistributor.sendToServer(packet);
        newProfileBox.setValue("");
        message = "§a配置创建成功";
        messageTime = System.currentTimeMillis();
        messageColor = 0x55FF55;
    }
    
    private void loadProfile(String name) {
        ConfigProfileActionPacket packet = new ConfigProfileActionPacket(
            ConfigProfileActionPacket.Action.LOAD, name, null
        );
        PacketDistributor.sendToServer(packet);
        
        selectedProfile = name;
    }
    
    private void deleteProfile(String name) {
        ConfigProfileActionPacket packet = new ConfigProfileActionPacket(
            ConfigProfileActionPacket.Action.DELETE, name, null
        );
        PacketDistributor.sendToServer(packet);
        
        if (name.equals(selectedProfile)) {
            selectedProfile = null;
        }
    }
    
    private void exportProfile(String name) {
        ConfigProfileActionPacket packet = new ConfigProfileActionPacket(
            ConfigProfileActionPacket.Action.EXPORT_DATAPACK, name, null
        );
        PacketDistributor.sendToServer(packet);
        exportTime = System.currentTimeMillis();
    }
    
    private void rebuildEntryButtons(int startY) {
        List<net.minecraft.client.gui.components.AbstractWidget> toRemove = new ArrayList<>();
        for (var child : this.children()) {
            if (child instanceof Button btn) {
                if (btn != createButton && btn != openFolderButton && btn != importDatapackButton) {
                    toRemove.add(btn);
                }
            }
        }
        for (var widget : toRemove) {
            this.removeWidget(widget);
        }
        
        int panelWidth = Math.min(this.width - MARGIN * 2, 450);
        int left = (this.width - panelWidth) / 2;
        
        List<ConfigProfileListPacket.ProfileInfo> profiles = ConfigClientCache.getProfiles();
        
        int visibleCount = Math.min(profiles.size() - scrollOffset, maxVisibleEntries);
        for (int i = 0; i < visibleCount; i++) {
            int index = i + scrollOffset;
            if (index >= profiles.size()) break;
            
            ConfigProfileListPacket.ProfileInfo profile = profiles.get(index);
            int y = startY + i * ENTRY_HEIGHT;
            
            Button exportBtn = Button.builder(
                Component.translatable("gui.you_need_hydration.export_datapack"),
                btn -> exportProfile(profile.name())
            ).bounds(left + panelWidth - 115, y, 40, 22).build();
            this.addRenderableWidget(exportBtn);
            
            Button deleteBtn = Button.builder(
                Component.literal("§c删除"),
                btn -> deleteProfile(profile.name())
            ).bounds(left + panelWidth - 70, y, 40, 22).build();
            this.addRenderableWidget(deleteBtn);
            
            Button editBtn = Button.builder(
                Component.literal("§e编辑"),
                btn -> {
                    loadProfile(profile.name());
                }
            ).bounds(left + panelWidth - 25, y, 25, 22).build();
            this.addRenderableWidget(editBtn);
        }
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        int maxScroll = Math.max(0, ConfigClientCache.getProfiles().size() - maxVisibleEntries);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) deltaY));
        rebuildEntryButtons(listStartY);
        return true;
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelWidth = Math.min(this.width - MARGIN * 2, 450);
        int left = (this.width - panelWidth) / 2;
        int scrollbarX = left + panelWidth + 4;
        
        if (ConfigClientCache.getProfiles().size() > maxVisibleEntries) {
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
        if (isDraggingScrollbar && ConfigClientCache.getProfiles().size() > maxVisibleEntries) {
            int maxScroll = ConfigClientCache.getProfiles().size() - maxVisibleEntries;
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
        int total = ConfigClientCache.getProfiles().size();
        if (total <= maxVisibleEntries) {
            return listHeight;
        }
        return Math.max(20, (int) ((double) maxVisibleEntries / total * listHeight));
    }
    
    private int getScrollbarY() {
        int total = ConfigClientCache.getProfiles().size();
        if (total <= maxVisibleEntries) {
            return listStartY;
        }
        int maxScroll = total - maxVisibleEntries;
        double scrollRatio = (double) scrollOffset / maxScroll;
        int scrollbarHeight = getScrollbarHeight();
        return (int) (listStartY + scrollRatio * (listHeight - scrollbarHeight));
    }
    
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        
        int panelWidth = Math.min(this.width - MARGIN * 2, 450);
        int left = (this.width - panelWidth) / 2;
        
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        
        String activeProfile = ConfigClientCache.getActiveProfileName();
        if (activeProfile != null) {
            graphics.drawString(this.font, 
                Component.translatable("gui.you_need_hydration.active_profile", activeProfile), 
                left, 28, 0x55FF55);
        }
        
        List<ConfigProfileListPacket.ProfileInfo> profiles = ConfigClientCache.getProfiles();
        
        int visibleCount = Math.min(profiles.size() - scrollOffset, maxVisibleEntries);
        
        for (int i = 0; i < visibleCount; i++) {
            int index = i + scrollOffset;
            if (index >= profiles.size()) break;
            
            ConfigProfileListPacket.ProfileInfo profile = profiles.get(index);
            int y = listStartY + i * ENTRY_HEIGHT;
            
            boolean isActive = profile.name().equals(activeProfile);
            int bgColor = isActive ? 0x80005500 : 0x80000000;
            graphics.fill(left + 28, y, left + panelWidth - 135, y + 22, bgColor);
            
            graphics.drawString(this.font, profile.name(), left + 33, y + 3, isActive ? 0x55FF55 : 0xFFFFFF);
            
            String info = String.format("§7条目: %d", profile.entryCount());
            graphics.drawString(this.font, info, left + 33, y + 13, 0xAAAAAA);
            
            if (profile.modifiedAt() > 0) {
                String dateStr = new SimpleDateFormat("MM-dd HH:mm").format(new Date(profile.modifiedAt()));
                graphics.drawString(this.font, "§8" + dateStr, left + panelWidth - 180, y + 7, 0x888888);
            }
        }
        
        if (profiles.size() > maxVisibleEntries) {
            int scrollbarX = left + panelWidth + 4;
            int scrollbarHeight = getScrollbarHeight();
            int scrollbarY = getScrollbarY();
            
            graphics.fill(scrollbarX, listStartY, scrollbarX + SCROLLBAR_WIDTH, listStartY + listHeight, 0x40404040);
            
            int scrollbarColor = isDraggingScrollbar ? 0xFFAAAAAA : 0xFF808080;
            graphics.fill(scrollbarX, scrollbarY, scrollbarX + SCROLLBAR_WIDTH, scrollbarY + scrollbarHeight, scrollbarColor);
        }
        
        if (exportTime > 0 && System.currentTimeMillis() - exportTime < 3000) {
            graphics.drawCenteredString(this.font, "§a数据包已导出!", this.width / 2, this.height - 25, 0x55FF55);
        }
        
        if (message != null && System.currentTimeMillis() - messageTime < 3000) {
            graphics.drawCenteredString(this.font, message, this.width / 2, this.height - 40, messageColor);
        }
        
        if (profiles.isEmpty()) {
            graphics.drawCenteredString(this.font, "§7暂无配置，请创建新配置", this.width / 2, listStartY + 40, 0xAAAAAA);
        }
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
