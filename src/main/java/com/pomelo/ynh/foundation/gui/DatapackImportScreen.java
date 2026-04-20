package com.pomelo.ynh.foundation.gui;

import com.pomelo.ynh.foundation.network.DatapackClientCache;
import com.pomelo.ynh.foundation.network.DatapackImportRequestPacket;
import com.pomelo.ynh.foundation.network.DatapackListRequestPacket;
import com.pomelo.ynh.foundation.network.DatapackListResponsePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

public class DatapackImportScreen extends Screen {
    private static final int ENTRY_HEIGHT = 28;
    private static final int MARGIN = 10;
    
    private final Screen parent;
    private int scrollOffset = 0;
    private int maxVisibleEntries = 8;
    private int listStartY;
    private int listEndY;
    
    private EditBox profileNameBox;
    private Button importButton;
    private Button backButton;
    
    private String selectedDatapack = null;
    private String message = null;
    private long messageTime = 0;
    private int messageColor = 0xFFFFFF;
    
    public DatapackImportScreen(Screen parent) {
        super(Component.translatable("gui.you_need_hydration.import_datapack_title"));
        this.parent = parent;
    }
    
    @Override
    protected void init() {
        super.init();
        
        PacketDistributor.sendToServer(new DatapackListRequestPacket());
        
        int panelWidth = Math.min(this.width - MARGIN * 2, 450);
        int left = (this.width - panelWidth) / 2;
        int startY = 40;
        
        listStartY = startY + 50;
        listEndY = this.height - 60;
        maxVisibleEntries = Math.max(3, (listEndY - listStartY) / ENTRY_HEIGHT);
        
        profileNameBox = new EditBox(this.font, left, startY, panelWidth - 100, 18, Component.literal("Profile Name"));
        profileNameBox.setHint(Component.translatable("gui.you_need_hydration.new_profile_hint"));
        this.addRenderableWidget(profileNameBox);
        
        importButton = Button.builder(
            Component.translatable("gui.you_need_hydration.import_datapack"),
            btn -> importSelected()
        ).bounds(left + panelWidth - 90, startY, 80, 18).build();
        this.addRenderableWidget(importButton);
        
        backButton = Button.builder(
            Component.translatable("gui.you_need_hydration.back"),
            btn -> Minecraft.getInstance().setScreen(parent)
        ).bounds(left, this.height - 25, 80, 18).build();
        this.addRenderableWidget(backButton);
        
        rebuildEntryButtons();
    }
    
    private void importSelected() {
        if (selectedDatapack == null) {
            message = "§c请先选择一个数据包";
            messageTime = System.currentTimeMillis();
            messageColor = 0xFF5555;
            return;
        }
        
        String profileName = profileNameBox.getValue().trim();
        
        DatapackImportRequestPacket packet = new DatapackImportRequestPacket(selectedDatapack, profileName);
        PacketDistributor.sendToServer(packet);
        
        message = "§a正在导入...";
        messageTime = System.currentTimeMillis();
        messageColor = 0x55FF55;
    }
    
    public void refreshList() {
        scrollOffset = 0;
        rebuildEntryButtons();
    }
    
    public void setMessage(String msg, int color) {
        this.message = msg;
        this.messageTime = System.currentTimeMillis();
        this.messageColor = color;
    }
    
    private void rebuildEntryButtons() {
        List<net.minecraft.client.gui.components.AbstractWidget> toRemove = new ArrayList<>();
        for (var child : this.children()) {
            if (child instanceof Button btn) {
                if (btn != importButton && btn != backButton) {
                    toRemove.add(btn);
                }
            }
        }
        for (var widget : toRemove) {
            this.removeWidget(widget);
        }
        
        int panelWidth = Math.min(this.width - MARGIN * 2, 450);
        int left = (this.width - panelWidth) / 2;
        
        List<DatapackListResponsePacket.DatapackInfo> datapacks = DatapackClientCache.getDatapacks();
        
        int visibleCount = Math.min(datapacks.size() - scrollOffset, maxVisibleEntries);
        for (int i = 0; i < visibleCount; i++) {
            int index = i + scrollOffset;
            if (index >= datapacks.size()) break;
            
            DatapackListResponsePacket.DatapackInfo datapack = datapacks.get(index);
            int y = listStartY + i * ENTRY_HEIGHT;
            
            if (y + 22 > listEndY) break;
            
            Button selectBtn = Button.builder(
                Component.literal("§a选择"),
                btn -> {
                    selectedDatapack = datapack.path();
                    rebuildEntryButtons();
                }
            ).bounds(left + panelWidth - 60, y, 50, 22).build();
            this.addRenderableWidget(selectBtn);
        }
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        int maxScroll = Math.max(0, DatapackClientCache.getDatapacks().size() - maxVisibleEntries);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) deltaY));
        rebuildEntryButtons();
        return true;
    }
    
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xFF101010);
    }
    
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        
        int panelWidth = Math.min(this.width - MARGIN * 2, 450);
        int left = (this.width - panelWidth) / 2;
        
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        
        List<DatapackListResponsePacket.DatapackInfo> datapacks = DatapackClientCache.getDatapacks();
        
        int visibleCount = Math.min(datapacks.size() - scrollOffset, maxVisibleEntries);
        
        for (int i = 0; i < visibleCount; i++) {
            int index = i + scrollOffset;
            if (index >= datapacks.size()) break;
            
            DatapackListResponsePacket.DatapackInfo datapack = datapacks.get(index);
            int y = listStartY + i * ENTRY_HEIGHT;
            
            if (y + 22 > listEndY) break;
            
            boolean isSelected = datapack.path().equals(selectedDatapack);
            int bgColor = isSelected ? 0x80005500 : 0x80000000;
            graphics.fill(left, y, left + panelWidth - 70, y + 22, bgColor);
            
            graphics.drawString(this.font, datapack.name(), left + 5, y + 3, isSelected ? 0x55FF55 : 0xFFFFFF);
            
            String info = datapack.isGlobal() 
                ? String.format("§7条目: %d §e[全局]", datapack.entryCount())
                : String.format("§7条目: %d", datapack.entryCount());
            graphics.drawString(this.font, info, left + 5, y + 13, 0xAAAAAA);
        }
        
        if (message != null && System.currentTimeMillis() - messageTime < 3000) {
            graphics.drawCenteredString(this.font, message, this.width / 2, this.height - 45, messageColor);
        }
        
        if (datapacks.isEmpty()) {
            graphics.drawCenteredString(this.font, "§7暂无可导入的数据包", this.width / 2, listStartY + 40, 0xAAAAAA);
            graphics.drawCenteredString(this.font, "§7请先导出配置为数据包", this.width / 2, listStartY + 55, 0x888888);
        }
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
