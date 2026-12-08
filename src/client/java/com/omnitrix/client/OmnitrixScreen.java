package com.omnitrix.client;

import com.omnitrix.AlienData;
import com.omnitrix.OmnitrixMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class OmnitrixScreen extends Screen {
    private int page = 0; // 5 pages x 8 aliens = 40 aliens
    private boolean showTutorial;

    public OmnitrixScreen(boolean showTutorial) {
        super(Component.literal("Omnitrix Hologram Interface"));
        this.showTutorial = showTutorial;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        int cx = this.width / 2;
        int cy = this.height / 2;

        if (showTutorial) {
            this.addRenderableWidget(Button.builder(Component.literal("§a§lابدأ استخدام الأومنيتريكس (Start)"), btn -> {
                this.showTutorial = false;
                OmnitrixClient.clientTutorialSeen = true;
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(3, -1));
                this.init();
            }).bounds(cx - 100, cy + 72, 200, 24).build());
            return;
        }

        // Top & Bottom Navigation Buttons
        this.addRenderableWidget(Button.builder(Component.literal("§e? التعليمات"), btn -> {
            this.showTutorial = true;
            this.init();
        }).bounds(cx - 165, cy - 112, 70, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("< السابق"), btn -> {
            page = (page + 4) % 5;
            this.init();
        }).bounds(cx - 165, cy + 96, 75, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§cرجوع لإنسان (M)"), btn -> {
            ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(1, -1));
            this.onClose();
        }).bounds(cx - 55, cy + 96, 110, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("التالي >"), btn -> {
            page = (page + 1) % 5;
            this.init();
        }).bounds(cx + 90, cy + 96, 75, 20).build());

        // 8 Alien Cards per page (2 rows x 4 columns) with Portrait Image + Name + Size
        int startIdx = page * 8;
        for (int i = 0; i < 8; i++) {
            int alienId = startIdx + i;
            if (alienId >= AlienData.ALIENS.length) break;
            AlienData.Alien alien = AlienData.ALIENS[alienId];
            boolean unlocked = ((OmnitrixClient.clientUnlockedMask >> alienId) & 1L) == 1L;

            int col = i % 4;
            int row = i / 4;
            int bx = cx - 165 + (col * 84);
            int by = cy - 42 + (row * 88);

            String btnText = unlocked ? "§aتحول" : "§cفتح";
            this.addRenderableWidget(Button.builder(Component.literal(btnText), btn -> {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(0, alienId));
                if (unlocked) this.onClose();
            }).bounds(bx + 6, by + 24, 66, 16).build());
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0x99000000);
        int cx = this.width / 2;
        int cy = this.height / 2;

        if (showTutorial) {
            g.fill(cx - 175, cy - 95, cx + 175, cy + 105, 0xEE041808);
            g.outline(cx - 175, cy - 95, 350, 200, 0xFF00FF44);
            g.centeredText(this.font, "§a§l=== دليل تعليمات ساعة الأومنيتريكس ===", cx, cy - 82, 0x00FF44);
            g.text(this.font, "§e1. حرف [G] أو [O]: §fفتح قائمة الـ 40 فضائياً", cx - 160, cy - 58, 0xFFFFFF);
            g.text(this.font, "§e2. حرف [M]: §fالرجوع لشكل اللاعب الطبيعي", cx - 160, cy - 40, 0xFFFFFF);
            g.text(this.font, "§e3. حرف [R]: §fإطلاق هجوم الفضائي الخاص (نار، برق، ليزر، جليد)", cx - 160, cy - 22, 0xFFFFFF);
            g.text(this.font, "§e4. زر المسافة مرتين: §fالطيران للفضائيين الطائرين", cx - 160, cy - 4, 0xFFFFFF);
            g.text(this.font, "§e5. Gravattack: §fالقفز المتكرر في الهواء (انعدام الجاذبية)", cx - 160, cy + 14, 0xFFFFFF);
            g.text(this.font, "§e6. فتح الفضائيين: §fاجمع الموارد واضغط (فتح) لتحصل على سيف ودرع!", cx - 160, cy + 32, 0xFFFFFF);
            super.extractRenderState(g, mouseX, mouseY, partialTick);
            return;
        }

        // Main Hologram Window
        g.fill(cx - 175, cy - 118, cx + 175, cy + 122, 0xCC021205);
        g.outline(cx - 175, cy - 118, 350, 240, 0xFF00FF44);
        g.centeredText(this.font, "§a§lOMNITRIX - صفحة " + (page + 1) + " / 5", cx, cy - 108, 0x00FF44);

        // Draw 8 Alien Character Portraits + Names + Sizes
        int startIdx = page * 8;
        for (int i = 0; i < 8; i++) {
            int alienId = startIdx + i;
            if (alienId >= AlienData.ALIENS.length) break;
            AlienData.Alien alien = AlienData.ALIENS[alienId];
            boolean unlocked = ((OmnitrixClient.clientUnlockedMask >> alienId) & 1L) == 1L;

            int col = i % 4;
            int row = i / 4;
            int bx = cx - 165 + (col * 84);
            int by = cy - 85 + (row * 88);

            // Card Background & Border
            g.fill(bx, by, bx + 78, by + 84, unlocked ? 0xAA0A2A12 : 0xAA250A0A);
            g.outline(bx, by, 78, 84, unlocked ? 0xFF00FF44 : 0xFFFF4444);

            // Draw Custom Alien Character Avatar Portrait (Head, Eyes, Crest, Chest Badge)
            int px = bx + 27;
            int py = by + 6;
            int bodyCol = 0xFF000000 | alien.color();
            int eyeCol = 0xFF000000 | alien.eyeColor();
            g.fill(px, py, px + 24, py + 24, bodyCol); // Alien Head
            g.outline(px, py, 24, 24, 0xFF000000);
            g.fill(px + 4, py + 8, px + 10, py + 12, eyeCol); // Left Eye
            g.fill(px + 14, py + 8, px + 20, py + 12, eyeCol); // Right Eye
            g.fill(px + 9, py + 18, px + 15, py + 22, 0xFF00FF44); // Mini Omnitrix Symbol

            // Alien Name & Size Label
            g.centeredText(this.font, "§f" + alien.name(), bx + 39, by + 33, 0xFFFFFF);
            String sizeLabel = alien.scale() < 0.8f ? "§bصغير (" + alien.scale() + "x)" :
                               (alien.scale() > 1.4f ? "§6عملاق (" + alien.scale() + "x)" : "§eمتوسط (" + alien.scale() + "x)");
            g.centeredText(this.font, sizeLabel, bx + 39, by + 44, 0xFFFF55);
        }

        super.extractRenderState(g, mouseX, mouseY, partialTick);

        // Hover Tooltip with Full Details
        for (int i = 0; i < 8; i++) {
            int alienId = startIdx + i;
            if (alienId >= AlienData.ALIENS.length) break;
            int col = i % 4;
            int row = i / 4;
            int bx = cx - 165 + (col * 84);
            int by = cy - 85 + (row * 88);

            if (mouseX >= bx && mouseX <= bx + 78 && mouseY >= by && mouseY <= by + 84) {
                AlienData.Alien alien = AlienData.ALIENS[alienId];
                boolean unlocked = ((OmnitrixClient.clientUnlockedMask >> alienId) & 1L) == 1L;
                List<Component> tip = new ArrayList<>();
                tip.add(Component.literal("§a§l" + alien.name() + " §7[" + alien.element() + "]"));
                tip.add(Component.literal("§eالحجم الفعلي: §f" + alien.scale() + "x"));
                if (unlocked) {
                    tip.add(Component.literal("§aمفتوح! اضغط (تحول) لتتغير إليه"));
                } else {
                    String itemName = new ItemStack(alien.questItem()).getHoverName().getString();
                    tip.add(Component.literal("§cمقفل - المطلوب: §f" + alien.questCount() + "x " + itemName));
                }
                g.setComponentTooltipForNextFrame(this.font, tip, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
