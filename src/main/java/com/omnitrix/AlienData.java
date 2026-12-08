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
        new Alien(0, "Heatblast", "FIRE", 0xFF5500, 1.15f, 4, Items.COAL, 1, false, true, false, false, false, false, false, false),
        new Alien(1, "Big Chill", "ICE", 0x33CCFF, 1.25f, 4, Items.ICE, 1, true, false, false, true, false, false, false, false),
        new Alien(2, "Wildmutt", "BEAST", 0xFF8800, 1.05f, 4, Items.BONE, 8, false, false, false, false, true, false, true, false),
        new Alien(3, "Diamondhead", "CRYSTAL", 0x00FFAA, 1.45f, 6, Items.COPPER_INGOT, 10, false, false, false, false, false, false, false, false),
        new Alien(4, "XLR8", "SPEED", 0x0088FF, 1.12f, 4, Items.IRON_INGOT, 8, false, false, false, false, true, false, false, false),
        new Alien(5, "Grey Matter", "TECH", 0x779977, 1.00f, 2, Items.REDSTONE, 12, false, false, false, false, false, true, true, false),
        new Alien(6, "Four Arms", "STRENGTH", 0xCC0000, 2.25f, 10, Items.IRON_INGOT, 16, false, false, false, false, false, false, false, false),
        new Alien(7, "Stinkfly", "POISON", 0x66CC00, 1.35f, 4, Items.SLIME_BALL, 8, true, false, false, false, false, false, false, false),
        new Alien(8, "Ripjaws", "WATER", 0x006699, 1.22f, 6, Items.COD, 10, false, false, true, false, false, false, true, false),
        new Alien(9, "Upgrade", "LASER", 0x00FF00, 1.18f, 6, Items.GOLD_INGOT, 8, false, false, false, false, false, false, true, false),
        new Alien(10, "Ghostfreak", "SONIC", 0x9999AA, 1.38f, 6, Items.SOUL_SAND, 12, true, false, false, false, false, false, true, false),
        new Alien(11, "Cannonbolt", "IMPACT", 0xFFCC00, 1.65f, 10, Items.GOLD_INGOT, 12, false, false, false, false, true, false, false, false),
        new Alien(12, "Wildvine", "NATURE", 0x228822, 1.50f, 8, Items.VINE, 16, false, false, false, false, false, false, false, false),
        new Alien(13, "Swampfire", "FIRE", 0x33AA33, 1.32f, 8, Items.BLAZE_POWDER, 6, false, true, false, false, false, false, false, false),
        new Alien(14, "Echo Echo", "SONIC", 0xEEEEEE, 1.02f, 6, Items.QUARTZ, 16, false, false, false, false, false, false, false, false),
        new Alien(15, "Humungousaur", "IMPACT", 0x996633, 2.80f, 16, Items.GOLD_BLOCK, 3, false, false, false, false, false, false, false, false),
        new Alien(16, "Jetray", "LASER", 0xDD2222, 1.20f, 8, Items.GLOWSTONE_DUST, 20, true, false, true, false, true, false, false, false),
        new Alien(17, "Chromastone", "LASER", 0xAA00FF, 1.48f, 12, Items.AMETHYST_SHARD, 16, true, false, false, false, false, false, false, false),
        new Alien(18, "Brainstorm", "LIGHTNING", 0xFF7700, 1.10f, 10, Items.LAPIS_LAZULI, 24, false, false, true, false, false, false, true, false),
        new Alien(19, "Spidermonkey", "NATURE", 0x2244CC, 1.08f, 8, Items.STRING, 24, false, false, false, false, true, true, false, false),
        new Alien(20, "Goop", "POISON", 0x55FF00, 1.16f, 10, Items.SLIME_BLOCK, 4, true, false, false, false, false, false, false, false),
        new Alien(21, "Lodestar", "GRAVITY", 0x333344, 1.42f, 10, Items.IRON_BLOCK, 4, true, false, false, false, false, false, false, false),
        new Alien(22, "Rath", "BEAST", 0xFF6600, 1.85f, 14, Items.BLAZE_ROD, 8, false, false, false, false, true, false, false, false),
        new Alien(23, "Water Hazard", "WATER", 0xCC1111, 1.30f, 12, Items.PRISMARINE_SHARD, 16, false, false, true, true, false, false, false, false),
        new Alien(24, "AmpFibian", "LIGHTNING", 0x44AAFF, 1.24f, 12, Items.PRISMARINE_CRYSTALS, 12, true, false, true, true, false, false, false, false),
        new Alien(25, "Armodrillo", "IMPACT", 0xDDAA00, 1.95f, 14, Items.EMERALD, 10, false, false, false, false, false, false, false, false),
        new Alien(26, "Terraspin", "WIND", 0x448844, 1.75f, 14, Items.FEATHER, 32, true, false, false, false, false, false, false, false),
        new Alien(27, "NRG", "FIRE", 0xFF4400, 1.60f, 16, Items.MAGMA_BLOCK, 16, true, true, false, false, false, false, false, false),
        new Alien(28, "Clockwork", "SONIC", 0xCC9900, 1.55f, 14, Items.CLOCK, 4, false, false, false, false, true, false, false, false),
        new Alien(29, "Feedback", "LIGHTNING", 0x111111, 1.34f, 16, Items.EMERALD, 16, false, false, false, false, true, true, false, false),
        new Alien(30, "Bloxx", "CRYSTAL", 0xFF3333, 1.80f, 16, Items.TERRACOTTA, 32, false, false, false, false, false, false, false, false),
        new Alien(31, "Gravattack", "GRAVITY", 0x884422, 2.55f, 18, Items.OBSIDIAN, 16, false, false, false, false, false, false, false, true),
        new Alien(32, "Crashhopper", "IMPACT", 0x66BB22, 1.28f, 14, Items.RABBIT_FOOT, 4, false, false, false, false, true, true, false, false),
        new Alien(33, "Ball Weevil", "FIRE", 0xEEEE22, 1.04f, 12, Items.GUNPOWDER, 24, false, false, false, false, true, false, false, false),
        new Alien(34, "Pesky Dust", "WIND", 0xFF88CC, 1.01f, 12, Items.PHANTOM_MEMBRANE, 6, true, false, false, false, false, false, true, false),
        new Alien(35, "Mole-Stache", "IMPACT", 0xAA7744, 1.06f, 14, Items.DIAMOND, 4, false, false, false, false, false, false, false, false),
        new Alien(36, "The Worst", "IMPACT", 0xDDCC33, 1.14f, 24, Items.DIAMOND, 6, false, false, false, false, false, false, false, false),
        new Alien(37, "Kickin Hawk", "BEAST", 0xCC8833, 1.70f, 18, Items.DIAMOND, 8, false, false, false, false, true, true, false, false),
        new Alien(38, "Atomix", "COSMIC", 0x44FF44, 2.40f, 24, Items.NETHER_STAR, 1, true, true, false, false, true, false, true, false),
        new Alien(39, "Alien X", "COSMIC", 0x050510, 2.00f, 40, Items.NETHERITE_INGOT, 4, true, true, true, true, true, true, true, true)
    };
}
