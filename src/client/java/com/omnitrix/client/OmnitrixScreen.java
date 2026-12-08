package com.omnitrix.client;

import com.omnitrix.AlienData;
import com.omnitrix.OmnitrixMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class OmnitrixScreen extends Screen {
    private int page = 0; // 4 pages x 10 aliens = 40 aliens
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
            this.addRenderableWidget(Button.builder(Component.literal("§aStart Omnitrix (Got It!)"), btn -> {
                this.showTutorial = false;
                OmnitrixClient.clientTutorialSeen = true;
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(3, -1));
                this.init();
            }).bounds(cx - 80, cy + 65, 160, 22).build());
            return;
        }

        // Page Navigation Buttons
        this.addRenderableWidget(Button.builder(Component.literal("< Prev"), btn -> {
            page = (page + 3) % 4;
            this.init();
        }).bounds(cx - 140, cy + 95, 60, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Human (M)"), btn -> {
            ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(1, -1));
            this.onClose();
        }).bounds(cx - 45, cy + 95, 90, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Next >"), btn -> {
            page = (page + 1) % 4;
            this.init();
        }).bounds(cx + 80, cy + 95, 60, 20).build());

        // 10 Aliens arranged in a Hologram Wheel around the center
        int startIdx = page * 10;
        int radius = 78;
        for (int i = 0; i < 10; i++) {
            int alienId = startIdx + i;
            if (alienId >= AlienData.ALIENS.length) break;
            AlienData.Alien alien = AlienData.ALIENS[alienId];
            boolean unlocked = ((OmnitrixClient.clientUnlockedMask >> alienId) & 1L) == 1L;

            double angle = (2 * Math.PI * i / 10.0) - (Math.PI / 2.0);
            int bx = cx + (int) (Math.cos(angle) * radius) - 38;
            int by = cy + (int) (Math.sin(angle) * radius) - 10;

            String label = (unlocked ? "§a" : "§c[Locked] ") + alien.name();
            this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(0, alienId));
                if (unlocked) this.onClose();
            }).bounds(bx, by, 76, 18).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        int cy = this.height / 2;

        if (showTutorial) {
            g.fill(cx - 165, cy - 85, cx + 165, cy + 95, 0xDD051A0A);
            g.renderOutline(cx - 165, cy - 85, 330, 180, 0xFF00FF44);
            g.drawCenteredString(this.font, "§a§l=== OMNITRIX SYSTEM GUIDE ===", cx, cy - 72, 0x00FF44);
            g.drawString(this.font, "§f- Key [G]: §aOpen 40-Alien Hologram Wheel", cx - 150, cy - 48, 0xFFFFFF);
            g.drawString(this.font, "§f- Key [M]: §eRevert back to Human Form", cx - 150, cy - 32, 0xFFFFFF);
            g.drawString(this.font, "§f- Key [R]: §bFire Alien Element Power (No Weapon Needed)", cx - 150, cy - 16, 0xFFFFFF);
            g.drawString(this.font, "§f- Spacebar (2x): §dCreative Flight (Flying Aliens)", cx - 150, cy, 0xFFFFFF);
            g.drawString(this.font, "§f- Gravattack: §6Jump repeatedly in mid-air!", cx - 150, cy + 16, 0xFFFFFF);
            g.drawString(this.font, "§f- Quests: §7Click locked aliens with items to unlock Sword & Shield", cx - 150, cy + 32, 0xFFFFFF);
            super.render(g, mouseX, mouseY, partialTick);
            return;
        }

        // Hologram Green Ring Effect
        g.fill(cx - 160, cy - 115, cx + 160, cy + 120, 0x88001505);
        g.renderOutline(cx - 160, cy - 115, 320, 235, 0xFF00FF44);
        g.drawCenteredString(this.font, "§a§lOMNITRIX HOLOGRAM WHEEL - PAGE " + (page + 1) + "/4", cx, cy - 105, 0x00FF44);

        super.render(g, mouseX, mouseY, partialTick);

        // Hover Tooltip showing Quest Cost, Size & Powers
        int startIdx = page * 10;
        int radius = 78;
        for (int i = 0; i < 10; i++) {
            int alienId = startIdx + i;
            if (alienId >= AlienData.ALIENS.length) break;
            double angle = (2 * Math.PI * i / 10.0) - (Math.PI / 2.0);
            int bx = cx + (int) (Math.cos(angle) * radius) - 38;
            int by = cy + (int) (Math.sin(angle) * radius) - 10;

            if (mouseX >= bx && mouseX <= bx + 76 && mouseY >= by && mouseY <= by + 18) {
                AlienData.Alien alien = AlienData.ALIENS[alienId];
                boolean unlocked = ((OmnitrixClient.clientUnlockedMask >> alienId) & 1L) == 1L;
                List<Component> tip = new ArrayList<>();
                tip.add(Component.literal("§a§l" + alien.name() + " §7[" + alien.element() + "]"));
                tip.add(Component.literal("§eGiant Scale: §f" + alien.scale() + "x"));
                if (unlocked) {
                    tip.add(Component.literal("§aUnlocked! Click to Transform"));
                } else {
                    tip.add(Component.literal("§cLocked Quest Cost: §f" + alien.questCount() + "x " + alien.questItem().getName().getString()));
                    tip.add(Component.literal("§7Click to spend items & get Custom Sword + Shield!"));
                }
                g.renderComponentTooltip(this.font, tip, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
