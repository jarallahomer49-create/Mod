package com.omnitrix;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Locale;

public class AlienData {
    public record Alien(
        int id, String name, String element, int color, int eyeColor,
        float scale, int bonusHearts, Item questItem, int questCount,
        boolean canFly, boolean lavaSwim, boolean waterSwim,
        boolean freezeWater, boolean superSpeed, boolean megaJump,
        boolean nightVision, boolean lowGravity
    ) {
        public String resourceKey() {
            return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
        }
    }

    public static final Alien[] ALIENS = new Alien[] {
        new Alien(0, "Cinderkin", "FIRE", 0xD94B7B, 0xBDF9F0, 1.08f, 4, Items.COAL, 1, false, true, false, false, false, false, false, false),
        new Alien(1, "Frostveil", "ICE", 0xA7B4FF, 0xFFD678, 1.12f, 4, Items.ICE, 1, true, false, false, true, false, false, false, false),
        new Alien(2, "Scentfang", "BEAST", 0x89745B, 0xF1A95B, 0.90f, 4, Items.BONE, 8, false, false, false, false, true, false, true, false),
        new Alien(3, "Prismantle", "CRYSTAL", 0x27B7A7, 0xF4A8E8, 1.25f, 6, Items.COPPER_INGOT, 10, false, false, false, false, false, false, false, false),
        new Alien(4, "Vectrix", "SPEED", 0x3A91A0, 0xF2C06B, 1.05f, 4, Items.IRON_INGOT, 8, false, false, false, false, true, false, false, false),
        new Alien(5, "Pipvolt", "TECH", 0xB0CFA2, 0xC96D4E, 0.35f, 2, Items.REDSTONE, 12, false, false, false, false, false, true, true, false),
        new Alien(6, "Titanforge", "STRENGTH", 0x8F465C, 0xF0C777, 1.75f, 10, Items.IRON_INGOT, 16, false, false, false, false, false, false, false, false),
        new Alien(7, "Mothmire", "POISON", 0x8A9E47, 0xD9B6FF, 1.15f, 4, Items.SLIME_BALL, 8, true, false, false, false, false, false, false, false),
        new Alien(8, "Abyssjaw", "WATER", 0x315B71, 0xF3B87D, 1.10f, 6, Items.COD, 10, false, false, true, false, false, false, true, false),
        new Alien(9, "Fluxweaver", "LASER", 0x829A9C, 0xB6F275, 1.08f, 6, Items.GOLD_INGOT, 8, false, false, false, false, false, false, true, false),
        new Alien(10, "Wraithgale", "SONIC", 0x6B647F, 0xF7A7C6, 1.15f, 6, Items.SOUL_SAND, 12, true, false, false, false, false, false, true, false),
        new Alien(11, "Rollguard", "IMPACT", 0x9E7C3A, 0x97D6D1, 1.35f, 10, Items.GOLD_INGOT, 12, false, false, false, false, true, false, false, false),
        new Alien(12, "Thornroot", "NATURE", 0x287E72, 0xE5C982, 1.25f, 8, Items.VINE, 16, false, false, false, false, false, false, false, false),
        new Alien(13, "Brambleflare", "FIRE", 0x4B7D62, 0xE8A15C, 1.18f, 8, Items.BLAZE_POWDER, 6, false, true, false, false, false, false, false, false),
        new Alien(14, "Echofold", "SONIC", 0xC2C5D0, 0xA78DF2, 0.55f, 6, Items.QUARTZ, 16, false, false, false, false, false, false, false, false),
        new Alien(15, "Stonebulk", "IMPACT", 0x806D5A, 0x7FC7BC, 2.50f, 16, Items.GOLD_BLOCK, 3, false, false, false, false, false, false, false, false),
        new Alien(16, "Skyrill", "LASER", 0xD27879, 0x80DFD5, 1.12f, 8, Items.GLOWSTONE_DUST, 20, true, false, true, false, true, false, false, false),
        new Alien(17, "Prismcore", "LASER", 0x7867A8, 0xF0A45D, 1.22f, 12, Items.AMETHYST_SHARD, 16, true, false, false, false, false, false, false, false),
        new Alien(18, "Synapsear", "LIGHTNING", 0xB47445, 0x82D7ED, 0.95f, 10, Items.LAPIS_LAZULI, 24, false, false, true, false, false, false, true, false),
        new Alien(19, "Vinepouncer", "NATURE", 0x426B9B, 0xE4C16C, 0.78f, 8, Items.STRING, 24, false, false, false, false, true, true, false, false),
        new Alien(20, "Oozelet", "POISON", 0x52B9A5, 0xE891B5, 1.00f, 10, Items.SLIME_BLOCK, 4, true, false, false, false, false, false, false, false),
        new Alien(21, "Magnetide", "GRAVITY", 0x563C54, 0x7CE3E5, 1.18f, 10, Items.IRON_BLOCK, 4, true, false, false, false, false, false, false, false),
        new Alien(22, "Emberclaw", "BEAST", 0xA65367, 0xF2B16A, 1.45f, 14, Items.BLAZE_ROD, 8, false, false, false, false, true, false, false, false),
        new Alien(23, "Tideshield", "WATER", 0x9B5E5D, 0x79D6CF, 1.12f, 12, Items.PRISMARINE_SHARD, 16, false, false, true, true, false, false, false, false),
        new Alien(24, "Sparkfin", "LIGHTNING", 0x526E87, 0x94F0DB, 1.05f, 12, Items.PRISMARINE_CRYSTALS, 12, true, false, true, true, false, false, false, false),
        new Alien(25, "Quarryback", "IMPACT", 0xA88C4B, 0x76CDBB, 1.55f, 14, Items.EMERALD, 10, false, false, false, false, false, false, false, false),
        new Alien(26, "Galeplate", "WIND", 0x667F67, 0xE9D7A5, 1.40f, 14, Items.FEATHER, 32, true, false, false, false, false, false, false, false),
        new Alien(27, "Furnaceborn", "FIRE", 0x45464B, 0xE88966, 1.32f, 16, Items.MAGMA_BLOCK, 16, true, true, false, false, false, false, false, false),
        new Alien(28, "Chronoscale", "SONIC", 0x947142, 0x81B1D7, 1.28f, 14, Items.CLOCK, 4, false, false, false, false, true, false, false, false),
        new Alien(29, "Voltspine", "LIGHTNING", 0x355D5B, 0xC9E66E, 1.15f, 16, Items.EMERALD, 16, false, false, false, false, true, true, false, false),
        new Alien(30, "Brickmaw", "CRYSTAL", 0xB65362, 0xA691D2, 1.42f, 16, Items.TERRACOTTA, 32, false, false, false, false, false, false, false, false),
        new Alien(31, "Gravemantle", "GRAVITY", 0x66544B, 0x8BE1D2, 2.20f, 18, Items.OBSIDIAN, 16, false, false, false, false, false, false, false, true),
        new Alien(32, "Springtalon", "IMPACT", 0x6A8E54, 0xF0D86F, 1.10f, 14, Items.RABBIT_FOOT, 4, false, false, false, false, true, true, false, false),
        new Alien(33, "Sunburrow", "FIRE", 0xC6A84A, 0x709CCB, 0.45f, 12, Items.GUNPOWDER, 24, false, false, false, false, true, false, false, false),
        new Alien(34, "Dreammoth", "WIND", 0xC879A1, 0x91D8DF, 0.40f, 12, Items.PHANTOM_MEMBRANE, 6, true, false, false, false, false, false, true, false),
        new Alien(35, "Tunneltuft", "IMPACT", 0x806744, 0xA9D382, 0.72f, 14, Items.DIAMOND, 4, false, false, false, false, false, false, false, false),
        new Alien(36, "Aegishell", "IMPACT", 0x8E7953, 0xC89FD1, 0.80f, 24, Items.DIAMOND, 6, false, false, false, false, false, false, false, false),
        new Alien(37, "Talonrush", "BEAST", 0x795E50, 0x8FD5D2, 1.30f, 18, Items.DIAMOND, 8, false, false, false, false, true, true, false, false),
        new Alien(38, "Starflare", "COSMIC", 0x6EA965, 0xF1A5D1, 1.85f, 24, Items.NETHER_STAR, 1, true, true, false, false, true, false, true, false),
        new Alien(39, "Nullstar", "COSMIC", 0x24283A, 0xE4D78A, 1.35f, 40, Items.NETHERITE_INGOT, 4, true, true, true, true, true, true, true, true)
    };
}
