package com.omnitrix;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class AlienData {
    public record Alien(
        int id, String name, String element, int color, int eyeColor,
        float scale, int bonusHearts, Item questItem, int questCount,
        boolean canFly, boolean lavaSwim, boolean waterSwim,
        boolean freezeWater, boolean superSpeed, boolean megaJump,
        boolean nightVision, boolean lowGravity
    ) {}

    public static final Alien[] ALIENS = new Alien[] {
        new Alien(0, "Heatblast", "FIRE", 0xFF4500, 0xFFFF00, 1.08f, 4, Items.COAL, 1, false, true, false, false, false, false, false, false),
        new Alien(1, "Big Chill", "ICE", 0x1E90FF, 0x00FF66, 1.12f, 4, Items.ICE, 1, true, false, false, true, false, false, false, false),
        new Alien(2, "Wildmutt", "BEAST", 0xFF8C00, 0xFF8C00, 0.90f, 4, Items.BONE, 8, false, false, false, false, true, false, true, false),
        new Alien(3, "Diamondhead", "CRYSTAL", 0x00FA9A, 0x00FF44, 1.25f, 6, Items.COPPER_INGOT, 10, false, false, false, false, false, false, false, false),
        new Alien(4, "XLR8", "SPEED", 0x0066CC, 0x00FF44, 1.05f, 4, Items.IRON_INGOT, 8, false, false, false, false, true, false, false, false),
        new Alien(5, "Grey Matter", "TECH", 0x6B8E6B, 0x00FF44, 0.35f, 2, Items.REDSTONE, 12, false, false, false, false, false, true, true, false),
        new Alien(6, "Four Arms", "STRENGTH", 0xCC0000, 0x00FF44, 1.75f, 10, Items.IRON_INGOT, 16, false, false, false, false, false, false, false, false),
        new Alien(7, "Stinkfly", "POISON", 0x55AA00, 0xFFAA00, 1.15f, 4, Items.SLIME_BALL, 8, true, false, false, false, false, false, false, false),
        new Alien(8, "Ripjaws", "WATER", 0x2F4F4F, 0x00FF44, 1.10f, 6, Items.COD, 10, false, false, true, false, false, false, true, false),
        new Alien(9, "Upgrade", "LASER", 0x00CC44, 0x00FF00, 1.08f, 6, Items.GOLD_INGOT, 8, false, false, false, false, false, false, true, false),
        new Alien(10, "Ghostfreak", "SONIC", 0x8A8A9E, 0xFF0055, 1.15f, 6, Items.SOUL_SAND, 12, true, false, false, false, false, false, true, false),
        new Alien(11, "Cannonbolt", "IMPACT", 0xFFD700, 0x00FF44, 1.35f, 10, Items.GOLD_INGOT, 12, false, false, false, false, true, false, false, false),
        new Alien(12, "Wildvine", "NATURE", 0x228B22, 0x00FF44, 1.25f, 8, Items.VINE, 16, false, false, false, false, false, false, false, false),
        new Alien(13, "Swampfire", "FIRE", 0x2E8B57, 0xFFFF00, 1.18f, 8, Items.BLAZE_POWDER, 6, false, true, false, false, false, false, false, false),
        new Alien(14, "Echo Echo", "SONIC", 0xF0F0F0, 0x00FF44, 0.55f, 6, Items.QUARTZ, 16, false, false, false, false, false, false, false, false),
        new Alien(15, "Humungousaur", "IMPACT", 0x8B5A2B, 0x00FF44, 2.50f, 16, Items.GOLD_BLOCK, 3, false, false, false, false, false, false, false, false),
        new Alien(16, "Jetray", "LASER", 0xDC143C, 0x00FF44, 1.12f, 8, Items.GLOWSTONE_DUST, 20, true, false, true, false, true, false, false, false),
        new Alien(17, "Chromastone", "LASER", 0x4B0082, 0x00FF44, 1.22f, 12, Items.AMETHYST_SHARD, 16, true, false, false, false, false, false, false, false),
        new Alien(18, "Brainstorm", "LIGHTNING", 0xFF6600, 0x00FF44, 0.95f, 10, Items.LAPIS_LAZULI, 24, false, false, true, false, false, false, true, false),
        new Alien(19, "Spidermonkey", "NATURE", 0x1E3F8A, 0x00FF44, 0.78f, 8, Items.STRING, 24, false, false, false, false, true, true, false, false),
        new Alien(20, "Goop", "POISON", 0x32CD32, 0x00FF44, 1.00f, 10, Items.SLIME_BLOCK, 4, true, false, false, false, false, false, false, false),
        new Alien(21, "Lodestar", "GRAVITY", 0x2B2B38, 0xFFFF00, 1.18f, 10, Items.IRON_BLOCK, 4, true, false, false, false, false, false, false, false),
        new Alien(22, "Rath", "BEAST", 0xFF5500, 0x00FF44, 1.45f, 14, Items.BLAZE_ROD, 8, false, false, false, false, true, false, false, false),
        new Alien(23, "Water Hazard", "WATER", 0xB22222, 0x00FF44, 1.12f, 12, Items.PRISMARINE_SHARD, 16, false, false, true, true, false, false, false, false),
        new Alien(24, "AmpFibian", "LIGHTNING", 0x00BFFF, 0x00FF44, 1.05f, 12, Items.PRISMARINE_CRYSTALS, 12, true, false, true, true, false, false, false, false),
        new Alien(25, "Armodrillo", "IMPACT", 0xDAA520, 0x00FF44, 1.55f, 14, Items.EMERALD, 10, false, false, false, false, false, false, false, false),
        new Alien(26, "Terraspin", "WIND", 0x3B6E3B, 0x00FF44, 1.40f, 14, Items.FEATHER, 32, true, false, false, false, false, false, false, false),
        new Alien(27, "NRG", "FIRE", 0x3A3A3A, 0xFF4500, 1.32f, 16, Items.MAGMA_BLOCK, 16, true, true, false, false, false, false, false, false),
        new Alien(28, "Clockwork", "SONIC", 0xB8860B, 0x00FF44, 1.28f, 14, Items.CLOCK, 4, false, false, false, false, true, false, false, false),
        new Alien(29, "Feedback", "LIGHTNING", 0x141414, 0x00FF44, 1.15f, 16, Items.EMERALD, 16, false, false, false, false, true, true, false, false),
        new Alien(30, "Bloxx", "CRYSTAL", 0xE62E2E, 0x00FF44, 1.42f, 16, Items.TERRACOTTA, 32, false, false, false, false, false, false, false, false),
        new Alien(31, "Gravattack", "GRAVITY", 0x6E3B1E, 0xFFAA00, 2.20f, 18, Items.OBSIDIAN, 16, false, false, false, false, false, false, false, true),
        new Alien(32, "Crashhopper", "IMPACT", 0x558B2F, 0x00FF44, 1.10f, 14, Items.RABBIT_FOOT, 4, false, false, false, false, true, true, false, false),
        new Alien(33, "Ball Weevil", "FIRE", 0xE6D800, 0x00FF44, 0.45f, 12, Items.GUNPOWDER, 24, false, false, false, false, true, false, false, false),
        new Alien(34, "Pesky Dust", "WIND", 0xFF69B4, 0x00FF44, 0.40f, 12, Items.PHANTOM_MEMBRANE, 6, true, false, false, false, false, false, true, false),
        new Alien(35, "Mole-Stache", "IMPACT", 0x8B6914, 0x00FF44, 0.72f, 14, Items.DIAMOND, 4, false, false, false, false, false, false, false, false),
        new Alien(36, "The Worst", "IMPACT", 0xD4AF37, 0x00FF44, 0.80f, 24, Items.DIAMOND, 6, false, false, false, false, false, false, false, false),
        new Alien(37, "Kickin Hawk", "BEAST", 0xA0522D, 0x00FF44, 1.30f, 18, Items.DIAMOND, 8, false, false, false, false, true, true, false, false),
        new Alien(38, "Atomix", "COSMIC", 0x32CD32, 0x00FF44, 1.85f, 24, Items.NETHER_STAR, 1, true, true, false, false, true, false, true, false),
        new Alien(39, "Alien X", "COSMIC", 0x080814, 0x00FF44, 1.35f, 40, Items.NETHERITE_INGOT, 4, true, true, true, true, true, true, true, true)
    };
}
