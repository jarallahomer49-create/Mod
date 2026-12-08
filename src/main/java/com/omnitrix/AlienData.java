package com.omnitrix;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class AlienData {
    public record Alien(
        int id, String name, String element, int color,
        float scale, int bonusHearts, Item questItem, int questCount,
        boolean canFly, boolean lavaSwim, boolean waterSwim,
        boolean freezeWater, boolean superSpeed, boolean megaJump,
        boolean nightVision, boolean lowGravity
    ) {}

    public static final Alien[] ALIENS = new Alien[] {
        new Alien(0, "Heatblast", "FIRE", 0xFF5500, 3.35f, 4, Items.COAL, 1, false, true, false, false, false, false, false, false),
        new Alien(1, "Big Chill", "ICE", 0x33CCFF, 3.55f, 4, Items.ICE, 1, true, false, false, true, false, false, false, false),
        new Alien(2, "Wildmutt", "BEAST", 0xFF8800, 3.15f, 4, Items.BONE, 8, false, false, false, false, true, false, true, false),
        new Alien(3, "Diamondhead", "CRYSTAL", 0x00FFAA, 3.95f, 6, Items.COPPER_INGOT, 10, false, false, false, false, false, false, false, false),
        new Alien(4, "XLR8", "SPEED", 0x0088FF, 3.30f, 4, Items.IRON_INGOT, 8, false, false, false, false, true, false, false, false),
        new Alien(5, "Grey Matter", "TECH", 0x779977, 3.00f, 2, Items.REDSTONE, 12, false, false, false, false, false, true, true, false),
        new Alien(6, "Four Arms", "STRENGTH", 0xCC0000, 5.20f, 10, Items.IRON_INGOT, 16, false, false, false, false, false, false, false, false),
        new Alien(7, "Stinkfly", "POISON", 0x66CC00, 3.75f, 4, Items.SLIME_BALL, 8, true, false, false, false, false, false, false, false),
        new Alien(8, "Ripjaws", "WATER", 0x006699, 3.50f, 6, Items.COD, 10, false, false, true, false, false, false, true, false),
        new Alien(9, "Upgrade", "LASER", 0x00FF00, 3.40f, 6, Items.GOLD_INGOT, 8, false, false, false, false, false, false, true, false),
        new Alien(10, "Ghostfreak", "SONIC", 0x9999AA, 3.85f, 6, Items.SOUL_SAND, 12, true, false, false, false, false, false, true, false),
        new Alien(11, "Cannonbolt", "IMPACT", 0xFFCC00, 4.30f, 10, Items.GOLD_INGOT, 12, false, false, false, false, true, false, false, false),
        new Alien(12, "Wildvine", "NATURE", 0x228822, 4.10f, 8, Items.VINE, 16, false, false, false, false, false, false, false, false),
        new Alien(13, "Swampfire", "FIRE", 0x33AA33, 3.70f, 8, Items.BLAZE_POWDER, 6, false, true, false, false, false, false, false, false),
        new Alien(14, "Echo Echo", "SONIC", 0xEEEEEE, 3.05f, 6, Items.QUARTZ, 16, false, false, false, false, false, false, false, false),
        new Alien(15, "Humungousaur", "IMPACT", 0x996633, 6.00f, 16, Items.GOLD_BLOCK, 3, false, false, false, false, false, false, false, false),
        new Alien(16, "Jetray", "LASER", 0xDD2222, 3.45f, 8, Items.GLOWSTONE_DUST, 20, true, false, true, false, true, false, false, false),
        new Alien(17, "Chromastone", "LASER", 0xAA00FF, 4.00f, 12, Items.AMETHYST_SHARD, 16, true, false, false, false, false, false, false, false),
        new Alien(18, "Brainstorm", "LIGHTNING", 0xFF7700, 3.25f, 10, Items.LAPIS_LAZULI, 24, false, false, true, false, false, false, true, false),
        new Alien(19, "Spidermonkey", "NATURE", 0x2244CC, 3.20f, 8, Items.STRING, 24, false, false, false, false, true, true, false, false),
        new Alien(20, "Goop", "POISON", 0x55FF00, 3.38f, 10, Items.SLIME_BLOCK, 4, true, false, false, false, false, false, false, false),
        new Alien(21, "Lodestar", "GRAVITY", 0x333344, 3.90f, 10, Items.IRON_BLOCK, 4, true, false, false, false, false, false, false, false),
        new Alien(22, "Rath", "BEAST", 0xFF6600, 4.65f, 14, Items.BLAZE_ROD, 8, false, false, false, false, true, false, false, false),
        new Alien(23, "Water Hazard", "WATER", 0xCC1111, 3.65f, 12, Items.PRISMARINE_SHARD, 16, false, false, true, true, false, false, false, false),
        new Alien(24, "AmpFibian", "LIGHTNING", 0x44AAFF, 3.52f, 12, Items.PRISMARINE_CRYSTALS, 12, true, false, true, true, false, false, false, false),
        new Alien(25, "Armodrillo", "IMPACT", 0xDDAA00, 4.80f, 14, Items.EMERALD, 10, false, false, false, false, false, false, false, false),
        new Alien(26, "Terraspin", "WIND", 0x448844, 4.50f, 14, Items.FEATHER, 32, true, false, false, false, false, false, false, false),
        new Alien(27, "NRG", "FIRE", 0xFF4400, 4.25f, 16, Items.MAGMA_BLOCK, 16, true, true, false, false, false, false, false, false),
        new Alien(28, "Clockwork", "SONIC", 0xCC9900, 4.15f, 14, Items.CLOCK, 4, false, false, false, false, true, false, false, false),
        new Alien(29, "Feedback", "LIGHTNING", 0x111111, 3.72f, 16, Items.EMERALD, 16, false, false, false, false, true, true, false, false),
        new Alien(30, "Bloxx", "CRYSTAL", 0xFF3333, 4.55f, 16, Items.TERRACOTTA, 32, false, false, false, false, false, false, false, false),
        new Alien(31, "Gravattack", "GRAVITY", 0x884422, 5.65f, 18, Items.OBSIDIAN, 16, false, false, false, false, false, false, false, true),
        new Alien(32, "Crashhopper", "IMPACT", 0x66BB22, 3.60f, 14, Items.RABBIT_FOOT, 4, false, false, false, false, true, true, false, false),
        new Alien(33, "Ball Weevil", "FIRE", 0xEEEE22, 3.10f, 12, Items.GUNPOWDER, 24, false, false, false, false, true, false, false, false),
        new Alien(34, "Pesky Dust", "WIND", 0xFF88CC, 3.02f, 12, Items.PHANTOM_MEMBRANE, 6, true, false, false, false, false, false, true, false),
        new Alien(35, "Mole-Stache", "IMPACT", 0xAA7744, 3.18f, 14, Items.DIAMOND, 4, false, false, false, false, false, false, false, false),
        new Alien(36, "The Worst", "IMPACT", 0xDDCC33, 3.32f, 24, Items.DIAMOND, 6, false, false, false, false, false, false, false, false),
        new Alien(37, "Kickin Hawk", "BEAST", 0xCC8833, 4.40f, 18, Items.DIAMOND, 8, false, false, false, false, true, true, false, false),
        new Alien(38, "Atomix", "COSMIC", 0x44FF44, 5.45f, 24, Items.NETHER_STAR, 1, true, true, false, false, true, false, true, false),
        new Alien(39, "Alien X", "COSMIC", 0x050510, 5.00f, 40, Items.NETHERITE_INGOT, 4, true, true, true, true, true, true, true, true)
    };
}
