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
            this.addRenderableWidget(Button.builder(Component.literal("§a§lSTART OMNITRIX (GOT IT)"), btn -> {
                this.showTutorial = false;
                OmnitrixClient.clientTutorialSeen = true;
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(3, -1));
                this.init();
            }).bounds(cx - 100, cy + 72, 200, 24).build());
            return;
        }

        this.addRenderableWidget(Button.builder(Component.literal("§e? Guide"), btn -> {
            this.showTutorial = true;
            this.init();
        }).bounds(cx - 165, cy - 112, 65, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("< Prev"), btn -> {
            page = (page + 4) % 5;
            this.init();
        }).bounds(cx - 165, cy + 96, 70, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§cHuman Form (M)"), btn -> {
            ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(1, -1));
            this.onClose();
        }).bounds(cx - 60, cy + 96, 120, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Next >"), btn -> {
            page = (page + 1) % 5;
            this.init();
        }).bounds(cx + 95, cy + 96, 70, 20).build());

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

            String btnText = unlocked ? "§aTRANSFORM" : "§cUNLOCK";
            this.addRenderableWidget(Button.builder(Component.literal(btnText), btn -> {
                ClientPlayNetworking.send(new OmnitrixMod.ActionPayload(0, alienId));
                if (unlocked) this.onClose();
            }).bounds(bx + 6, by + 62, 66, 16).build());
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0xAA000000);
        int cx = this.width / 2;
        int cy = this.height / 2;

        if (showTutorial) {
            g.fill(cx - 180, cy - 95, cx + 180, cy + 105, 0xEE041808);
            g.outline(cx - 180, cy - 95, 360, 200, 0xFF00FF44);
            g.centeredText(this.font, "§a§l=== OMNITRIX SYSTEM MANUAL ===", cx, cy - 82, 0x00FF44);
            g.text(this.font, "§e1. Press [G] or [O]: §fOpen 40-Alien Hologram Wheel", cx - 165, cy - 58, 0xFFFFFF);
            g.text(this.font, "§e2. Press [M]: §fRevert back to Human Form", cx - 165, cy - 40, 0xFFFFFF);
            g.text(this.font, "§e3. Press [R]: §fFire Alien Elemental Power (Fire, Ice, Laser, Bolt)", cx - 165, cy - 22, 0xFFFFFF);
            g.text(this.font, "§e4. Double Spacebar: §fFly with Flying Aliens", cx - 165, cy - 4, 0xFFFFFF);
            g.text(this.font, "§e5. Gravattack / Alien X: §fMulti-Jump in Mid-Air (Zero Gravity)", cx - 165, cy + 14, 0xFFFFFF);
            g.text(this.font, "§e6. Unlock Quests: §fCollect items & click UNLOCK for Sword & Shield", cx - 165, cy + 32, 0xFFFFFF);
            g.text(this.font, "§e7. Press [F5]: §fView Full 3D Custom Alien Body Model!", cx - 165, cy + 50, 0x55FF55);
            super.extractRenderState(g, mouseX, mouseY, partialTick);
            return;
        }

        g.fill(cx - 175, cy - 118, cx + 175, cy + 122, 0xDD021205);
        g.outline(cx - 175, cy - 118, 350, 240, 0xFF00FF44);
        g.centeredText(this.font, "§a§lOMNITRIX HOLOGRAM - PAGE " + (page + 1) + " / 5", cx, cy - 108, 0x00FF44);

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

            g.fill(bx, by, bx + 78, by + 84, unlocked ? 0xBB0A2A12 : 0xBB250A0A);
            g.outline(bx, by, 78, 84, unlocked ? 0xFF00FF44 : 0xFFFF4444);

            drawAlienPortrait(g, alien, bx + 23, by + 4);

            g.centeredText(this.font, "§f" + alien.name(), bx + 39, by + 39, 0xFFFFFF);
            String sizeLabel = alien.scale() < 0.8f ? "§bSmall (" + alien.scale() + "x)" :
                               (alien.scale() > 1.4f ? "§6Giant (" + alien.scale() + "x)" : "§eNormal (" + alien.scale() + "x)");
            g.centeredText(this.font, sizeLabel, bx + 39, by + 50, 0xFFFF55);
        }

        super.extractRenderState(g, mouseX, mouseY, partialTick);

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
                tip.add(Component.literal("§eScale: §f" + alien.scale() + "x"));
                if (unlocked) {
                    tip.add(Component.literal("§aUnlocked! Click TRANSFORM"));
                } else {
                    String itemName = new ItemStack(alien.questItem()).getHoverName().getString();
                    tip.add(Component.literal("§cLocked - Needs: §f" + alien.questCount() + "x " + itemName));
                }
                g.setComponentTooltipForNextFrame(this.font, tip, mouseX, mouseY);
            }
        }
    }

    private void drawAlienPortrait(GuiGraphicsExtractor g, AlienData.Alien alien, int x, int y) {
        int mainCol = 0xFF000000 | alien.color();
        int darkCol = 0xFF000000 | ((alien.color() >> 1) & 0x7F7F7F);
        int eyeCol = 0xFF000000 | alien.eyeColor();

        // Shoulders & Chest Armor
        g.fill(x + 2, y + 22, x + 30, y + 32, darkCol);
        g.fill(x + 6, y + 22, x + 26, y + 32, mainCol);
        // Omnitrix Dial on Chest
        g.fill(x + 13, y + 24, x + 19, y + 30, 0xFF111111);
        g.fill(x + 14, y + 25, x + 18, y + 29, 0xFF00FF44);

        // Head & Jaw
        g.fill(x + 6, y + 4, x + 26, y + 22, mainCol);
        g.fill(x + 8, y + 18, x + 24, y + 23, darkCol);

        // Element-Specific Head Features (Flames, Crystals, Horns, Visor)
        if (alien.element().equals("FIRE")) {
            g.fill(x + 8, y, x + 13, y + 5, 0xFFFFAA00);
            g.fill(x + 14, y - 1, x + 19, y + 5, 0xFFFFDD00);
            g.fill(x + 20, y + 1, x + 24, y + 5, 0xFFFF6600);
        } else if (alien.element().equals("CRYSTAL") || alien.element().equals("BEAST")) {
            g.fill(x + 4, y + 1, x + 8, y + 8, darkCol);
            g.fill(x + 24, y + 1, x + 28, y + 8, darkCol);
        } else if (alien.element().equals("SPEED")) {
            g.fill(x + 5, y + 3, x + 27, y + 10, 0xFF111111); // XLR8 Visor
        }

        // Alien Eyes (4 eyes for Four Arms & Stinkfly, 2 sharp eyes for others)
        g.fill(x + 8, y + 10, x + 14, y + 13, eyeCol);
        g.fill(x + 18, y + 10, x + 24, y + 13, eyeCol);
        if (alien.id() == 6 || alien.id() == 7) {
            g.fill(x + 9, y + 14, x + 13, y + 16, eyeCol);
            g.fill(x + 19, y + 14, x + 23, y + 16, eyeCol);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
