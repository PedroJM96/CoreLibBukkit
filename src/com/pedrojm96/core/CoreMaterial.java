package com.pedrojm96.core;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Contiene los metodos para usar los materiales que sean compatible en multiples versiones en el servidor de minecraft implementando la api de bukkt/spigot.
 * 
 * @author PedroJM96
 * @version 1.4 29-10-2022
 *
 */
public class CoreMaterial {
  
  private static Map<Integer, String> idpre113 = new HashMap<>();
  private static Map<Integer, String> idpos113 = new HashMap<>();
  /**
   * Alias de materiales legacy (1.8–1.12 / 1.20.2) a nombres modernos (1.13–26.4+).
   * <p>
   * Nota sobre {@code GRASS}: en configuraciones legacy se mapea a {@code GRASS_BLOCK}
   * (bloque de cesped). Para hierba en 1.20.3–26.4+, use {@code SHORT_GRASS} explicitamente.
   */
  private static final Map<String, String[]> LEGACY_MATERIAL_ALIASES = new HashMap<>();

  static {
    LEGACY_MATERIAL_ALIASES.put("SIGN", new String[] { "OAK_SIGN" });
    LEGACY_MATERIAL_ALIASES.put("SIGN_POST", new String[] { "OAK_SIGN" });
    LEGACY_MATERIAL_ALIASES.put("WALL_SIGN", new String[] { "OAK_WALL_SIGN" });
    // GRASS -> GRASS_BLOCK para el bloque legacy (en 1.20.3+ use SHORT_GRASS para hierba).
    LEGACY_MATERIAL_ALIASES.put("GRASS", new String[] { "GRASS_BLOCK", "SHORT_GRASS" });
    LEGACY_MATERIAL_ALIASES.put("LONG_GRASS", new String[] { "SHORT_GRASS", "TALL_GRASS" });
    LEGACY_MATERIAL_ALIASES.put("WATCH", new String[] { "CLOCK" });
    LEGACY_MATERIAL_ALIASES.put("WORKBENCH", new String[] { "CRAFTING_TABLE" });
    LEGACY_MATERIAL_ALIASES.put("WOOD_DOOR", new String[] { "OAK_DOOR" });
    LEGACY_MATERIAL_ALIASES.put("WOODEN_DOOR", new String[] { "OAK_DOOR" });
    LEGACY_MATERIAL_ALIASES.put("WOOD_BUTTON", new String[] { "OAK_BUTTON" });
    LEGACY_MATERIAL_ALIASES.put("WOOD_PLATE", new String[] { "OAK_PRESSURE_PLATE" });
    LEGACY_MATERIAL_ALIASES.put("TRAP_DOOR", new String[] { "OAK_TRAPDOOR" });
    LEGACY_MATERIAL_ALIASES.put("FENCE", new String[] { "OAK_FENCE" });
    LEGACY_MATERIAL_ALIASES.put("FENCE_GATE", new String[] { "OAK_FENCE_GATE" });
    LEGACY_MATERIAL_ALIASES.put("WOOD", new String[] { "OAK_PLANKS" });
    LEGACY_MATERIAL_ALIASES.put("LOG", new String[] { "OAK_LOG" });
    LEGACY_MATERIAL_ALIASES.put("LOG_2", new String[] { "ACACIA_LOG", "DARK_OAK_LOG" });
    LEGACY_MATERIAL_ALIASES.put("LEAVES", new String[] { "OAK_LEAVES" });
    LEGACY_MATERIAL_ALIASES.put("LEAVES_2", new String[] { "ACACIA_LEAVES", "DARK_OAK_LEAVES" });
    LEGACY_MATERIAL_ALIASES.put("SAPLING", new String[] { "OAK_SAPLING" });
    LEGACY_MATERIAL_ALIASES.put("BOAT", new String[] { "OAK_BOAT" });
    LEGACY_MATERIAL_ALIASES.put("SKULL_ITEM", new String[] { "PLAYER_HEAD" });
    LEGACY_MATERIAL_ALIASES.put("SKULL", new String[] { "PLAYER_HEAD" });
    LEGACY_MATERIAL_ALIASES.put("BED", new String[] { "RED_BED" });
    LEGACY_MATERIAL_ALIASES.put("BED_BLOCK", new String[] { "RED_BED" });
    LEGACY_MATERIAL_ALIASES.put("WOOL", new String[] { "WHITE_WOOL" });
    LEGACY_MATERIAL_ALIASES.put("STAINED_GLASS", new String[] { "WHITE_STAINED_GLASS" });
    LEGACY_MATERIAL_ALIASES.put("STAINED_GLASS_PANE", new String[] { "WHITE_STAINED_GLASS_PANE" });
    LEGACY_MATERIAL_ALIASES.put("STAINED_CLAY", new String[] { "WHITE_TERRACOTTA", "TERRACOTTA" });
    LEGACY_MATERIAL_ALIASES.put("HARD_CLAY", new String[] { "TERRACOTTA" });
    LEGACY_MATERIAL_ALIASES.put("THIN_GLASS", new String[] { "GLASS_PANE" });
    LEGACY_MATERIAL_ALIASES.put("EXP_BOTTLE", new String[] { "EXPERIENCE_BOTTLE" });
    LEGACY_MATERIAL_ALIASES.put("FIREWORK", new String[] { "FIREWORK_ROCKET" });
    LEGACY_MATERIAL_ALIASES.put("FIREWORK_CHARGE", new String[] { "FIREWORK_STAR" });
    LEGACY_MATERIAL_ALIASES.put("BOOK_AND_QUILL", new String[] { "WRITABLE_BOOK" });
    LEGACY_MATERIAL_ALIASES.put("EYE_OF_ENDER", new String[] { "ENDER_EYE" });
    LEGACY_MATERIAL_ALIASES.put("SULPHUR", new String[] { "GUNPOWDER" });
    LEGACY_MATERIAL_ALIASES.put("ENCHANTMENT_TABLE", new String[] { "ENCHANTING_TABLE" });
    LEGACY_MATERIAL_ALIASES.put("COMMAND", new String[] { "COMMAND_BLOCK" });
    LEGACY_MATERIAL_ALIASES.put("SOIL", new String[] { "FARMLAND" });
    LEGACY_MATERIAL_ALIASES.put("WATER_LILY", new String[] { "LILY_PAD" });
    LEGACY_MATERIAL_ALIASES.put("WEB", new String[] { "COBWEB" });
    LEGACY_MATERIAL_ALIASES.put("MOB_SPAWNER", new String[] { "SPAWNER" });
    LEGACY_MATERIAL_ALIASES.put("IRON_FENCE", new String[] { "IRON_BARS" });
    LEGACY_MATERIAL_ALIASES.put("NETHER_FENCE", new String[] { "NETHER_BRICK_FENCE" });
    LEGACY_MATERIAL_ALIASES.put("REDSTONE_TORCH_ON", new String[] { "REDSTONE_TORCH" });
    LEGACY_MATERIAL_ALIASES.put("DIODE", new String[] { "REPEATER" });
    LEGACY_MATERIAL_ALIASES.put("REDSTONE_COMPARATOR", new String[] { "COMPARATOR" });
    LEGACY_MATERIAL_ALIASES.put("GOLD_SWORD", new String[] { "GOLDEN_SWORD" });
    LEGACY_MATERIAL_ALIASES.put("GOLD_PICKAXE", new String[] { "GOLDEN_PICKAXE" });
    LEGACY_MATERIAL_ALIASES.put("GOLD_AXE", new String[] { "GOLDEN_AXE" });
    LEGACY_MATERIAL_ALIASES.put("GOLD_SPADE", new String[] { "GOLDEN_SHOVEL" });
    LEGACY_MATERIAL_ALIASES.put("GOLD_HOE", new String[] { "GOLDEN_HOE" });
    LEGACY_MATERIAL_ALIASES.put("GOLD_HELMET", new String[] { "GOLDEN_HELMET" });
    LEGACY_MATERIAL_ALIASES.put("GOLD_CHESTPLATE", new String[] { "GOLDEN_CHESTPLATE" });
    LEGACY_MATERIAL_ALIASES.put("GOLD_LEGGINGS", new String[] { "GOLDEN_LEGGINGS" });
    LEGACY_MATERIAL_ALIASES.put("GOLD_BOOTS", new String[] { "GOLDEN_BOOTS" });
    LEGACY_MATERIAL_ALIASES.put("WOOD_SWORD", new String[] { "WOODEN_SWORD" });
    LEGACY_MATERIAL_ALIASES.put("WOOD_PICKAXE", new String[] { "WOODEN_PICKAXE" });
    LEGACY_MATERIAL_ALIASES.put("WOOD_AXE", new String[] { "WOODEN_AXE" });
    LEGACY_MATERIAL_ALIASES.put("WOOD_SPADE", new String[] { "WOODEN_SHOVEL" });
    LEGACY_MATERIAL_ALIASES.put("WOOD_HOE", new String[] { "WOODEN_HOE" });
    LEGACY_MATERIAL_ALIASES.put("STONE_SPADE", new String[] { "STONE_SHOVEL" });
    LEGACY_MATERIAL_ALIASES.put("IRON_SPADE", new String[] { "IRON_SHOVEL" });
    LEGACY_MATERIAL_ALIASES.put("DIAMOND_SPADE", new String[] { "DIAMOND_SHOVEL" });
    LEGACY_MATERIAL_ALIASES.put("TOTEM", new String[] { "TOTEM_OF_UNDYING" });
  }
  
  static {
    idpre113.put(Integer.valueOf(0), "AIR");
    idpre113.put(Integer.valueOf(1), "STONE");
    idpre113.put(Integer.valueOf(2), "GRASS");
    idpre113.put(Integer.valueOf(3), "DIRT");
    idpre113.put(Integer.valueOf(4), "COBBLESTONE");
    idpre113.put(Integer.valueOf(5), "WOOD");
    idpre113.put(Integer.valueOf(6), "SAPLING");
    idpre113.put(Integer.valueOf(7), "BEDROCK");
    idpre113.put(Integer.valueOf(8), "WATER");
    idpre113.put(Integer.valueOf(9), "STATIONARY_WATER");
    idpre113.put(Integer.valueOf(10), "LAVA");
    idpre113.put(Integer.valueOf(11), "STATIONARY_LAVA");
    idpre113.put(Integer.valueOf(12), "SAND");
    idpre113.put(Integer.valueOf(13), "GRAVEL");
    idpre113.put(Integer.valueOf(14), "GOLD_ORE");
    idpre113.put(Integer.valueOf(15), "IRON_ORE");
    idpre113.put(Integer.valueOf(16), "COAL_ORE");
    idpre113.put(Integer.valueOf(17), "LOG");
    idpre113.put(Integer.valueOf(18), "LEAVES");
    idpre113.put(Integer.valueOf(19), "SPONGE");
    idpre113.put(Integer.valueOf(20), "GLASS");
    idpre113.put(Integer.valueOf(21), "LAPIS_ORE");
    idpre113.put(Integer.valueOf(22), "LAPIS_BLOCK");
    idpre113.put(Integer.valueOf(23), "DISPENSER");
    idpre113.put(Integer.valueOf(24), "SANDSTONE");
    idpre113.put(Integer.valueOf(25), "NOTE_BLOCK");
    idpre113.put(Integer.valueOf(26), "BED_BLOCK");
    idpre113.put(Integer.valueOf(27), "POWERED_RAIL");
    idpre113.put(Integer.valueOf(28), "DETECTOR_RAIL");
    idpre113.put(Integer.valueOf(29), "PISTON_STICKY_BASE");
    idpre113.put(Integer.valueOf(30), "WEB");
    idpre113.put(Integer.valueOf(31), "LONG_GRASS");
    idpre113.put(Integer.valueOf(32), "DEAD_BUSH");
    idpre113.put(Integer.valueOf(33), "PISTON_BASE");
    idpre113.put(Integer.valueOf(34), "PISTON_EXTENSION");
    idpre113.put(Integer.valueOf(35), "WOOL");
    idpre113.put(Integer.valueOf(36), "PISTON_MOVING_PIECE");
    idpre113.put(Integer.valueOf(37), "YELLOW_FLOWER");
    idpre113.put(Integer.valueOf(38), "RED_ROSE");
    idpre113.put(Integer.valueOf(39), "BROWN_MUSHROOM");
    idpre113.put(Integer.valueOf(40), "RED_MUSHROOM");
    idpre113.put(Integer.valueOf(41), "GOLD_BLOCK");
    idpre113.put(Integer.valueOf(42), "IRON_BLOCK");
    idpre113.put(Integer.valueOf(43), "DOUBLE_STEP");
    idpre113.put(Integer.valueOf(44), "STEP");
    idpre113.put(Integer.valueOf(45), "BRICK");
    idpre113.put(Integer.valueOf(46), "TNT");
    idpre113.put(Integer.valueOf(47), "BOOKSHELF");
    idpre113.put(Integer.valueOf(48), "MOSSY_COBBLESTONE");
    idpre113.put(Integer.valueOf(49), "OBSIDIAN");
    idpre113.put(Integer.valueOf(50), "TORCH");
    idpre113.put(Integer.valueOf(51), "FIRE");
    idpre113.put(Integer.valueOf(52), "MOB_SPAWNER");
    idpre113.put(Integer.valueOf(53), "WOOD_STAIRS");
    idpre113.put(Integer.valueOf(54), "CHEST");
    idpre113.put(Integer.valueOf(55), "REDSTONE_WIRE");
    idpre113.put(Integer.valueOf(56), "DIAMOND_ORE");
    idpre113.put(Integer.valueOf(57), "DIAMOND_BLOCK");
    idpre113.put(Integer.valueOf(58), "WORKBENCH");
    idpre113.put(Integer.valueOf(59), "CROPS");
    idpre113.put(Integer.valueOf(60), "SOIL");
    idpre113.put(Integer.valueOf(61), "FURNACE");
    idpre113.put(Integer.valueOf(62), "BURNING_FURNACE");
    idpre113.put(Integer.valueOf(63), "SIGN_POST");
    idpre113.put(Integer.valueOf(64), "WOODEN_DOOR");
    idpre113.put(Integer.valueOf(65), "LADDER");
    idpre113.put(Integer.valueOf(66), "RAILS");
    idpre113.put(Integer.valueOf(67), "COBBLESTONE_STAIRS");
    idpre113.put(Integer.valueOf(68), "WALL_SIGN");
    idpre113.put(Integer.valueOf(69), "LEVER");
    idpre113.put(Integer.valueOf(70), "STONE_PLATE");
    idpre113.put(Integer.valueOf(71), "IRON_DOOR_BLOCK");
    idpre113.put(Integer.valueOf(72), "WOOD_PLATE");
    idpre113.put(Integer.valueOf(73), "REDSTONE_ORE");
    idpre113.put(Integer.valueOf(74), "GLOWING_REDSTONE_ORE");
    idpre113.put(Integer.valueOf(75), "REDSTONE_TORCH_OFF");
    idpre113.put(Integer.valueOf(76), "REDSTONE_TORCH_ON");
    idpre113.put(Integer.valueOf(77), "STONE_BUTTON");
    idpre113.put(Integer.valueOf(78), "SNOW");
    idpre113.put(Integer.valueOf(79), "ICE");
    idpre113.put(Integer.valueOf(80), "SNOW_BLOCK");
    idpre113.put(Integer.valueOf(81), "CACTUS");
    idpre113.put(Integer.valueOf(82), "CLAY");
    idpre113.put(Integer.valueOf(83), "SUGAR_CANE_BLOCK");
    idpre113.put(Integer.valueOf(84), "JUKEBOX");
    idpre113.put(Integer.valueOf(85), "FENCE");
    idpre113.put(Integer.valueOf(86), "PUMPKIN");
    idpre113.put(Integer.valueOf(87), "NETHERRACK");
    idpre113.put(Integer.valueOf(88), "SOUL_SAND");
    idpre113.put(Integer.valueOf(89), "GLOWSTONE");
    idpre113.put(Integer.valueOf(90), "PORTAL");
    idpre113.put(Integer.valueOf(91), "JACK_O_LANTERN");
    idpre113.put(Integer.valueOf(92), "CAKE_BLOCK");
    idpre113.put(Integer.valueOf(93), "DIODE_BLOCK_OFF");
    idpre113.put(Integer.valueOf(94), "DIODE_BLOCK_ON");
    idpre113.put(Integer.valueOf(95), "STAINED_GLASS");
    idpre113.put(Integer.valueOf(96), "TRAP_DOOR");
    idpre113.put(Integer.valueOf(97), "MONSTER_EGGS");
    idpre113.put(Integer.valueOf(98), "SMOOTH_BRICK");
    idpre113.put(Integer.valueOf(99), "HUGE_MUSHROOM_1");
    idpre113.put(Integer.valueOf(100), "HUGE_MUSHROOM_2");
    idpre113.put(Integer.valueOf(101), "IRON_FENCE");
    idpre113.put(Integer.valueOf(102), "THIN_GLASS");
    idpre113.put(Integer.valueOf(103), "MELON_BLOCK");
    idpre113.put(Integer.valueOf(104), "PUMPKIN_STEM");
    idpre113.put(Integer.valueOf(105), "MELON_STEM");
    idpre113.put(Integer.valueOf(106), "VINE");
    idpre113.put(Integer.valueOf(107), "FENCE_GATE");
    idpre113.put(Integer.valueOf(108), "BRICK_STAIRS");
    idpre113.put(Integer.valueOf(109), "SMOOTH_STAIRS");
    idpre113.put(Integer.valueOf(110), "MYCEL");
    idpre113.put(Integer.valueOf(111), "WATER_LILY");
    idpre113.put(Integer.valueOf(112), "NETHER_BRICK");
    idpre113.put(Integer.valueOf(113), "NETHER_FENCE");
    idpre113.put(Integer.valueOf(114), "NETHER_BRICK_STAIRS");
    idpre113.put(Integer.valueOf(115), "NETHER_WARTS");
    idpre113.put(Integer.valueOf(116), "ENCHANTMENT_TABLE");
    idpre113.put(Integer.valueOf(117), "BREWING_STAND");
    idpre113.put(Integer.valueOf(118), "CAULDRON");
    idpre113.put(Integer.valueOf(119), "ENDER_PORTAL");
    idpre113.put(Integer.valueOf(120), "ENDER_PORTAL_FRAME");
    idpre113.put(Integer.valueOf(121), "ENDER_STONE");
    idpre113.put(Integer.valueOf(122), "DRAGON_EGG");
    idpre113.put(Integer.valueOf(123), "REDSTONE_LAMP_OFF");
    idpre113.put(Integer.valueOf(124), "REDSTONE_LAMP_ON");
    idpre113.put(Integer.valueOf(125), "WOOD_DOUBLE_STEP");
    idpre113.put(Integer.valueOf(126), "WOOD_STEP");
    idpre113.put(Integer.valueOf(127), "COCOA");
    idpre113.put(Integer.valueOf(128), "SANDSTONE_STAIRS");
    idpre113.put(Integer.valueOf(129), "EMERALD_ORE");
    idpre113.put(Integer.valueOf(130), "ENDER_CHEST");
    idpre113.put(Integer.valueOf(131), "TRIPWIRE_HOOK");
    idpre113.put(Integer.valueOf(132), "TRIPWIRE");
    idpre113.put(Integer.valueOf(133), "EMERALD_BLOCK");
    idpre113.put(Integer.valueOf(134), "SPRUCE_WOOD_STAIRS");
    idpre113.put(Integer.valueOf(135), "BIRCH_WOOD_STAIRS");
    idpre113.put(Integer.valueOf(136), "JUNGLE_WOOD_STAIRS");
    idpre113.put(Integer.valueOf(137), "COMMAND");
    idpre113.put(Integer.valueOf(138), "BEACON");
    idpre113.put(Integer.valueOf(139), "COBBLE_WALL");
    idpre113.put(Integer.valueOf(140), "FLOWER_POT");
    idpre113.put(Integer.valueOf(141), "CARROT");
    idpre113.put(Integer.valueOf(142), "POTATO");
    idpre113.put(Integer.valueOf(143), "WOOD_BUTTON");
    idpre113.put(Integer.valueOf(144), "SKULL");
    idpre113.put(Integer.valueOf(145), "ANVIL");
    idpre113.put(Integer.valueOf(146), "TRAPPED_CHEST");
    idpre113.put(Integer.valueOf(147), "GOLD_PLATE");
    idpre113.put(Integer.valueOf(148), "IRON_PLATE");
    idpre113.put(Integer.valueOf(149), "REDSTONE_COMPARATOR_OFF");
    idpre113.put(Integer.valueOf(150), "REDSTONE_COMPARATOR_ON");
    idpre113.put(Integer.valueOf(151), "DAYLIGHT_DETECTOR");
    idpre113.put(Integer.valueOf(152), "REDSTONE_BLOCK");
    idpre113.put(Integer.valueOf(153), "QUARTZ_ORE");
    idpre113.put(Integer.valueOf(154), "HOPPER");
    idpre113.put(Integer.valueOf(155), "QUARTZ_BLOCK");
    idpre113.put(Integer.valueOf(156), "QUARTZ_STAIRS");
    idpre113.put(Integer.valueOf(157), "ACTIVATOR_RAIL");
    idpre113.put(Integer.valueOf(158), "DROPPER");
    idpre113.put(Integer.valueOf(159), "STAINED_CLAY");
    idpre113.put(Integer.valueOf(160), "STAINED_GLASS_PANE");
    idpre113.put(Integer.valueOf(161), "LEAVES_2");
    idpre113.put(Integer.valueOf(162), "LOG_2");
    idpre113.put(Integer.valueOf(163), "ACACIA_STAIRS");
    idpre113.put(Integer.valueOf(164), "DARK_OAK_STAIRS");
    idpre113.put(Integer.valueOf(165), "SLIME_BLOCK");
    idpre113.put(Integer.valueOf(166), "BARRIER");
    idpre113.put(Integer.valueOf(167), "IRON_TRAPDOOR");
    idpre113.put(Integer.valueOf(168), "PRISMARINE");
    idpre113.put(Integer.valueOf(169), "SEA_LANTERN");
    idpre113.put(Integer.valueOf(170), "HAY_BLOCK");
    idpre113.put(Integer.valueOf(171), "CARPET");
    idpre113.put(Integer.valueOf(172), "HARD_CLAY");
    idpre113.put(Integer.valueOf(173), "COAL_BLOCK");
    idpre113.put(Integer.valueOf(174), "PACKED_ICE");
    idpre113.put(Integer.valueOf(175), "DOUBLE_PLANT");
    idpre113.put(Integer.valueOf(176), "STANDING_BANNER");
    idpre113.put(Integer.valueOf(177), "WALL_BANNER");
    idpre113.put(Integer.valueOf(178), "DAYLIGHT_DETECTOR_INVERTED");
    idpre113.put(Integer.valueOf(179), "RED_SANDSTONE");
    idpre113.put(Integer.valueOf(180), "RED_SANDSTONE_STAIRS");
    idpre113.put(Integer.valueOf(181), "DOUBLE_STONE_SLAB2");
    idpre113.put(Integer.valueOf(182), "STONE_SLAB2");
    idpre113.put(Integer.valueOf(183), "SPRUCE_FENCE_GATE");
    idpre113.put(Integer.valueOf(184), "BIRCH_FENCE_GATE");
    idpre113.put(Integer.valueOf(185), "JUNGLE_FENCE_GATE");
    idpre113.put(Integer.valueOf(186), "DARK_OAK_FENCE_GATE");
    idpre113.put(Integer.valueOf(187), "ACACIA_FENCE_GATE");
    idpre113.put(Integer.valueOf(188), "SPRUCE_FENCE");
    idpre113.put(Integer.valueOf(189), "BIRCH_FENCE");
    idpre113.put(Integer.valueOf(190), "JUNGLE_FENCE");
    idpre113.put(Integer.valueOf(191), "DARK_OAK_FENCE");
    idpre113.put(Integer.valueOf(192), "ACACIA_FENCE");
    idpre113.put(Integer.valueOf(193), "SPRUCE_DOOR");
    idpre113.put(Integer.valueOf(194), "BIRCH_DOOR");
    idpre113.put(Integer.valueOf(195), "JUNGLE_DOOR");
    idpre113.put(Integer.valueOf(196), "ACACIA_DOOR");
    idpre113.put(Integer.valueOf(197), "DARK_OAK_DOOR");
    idpre113.put(Integer.valueOf(198), "END_ROD");
    idpre113.put(Integer.valueOf(199), "CHORUS_PLANT");
    idpre113.put(Integer.valueOf(200), "CHORUS_FLOWER");
    idpre113.put(Integer.valueOf(201), "PURPUR_BLOCK");
    idpre113.put(Integer.valueOf(202), "PURPUR_PILLAR");
    idpre113.put(Integer.valueOf(203), "PURPUR_STAIRS");
    idpre113.put(Integer.valueOf(204), "PURPUR_DOUBLE_SLAB");
    idpre113.put(Integer.valueOf(205), "PURPUR_SLAB");
    idpre113.put(Integer.valueOf(206), "END_BRICKS");
    idpre113.put(Integer.valueOf(207), "BEETROOT_BLOCK");
    idpre113.put(Integer.valueOf(208), "GRASS_PATH");
    idpre113.put(Integer.valueOf(209), "END_GATEWAY");
    idpre113.put(Integer.valueOf(210), "COMMAND_REPEATING");
    idpre113.put(Integer.valueOf(211), "COMMAND_CHAIN");
    idpre113.put(Integer.valueOf(212), "FROSTED_ICE");
    idpre113.put(Integer.valueOf(213), "MAGMA");
    idpre113.put(Integer.valueOf(214), "NETHER_WART_BLOCK");
    idpre113.put(Integer.valueOf(215), "RED_NETHER_BRICK");
    idpre113.put(Integer.valueOf(216), "BONE_BLOCK");
    idpre113.put(Integer.valueOf(217), "STRUCTURE_VOID");
    idpre113.put(Integer.valueOf(218), "OBSERVER");
    idpre113.put(Integer.valueOf(219), "WHITE_SHULKER_BOX");
    idpre113.put(Integer.valueOf(220), "ORANGE_SHULKER_BOX");
    idpre113.put(Integer.valueOf(221), "MAGENTA_SHULKER_BOX");
    idpre113.put(Integer.valueOf(222), "LIGHT_BLUE_SHULKER_BOX");
    idpre113.put(Integer.valueOf(223), "YELLOW_SHULKER_BOX");
    idpre113.put(Integer.valueOf(224), "LIME_SHULKER_BOX");
    idpre113.put(Integer.valueOf(225), "PINK_SHULKER_BOX");
    idpre113.put(Integer.valueOf(226), "GRAY_SHULKER_BOX");
    idpre113.put(Integer.valueOf(227), "SILVER_SHULKER_BOX");
    idpre113.put(Integer.valueOf(228), "CYAN_SHULKER_BOX");
    idpre113.put(Integer.valueOf(229), "PURPLE_SHULKER_BOX");
    idpre113.put(Integer.valueOf(230), "BLUE_SHULKER_BOX");
    idpre113.put(Integer.valueOf(231), "BROWN_SHULKER_BOX");
    idpre113.put(Integer.valueOf(232), "GREEN_SHULKER_BOX");
    idpre113.put(Integer.valueOf(233), "RED_SHULKER_BOX");
    idpre113.put(Integer.valueOf(234), "BLACK_SHULKER_BOX");
    idpre113.put(Integer.valueOf(235), "WHITE_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(236), "ORANGE_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(237), "MAGENTA_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(238), "LIGHT_BLUE_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(239), "YELLOW_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(240), "LIME_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(241), "PINK_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(242), "GRAY_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(243), "SILVER_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(244), "CYAN_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(245), "PURPLE_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(246), "BLUE_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(247), "BROWN_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(248), "GREEN_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(249), "RED_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(250), "BLACK_GLAZED_TERRACOTTA");
    idpre113.put(Integer.valueOf(251), "CONCRETE");
    idpre113.put(Integer.valueOf(252), "CONCRETE_POWDER");
    idpre113.put(Integer.valueOf(255), "STRUCTURE_BLOCK");
    idpre113.put(Integer.valueOf(256), "IRON_SPADE");
    idpre113.put(Integer.valueOf(257), "IRON_PICKAXE");
    idpre113.put(Integer.valueOf(258), "IRON_AXE");
    idpre113.put(Integer.valueOf(259), "FLINT_AND_STEEL");
    idpre113.put(Integer.valueOf(260), "APPLE");
    idpre113.put(Integer.valueOf(261), "BOW");
    idpre113.put(Integer.valueOf(262), "ARROW");
    idpre113.put(Integer.valueOf(263), "COAL");
    idpre113.put(Integer.valueOf(264), "DIAMOND");
    idpre113.put(Integer.valueOf(265), "IRON_INGOT");
    idpre113.put(Integer.valueOf(266), "GOLD_INGOT");
    idpre113.put(Integer.valueOf(267), "IRON_SWORD");
    idpre113.put(Integer.valueOf(268), "WOOD_SWORD");
    idpre113.put(Integer.valueOf(269), "WOOD_SPADE");
    idpre113.put(Integer.valueOf(270), "WOOD_PICKAXE");
    idpre113.put(Integer.valueOf(271), "WOOD_AXE");
    idpre113.put(Integer.valueOf(272), "STONE_SWORD");
    idpre113.put(Integer.valueOf(273), "STONE_SPADE");
    idpre113.put(Integer.valueOf(274), "STONE_PICKAXE");
    idpre113.put(Integer.valueOf(275), "STONE_AXE");
    idpre113.put(Integer.valueOf(276), "DIAMOND_SWORD");
    idpre113.put(Integer.valueOf(277), "DIAMOND_SPADE");
    idpre113.put(Integer.valueOf(278), "DIAMOND_PICKAXE");
    idpre113.put(Integer.valueOf(279), "DIAMOND_AXE");
    idpre113.put(Integer.valueOf(280), "STICK");
    idpre113.put(Integer.valueOf(281), "BOWL");
    idpre113.put(Integer.valueOf(282), "MUSHROOM_SOUP");
    idpre113.put(Integer.valueOf(283), "GOLD_SWORD");
    idpre113.put(Integer.valueOf(284), "GOLD_SPADE");
    idpre113.put(Integer.valueOf(285), "GOLD_PICKAXE");
    idpre113.put(Integer.valueOf(286), "GOLD_AXE");
    idpre113.put(Integer.valueOf(287), "STRING");
    idpre113.put(Integer.valueOf(288), "FEATHER");
    idpre113.put(Integer.valueOf(289), "SULPHUR");
    idpre113.put(Integer.valueOf(290), "WOOD_HOE");
    idpre113.put(Integer.valueOf(291), "STONE_HOE");
    idpre113.put(Integer.valueOf(292), "IRON_HOE");
    idpre113.put(Integer.valueOf(293), "DIAMOND_HOE");
    idpre113.put(Integer.valueOf(294), "GOLD_HOE");
    idpre113.put(Integer.valueOf(295), "SEEDS");
    idpre113.put(Integer.valueOf(296), "WHEAT");
    idpre113.put(Integer.valueOf(297), "BREAD");
    idpre113.put(Integer.valueOf(298), "LEATHER_HELMET");
    idpre113.put(Integer.valueOf(299), "LEATHER_CHESTPLATE");
    idpre113.put(Integer.valueOf(300), "LEATHER_LEGGINGS");
    idpre113.put(Integer.valueOf(301), "LEATHER_BOOTS");
    idpre113.put(Integer.valueOf(302), "CHAINMAIL_HELMET");
    idpre113.put(Integer.valueOf(303), "CHAINMAIL_CHESTPLATE");
    idpre113.put(Integer.valueOf(304), "CHAINMAIL_LEGGINGS");
    idpre113.put(Integer.valueOf(305), "CHAINMAIL_BOOTS");
    idpre113.put(Integer.valueOf(306), "IRON_HELMET");
    idpre113.put(Integer.valueOf(307), "IRON_CHESTPLATE");
    idpre113.put(Integer.valueOf(308), "IRON_LEGGINGS");
    idpre113.put(Integer.valueOf(309), "IRON_BOOTS");
    idpre113.put(Integer.valueOf(310), "DIAMOND_HELMET");
    idpre113.put(Integer.valueOf(311), "DIAMOND_CHESTPLATE");
    idpre113.put(Integer.valueOf(312), "DIAMOND_LEGGINGS");
    idpre113.put(Integer.valueOf(313), "DIAMOND_BOOTS");
    idpre113.put(Integer.valueOf(314), "GOLD_HELMET");
    idpre113.put(Integer.valueOf(315), "GOLD_CHESTPLATE");
    idpre113.put(Integer.valueOf(316), "GOLD_LEGGINGS");
    idpre113.put(Integer.valueOf(317), "GOLD_BOOTS");
    idpre113.put(Integer.valueOf(318), "FLINT");
    idpre113.put(Integer.valueOf(319), "PORK");
    idpre113.put(Integer.valueOf(320), "GRILLED_PORK");
    idpre113.put(Integer.valueOf(321), "PAINTING");
    idpre113.put(Integer.valueOf(322), "GOLDEN_APPLE");
    idpre113.put(Integer.valueOf(323), "SIGN");
    idpre113.put(Integer.valueOf(324), "WOOD_DOOR");
    idpre113.put(Integer.valueOf(325), "BUCKET");
    idpre113.put(Integer.valueOf(326), "WATER_BUCKET");
    idpre113.put(Integer.valueOf(327), "LAVA_BUCKET");
    idpre113.put(Integer.valueOf(328), "MINECART");
    idpre113.put(Integer.valueOf(329), "SADDLE");
    idpre113.put(Integer.valueOf(330), "IRON_DOOR");
    idpre113.put(Integer.valueOf(331), "REDSTONE");
    idpre113.put(Integer.valueOf(332), "SNOW_BALL");
    idpre113.put(Integer.valueOf(333), "BOAT");
    idpre113.put(Integer.valueOf(334), "LEATHER");
    idpre113.put(Integer.valueOf(335), "MILK_BUCKET");
    idpre113.put(Integer.valueOf(336), "CLAY_BRICK");
    idpre113.put(Integer.valueOf(337), "CLAY_BALL");
    idpre113.put(Integer.valueOf(338), "SUGAR_CANE");
    idpre113.put(Integer.valueOf(339), "PAPER");
    idpre113.put(Integer.valueOf(340), "BOOK");
    idpre113.put(Integer.valueOf(341), "SLIME_BALL");
    idpre113.put(Integer.valueOf(342), "STORAGE_MINECART");
    idpre113.put(Integer.valueOf(343), "POWERED_MINECART");
    idpre113.put(Integer.valueOf(344), "EGG");
    idpre113.put(Integer.valueOf(345), "COMPASS");
    idpre113.put(Integer.valueOf(346), "FISHING_ROD");
    idpre113.put(Integer.valueOf(347), "WATCH");
    idpre113.put(Integer.valueOf(348), "GLOWSTONE_DUST");
    idpre113.put(Integer.valueOf(349), "RAW_FISH");
    idpre113.put(Integer.valueOf(350), "COOKED_FISH");
    idpre113.put(Integer.valueOf(351), "INK_SACK");
    idpre113.put(Integer.valueOf(352), "BONE");
    idpre113.put(Integer.valueOf(353), "SUGAR");
    idpre113.put(Integer.valueOf(354), "CAKE");
    idpre113.put(Integer.valueOf(355), "BED");
    idpre113.put(Integer.valueOf(356), "DIODE");
    idpre113.put(Integer.valueOf(357), "COOKIE");
    idpre113.put(Integer.valueOf(358), "MAP");
    idpre113.put(Integer.valueOf(359), "SHEARS");
    idpre113.put(Integer.valueOf(360), "MELON");
    idpre113.put(Integer.valueOf(361), "PUMPKIN_SEEDS");
    idpre113.put(Integer.valueOf(362), "MELON_SEEDS");
    idpre113.put(Integer.valueOf(363), "RAW_BEEF");
    idpre113.put(Integer.valueOf(364), "COOKED_BEEF");
    idpre113.put(Integer.valueOf(365), "RAW_CHICKEN");
    idpre113.put(Integer.valueOf(366), "COOKED_CHICKEN");
    idpre113.put(Integer.valueOf(367), "ROTTEN_FLESH");
    idpre113.put(Integer.valueOf(368), "ENDER_PEARL");
    idpre113.put(Integer.valueOf(369), "BLAZE_ROD");
    idpre113.put(Integer.valueOf(370), "GHAST_TEAR");
    idpre113.put(Integer.valueOf(371), "GOLD_NUGGET");
    idpre113.put(Integer.valueOf(372), "NETHER_STALK");
    idpre113.put(Integer.valueOf(373), "POTION");
    idpre113.put(Integer.valueOf(374), "GLASS_BOTTLE");
    idpre113.put(Integer.valueOf(375), "SPIDER_EYE");
    idpre113.put(Integer.valueOf(376), "FERMENTED_SPIDER_EYE");
    idpre113.put(Integer.valueOf(377), "BLAZE_POWDER");
    idpre113.put(Integer.valueOf(378), "MAGMA_CREAM");
    idpre113.put(Integer.valueOf(379), "BREWING_STAND_ITEM");
    idpre113.put(Integer.valueOf(380), "CAULDRON_ITEM");
    idpre113.put(Integer.valueOf(381), "EYE_OF_ENDER");
    idpre113.put(Integer.valueOf(382), "SPECKLED_MELON");
    idpre113.put(Integer.valueOf(383), "MONSTER_EGG");
    idpre113.put(Integer.valueOf(384), "EXP_BOTTLE");
    idpre113.put(Integer.valueOf(385), "FIREBALL");
    idpre113.put(Integer.valueOf(386), "BOOK_AND_QUILL");
    idpre113.put(Integer.valueOf(387), "WRITTEN_BOOK");
    idpre113.put(Integer.valueOf(388), "EMERALD");
    idpre113.put(Integer.valueOf(389), "ITEM_FRAME");
    idpre113.put(Integer.valueOf(390), "FLOWER_POT_ITEM");
    idpre113.put(Integer.valueOf(391), "CARROT_ITEM");
    idpre113.put(Integer.valueOf(392), "POTATO_ITEM");
    idpre113.put(Integer.valueOf(393), "BAKED_POTATO");
    idpre113.put(Integer.valueOf(394), "POISONOUS_POTATO");
    idpre113.put(Integer.valueOf(395), "EMPTY_MAP");
    idpre113.put(Integer.valueOf(396), "GOLDEN_CARROT");
    idpre113.put(Integer.valueOf(397), "SKULL_ITEM");
    idpre113.put(Integer.valueOf(398), "CARROT_STICK");
    idpre113.put(Integer.valueOf(399), "NETHER_STAR");
    idpre113.put(Integer.valueOf(400), "PUMPKIN_PIE");
    idpre113.put(Integer.valueOf(401), "FIREWORK");
    idpre113.put(Integer.valueOf(402), "FIREWORK_CHARGE");
    idpre113.put(Integer.valueOf(403), "ENCHANTED_BOOK");
    idpre113.put(Integer.valueOf(404), "REDSTONE_COMPARATOR");
    idpre113.put(Integer.valueOf(405), "NETHER_BRICK_ITEM");
    idpre113.put(Integer.valueOf(406), "QUARTZ");
    idpre113.put(Integer.valueOf(407), "EXPLOSIVE_MINECART");
    idpre113.put(Integer.valueOf(408), "HOPPER_MINECART");
    idpre113.put(Integer.valueOf(409), "PRISMARINE_SHARD");
    idpre113.put(Integer.valueOf(410), "PRISMARINE_CRYSTALS");
    idpre113.put(Integer.valueOf(411), "RABBIT");
    idpre113.put(Integer.valueOf(412), "COOKED_RABBIT");
    idpre113.put(Integer.valueOf(413), "RABBIT_STEW");
    idpre113.put(Integer.valueOf(414), "RABBIT_FOOT");
    idpre113.put(Integer.valueOf(415), "RABBIT_HIDE");
    idpre113.put(Integer.valueOf(416), "ARMOR_STAND");
    idpre113.put(Integer.valueOf(417), "IRON_BARDING");
    idpre113.put(Integer.valueOf(418), "GOLD_BARDING");
    idpre113.put(Integer.valueOf(419), "DIAMOND_BARDING");
    idpre113.put(Integer.valueOf(420), "LEASH");
    idpre113.put(Integer.valueOf(421), "NAME_TAG");
    idpre113.put(Integer.valueOf(422), "COMMAND_MINECART");
    idpre113.put(Integer.valueOf(423), "MUTTON");
    idpre113.put(Integer.valueOf(424), "COOKED_MUTTON");
    idpre113.put(Integer.valueOf(425), "BANNER");
    idpre113.put(Integer.valueOf(426), "END_CRYSTAL");
    idpre113.put(Integer.valueOf(427), "SPRUCE_DOOR_ITEM");
    idpre113.put(Integer.valueOf(428), "BIRCH_DOOR_ITEM");
    idpre113.put(Integer.valueOf(429), "JUNGLE_DOOR_ITEM");
    idpre113.put(Integer.valueOf(430), "ACACIA_DOOR_ITEM");
    idpre113.put(Integer.valueOf(431), "DARK_OAK_DOOR_ITEM");
    idpre113.put(Integer.valueOf(432), "CHORUS_FRUIT");
    idpre113.put(Integer.valueOf(433), "CHORUS_FRUIT_POPPED");
    idpre113.put(Integer.valueOf(434), "BEETROOT");
    idpre113.put(Integer.valueOf(435), "BEETROOT_SEEDS");
    idpre113.put(Integer.valueOf(436), "BEETROOT_SOUP");
    idpre113.put(Integer.valueOf(437), "DRAGONS_BREATH");
    idpre113.put(Integer.valueOf(438), "SPLASH_POTION");
    idpre113.put(Integer.valueOf(439), "SPECTRAL_ARROW");
    idpre113.put(Integer.valueOf(440), "TIPPED_ARROW");
    idpre113.put(Integer.valueOf(441), "LINGERING_POTION");
    idpre113.put(Integer.valueOf(442), "SHIELD");
    idpre113.put(Integer.valueOf(443), "ELYTRA");
    idpre113.put(Integer.valueOf(444), "BOAT_SPRUCE");
    idpre113.put(Integer.valueOf(445), "BOAT_BIRCH");
    idpre113.put(Integer.valueOf(446), "BOAT_JUNGLE");
    idpre113.put(Integer.valueOf(447), "BOAT_ACACIA");
    idpre113.put(Integer.valueOf(448), "BOAT_DARK_OAK");
    idpre113.put(Integer.valueOf(449), "TOTEM");
    idpre113.put(Integer.valueOf(450), "SHULKER_SHELL");
    idpre113.put(Integer.valueOf(452), "IRON_NUGGET");
    idpre113.put(Integer.valueOf(453), "KNOWLEDGE_BOOK");
    idpre113.put(Integer.valueOf(2256), "GOLD_RECORD");
    idpre113.put(Integer.valueOf(2257), "GREEN_RECORD");
    idpre113.put(Integer.valueOf(2258), "RECORD_3");
    idpre113.put(Integer.valueOf(2259), "RECORD_4");
    idpre113.put(Integer.valueOf(2260), "RECORD_5");
    idpre113.put(Integer.valueOf(2261), "RECORD_6");
    idpre113.put(Integer.valueOf(2262), "RECORD_7");
    idpre113.put(Integer.valueOf(2263), "RECORD_8");
    idpre113.put(Integer.valueOf(2264), "RECORD_9");
    idpre113.put(Integer.valueOf(2265), "RECORD_10");
    idpre113.put(Integer.valueOf(2266), "RECORD_11");
    idpre113.put(Integer.valueOf(2267), "RECORD_12");
    idpos113.put(Integer.valueOf(0), "LEGACY_AIR");
    idpos113.put(Integer.valueOf(1), "LEGACY_STONE");
    idpos113.put(Integer.valueOf(2), "LEGACY_GRASS");
    idpos113.put(Integer.valueOf(3), "LEGACY_DIRT");
    idpos113.put(Integer.valueOf(4), "LEGACY_COBBLESTONE");
    idpos113.put(Integer.valueOf(5), "LEGACY_WOOD");
    idpos113.put(Integer.valueOf(6), "LEGACY_SAPLING");
    idpos113.put(Integer.valueOf(7), "LEGACY_BEDROCK");
    idpos113.put(Integer.valueOf(8), "LEGACY_WATER");
    idpos113.put(Integer.valueOf(9), "LEGACY_STATIONARY_WATER");
    idpos113.put(Integer.valueOf(10), "LEGACY_LAVA");
    idpos113.put(Integer.valueOf(11), "LEGACY_STATIONARY_LAVA");
    idpos113.put(Integer.valueOf(12), "LEGACY_SAND");
    idpos113.put(Integer.valueOf(13), "LEGACY_GRAVEL");
    idpos113.put(Integer.valueOf(14), "LEGACY_GOLD_ORE");
    idpos113.put(Integer.valueOf(15), "LEGACY_IRON_ORE");
    idpos113.put(Integer.valueOf(16), "LEGACY_COAL_ORE");
    idpos113.put(Integer.valueOf(17), "LEGACY_LOG");
    idpos113.put(Integer.valueOf(18), "LEGACY_LEAVES");
    idpos113.put(Integer.valueOf(19), "LEGACY_SPONGE");
    idpos113.put(Integer.valueOf(20), "LEGACY_GLASS");
    idpos113.put(Integer.valueOf(21), "LEGACY_LAPIS_ORE");
    idpos113.put(Integer.valueOf(22), "LEGACY_LAPIS_BLOCK");
    idpos113.put(Integer.valueOf(23), "LEGACY_DISPENSER");
    idpos113.put(Integer.valueOf(24), "LEGACY_SANDSTONE");
    idpos113.put(Integer.valueOf(25), "LEGACY_NOTE_BLOCK");
    idpos113.put(Integer.valueOf(26), "LEGACY_BED_BLOCK");
    idpos113.put(Integer.valueOf(27), "LEGACY_POWERED_RAIL");
    idpos113.put(Integer.valueOf(28), "LEGACY_DETECTOR_RAIL");
    idpos113.put(Integer.valueOf(29), "LEGACY_PISTON_STICKY_BASE");
    idpos113.put(Integer.valueOf(30), "LEGACY_WEB");
    idpos113.put(Integer.valueOf(31), "LEGACY_LONG_GRASS");
    idpos113.put(Integer.valueOf(32), "LEGACY_DEAD_BUSH");
    idpos113.put(Integer.valueOf(33), "LEGACY_PISTON_BASE");
    idpos113.put(Integer.valueOf(34), "LEGACY_PISTON_EXTENSION");
    idpos113.put(Integer.valueOf(35), "LEGACY_WOOL");
    idpos113.put(Integer.valueOf(36), "LEGACY_PISTON_MOVING_PIECE");
    idpos113.put(Integer.valueOf(37), "LEGACY_YELLOW_FLOWER");
    idpos113.put(Integer.valueOf(38), "LEGACY_RED_ROSE");
    idpos113.put(Integer.valueOf(39), "LEGACY_BROWN_MUSHROOM");
    idpos113.put(Integer.valueOf(40), "LEGACY_RED_MUSHROOM");
    idpos113.put(Integer.valueOf(41), "LEGACY_GOLD_BLOCK");
    idpos113.put(Integer.valueOf(42), "LEGACY_IRON_BLOCK");
    idpos113.put(Integer.valueOf(43), "LEGACY_DOUBLE_STEP");
    idpos113.put(Integer.valueOf(44), "LEGACY_STEP");
    idpos113.put(Integer.valueOf(45), "LEGACY_BRICK");
    idpos113.put(Integer.valueOf(46), "LEGACY_TNT");
    idpos113.put(Integer.valueOf(47), "LEGACY_BOOKSHELF");
    idpos113.put(Integer.valueOf(48), "LEGACY_MOSSY_COBBLESTONE");
    idpos113.put(Integer.valueOf(49), "LEGACY_OBSIDIAN");
    idpos113.put(Integer.valueOf(50), "LEGACY_TORCH");
    idpos113.put(Integer.valueOf(51), "LEGACY_FIRE");
    idpos113.put(Integer.valueOf(52), "LEGACY_MOB_SPAWNER");
    idpos113.put(Integer.valueOf(53), "LEGACY_WOOD_STAIRS");
    idpos113.put(Integer.valueOf(54), "LEGACY_CHEST");
    idpos113.put(Integer.valueOf(55), "LEGACY_REDSTONE_WIRE");
    idpos113.put(Integer.valueOf(56), "LEGACY_DIAMOND_ORE");
    idpos113.put(Integer.valueOf(57), "LEGACY_DIAMOND_BLOCK");
    idpos113.put(Integer.valueOf(58), "LEGACY_WORKBENCH");
    idpos113.put(Integer.valueOf(59), "LEGACY_CROPS");
    idpos113.put(Integer.valueOf(60), "LEGACY_SOIL");
    idpos113.put(Integer.valueOf(61), "LEGACY_FURNACE");
    idpos113.put(Integer.valueOf(62), "LEGACY_BURNING_FURNACE");
    idpos113.put(Integer.valueOf(63), "LEGACY_SIGN_POST");
    idpos113.put(Integer.valueOf(64), "LEGACY_WOODEN_DOOR");
    idpos113.put(Integer.valueOf(65), "LEGACY_LADDER");
    idpos113.put(Integer.valueOf(66), "LEGACY_RAILS");
    idpos113.put(Integer.valueOf(67), "LEGACY_COBBLESTONE_STAIRS");
    idpos113.put(Integer.valueOf(68), "LEGACY_WALL_SIGN");
    idpos113.put(Integer.valueOf(69), "LEGACY_LEVER");
    idpos113.put(Integer.valueOf(70), "LEGACY_STONE_PLATE");
    idpos113.put(Integer.valueOf(71), "LEGACY_IRON_DOOR_BLOCK");
    idpos113.put(Integer.valueOf(72), "LEGACY_WOOD_PLATE");
    idpos113.put(Integer.valueOf(73), "LEGACY_REDSTONE_ORE");
    idpos113.put(Integer.valueOf(74), "LEGACY_GLOWING_REDSTONE_ORE");
    idpos113.put(Integer.valueOf(75), "LEGACY_REDSTONE_TORCH_OFF");
    idpos113.put(Integer.valueOf(76), "LEGACY_REDSTONE_TORCH_ON");
    idpos113.put(Integer.valueOf(77), "LEGACY_STONE_BUTTON");
    idpos113.put(Integer.valueOf(78), "LEGACY_SNOW");
    idpos113.put(Integer.valueOf(79), "LEGACY_ICE");
    idpos113.put(Integer.valueOf(80), "LEGACY_SNOW_BLOCK");
    idpos113.put(Integer.valueOf(81), "LEGACY_CACTUS");
    idpos113.put(Integer.valueOf(82), "LEGACY_CLAY");
    idpos113.put(Integer.valueOf(83), "LEGACY_SUGAR_CANE_BLOCK");
    idpos113.put(Integer.valueOf(84), "LEGACY_JUKEBOX");
    idpos113.put(Integer.valueOf(85), "LEGACY_FENCE");
    idpos113.put(Integer.valueOf(86), "LEGACY_PUMPKIN");
    idpos113.put(Integer.valueOf(87), "LEGACY_NETHERRACK");
    idpos113.put(Integer.valueOf(88), "LEGACY_SOUL_SAND");
    idpos113.put(Integer.valueOf(89), "LEGACY_GLOWSTONE");
    idpos113.put(Integer.valueOf(90), "LEGACY_PORTAL");
    idpos113.put(Integer.valueOf(91), "LEGACY_JACK_O_LANTERN");
    idpos113.put(Integer.valueOf(92), "LEGACY_CAKE_BLOCK");
    idpos113.put(Integer.valueOf(93), "LEGACY_DIODE_BLOCK_OFF");
    idpos113.put(Integer.valueOf(94), "LEGACY_DIODE_BLOCK_ON");
    idpos113.put(Integer.valueOf(95), "LEGACY_STAINED_GLASS");
    idpos113.put(Integer.valueOf(96), "LEGACY_TRAP_DOOR");
    idpos113.put(Integer.valueOf(97), "LEGACY_MONSTER_EGGS");
    idpos113.put(Integer.valueOf(98), "LEGACY_SMOOTH_BRICK");
    idpos113.put(Integer.valueOf(99), "LEGACY_HUGE_MUSHROOM_1");
    idpos113.put(Integer.valueOf(100), "LEGACY_HUGE_MUSHROOM_2");
    idpos113.put(Integer.valueOf(101), "LEGACY_IRON_FENCE");
    idpos113.put(Integer.valueOf(102), "LEGACY_THIN_GLASS");
    idpos113.put(Integer.valueOf(103), "LEGACY_MELON_BLOCK");
    idpos113.put(Integer.valueOf(104), "LEGACY_PUMPKIN_STEM");
    idpos113.put(Integer.valueOf(105), "LEGACY_MELON_STEM");
    idpos113.put(Integer.valueOf(106), "LEGACY_VINE");
    idpos113.put(Integer.valueOf(107), "LEGACY_FENCE_GATE");
    idpos113.put(Integer.valueOf(108), "LEGACY_BRICK_STAIRS");
    idpos113.put(Integer.valueOf(109), "LEGACY_SMOOTH_STAIRS");
    idpos113.put(Integer.valueOf(110), "LEGACY_MYCEL");
    idpos113.put(Integer.valueOf(111), "LEGACY_WATER_LILY");
    idpos113.put(Integer.valueOf(112), "LEGACY_NETHER_BRICK");
    idpos113.put(Integer.valueOf(113), "LEGACY_NETHER_FENCE");
    idpos113.put(Integer.valueOf(114), "LEGACY_NETHER_BRICK_STAIRS");
    idpos113.put(Integer.valueOf(115), "LEGACY_NETHER_WARTS");
    idpos113.put(Integer.valueOf(116), "LEGACY_ENCHANTMENT_TABLE");
    idpos113.put(Integer.valueOf(117), "LEGACY_BREWING_STAND");
    idpos113.put(Integer.valueOf(118), "LEGACY_CAULDRON");
    idpos113.put(Integer.valueOf(119), "LEGACY_ENDER_PORTAL");
    idpos113.put(Integer.valueOf(120), "LEGACY_ENDER_PORTAL_FRAME");
    idpos113.put(Integer.valueOf(121), "LEGACY_ENDER_STONE");
    idpos113.put(Integer.valueOf(122), "LEGACY_DRAGON_EGG");
    idpos113.put(Integer.valueOf(123), "LEGACY_REDSTONE_LAMP_OFF");
    idpos113.put(Integer.valueOf(124), "LEGACY_REDSTONE_LAMP_ON");
    idpos113.put(Integer.valueOf(125), "LEGACY_WOOD_DOUBLE_STEP");
    idpos113.put(Integer.valueOf(126), "LEGACY_WOOD_STEP");
    idpos113.put(Integer.valueOf(127), "LEGACY_COCOA");
    idpos113.put(Integer.valueOf(128), "LEGACY_SANDSTONE_STAIRS");
    idpos113.put(Integer.valueOf(129), "LEGACY_EMERALD_ORE");
    idpos113.put(Integer.valueOf(130), "LEGACY_ENDER_CHEST");
    idpos113.put(Integer.valueOf(131), "LEGACY_TRIPWIRE_HOOK");
    idpos113.put(Integer.valueOf(132), "LEGACY_TRIPWIRE");
    idpos113.put(Integer.valueOf(133), "LEGACY_EMERALD_BLOCK");
    idpos113.put(Integer.valueOf(134), "LEGACY_SPRUCE_WOOD_STAIRS");
    idpos113.put(Integer.valueOf(135), "LEGACY_BIRCH_WOOD_STAIRS");
    idpos113.put(Integer.valueOf(136), "LEGACY_JUNGLE_WOOD_STAIRS");
    idpos113.put(Integer.valueOf(137), "LEGACY_COMMAND");
    idpos113.put(Integer.valueOf(138), "LEGACY_BEACON");
    idpos113.put(Integer.valueOf(139), "LEGACY_COBBLE_WALL");
    idpos113.put(Integer.valueOf(140), "LEGACY_FLOWER_POT");
    idpos113.put(Integer.valueOf(141), "LEGACY_CARROT");
    idpos113.put(Integer.valueOf(142), "LEGACY_POTATO");
    idpos113.put(Integer.valueOf(143), "LEGACY_WOOD_BUTTON");
    idpos113.put(Integer.valueOf(144), "LEGACY_SKULL");
    idpos113.put(Integer.valueOf(145), "LEGACY_ANVIL");
    idpos113.put(Integer.valueOf(146), "LEGACY_TRAPPED_CHEST");
    idpos113.put(Integer.valueOf(147), "LEGACY_GOLD_PLATE");
    idpos113.put(Integer.valueOf(148), "LEGACY_IRON_PLATE");
    idpos113.put(Integer.valueOf(149), "LEGACY_REDSTONE_COMPARATOR_OFF");
    idpos113.put(Integer.valueOf(150), "LEGACY_REDSTONE_COMPARATOR_ON");
    idpos113.put(Integer.valueOf(151), "LEGACY_DAYLIGHT_DETECTOR");
    idpos113.put(Integer.valueOf(152), "LEGACY_REDSTONE_BLOCK");
    idpos113.put(Integer.valueOf(153), "LEGACY_QUARTZ_ORE");
    idpos113.put(Integer.valueOf(154), "LEGACY_HOPPER");
    idpos113.put(Integer.valueOf(155), "LEGACY_QUARTZ_BLOCK");
    idpos113.put(Integer.valueOf(156), "LEGACY_QUARTZ_STAIRS");
    idpos113.put(Integer.valueOf(157), "LEGACY_ACTIVATOR_RAIL");
    idpos113.put(Integer.valueOf(158), "LEGACY_DROPPER");
    idpos113.put(Integer.valueOf(159), "LEGACY_STAINED_CLAY");
    idpos113.put(Integer.valueOf(160), "LEGACY_STAINED_GLASS_PANE");
    idpos113.put(Integer.valueOf(161), "LEGACY_LEAVES_2");
    idpos113.put(Integer.valueOf(162), "LEGACY_LOG_2");
    idpos113.put(Integer.valueOf(163), "LEGACY_ACACIA_STAIRS");
    idpos113.put(Integer.valueOf(164), "LEGACY_DARK_OAK_STAIRS");
    idpos113.put(Integer.valueOf(165), "LEGACY_SLIME_BLOCK");
    idpos113.put(Integer.valueOf(166), "LEGACY_BARRIER");
    idpos113.put(Integer.valueOf(167), "LEGACY_IRON_TRAPDOOR");
    idpos113.put(Integer.valueOf(168), "LEGACY_PRISMARINE");
    idpos113.put(Integer.valueOf(169), "LEGACY_SEA_LANTERN");
    idpos113.put(Integer.valueOf(170), "LEGACY_HAY_BLOCK");
    idpos113.put(Integer.valueOf(171), "LEGACY_CARPET");
    idpos113.put(Integer.valueOf(172), "LEGACY_HARD_CLAY");
    idpos113.put(Integer.valueOf(173), "LEGACY_COAL_BLOCK");
    idpos113.put(Integer.valueOf(174), "LEGACY_PACKED_ICE");
    idpos113.put(Integer.valueOf(175), "LEGACY_DOUBLE_PLANT");
    idpos113.put(Integer.valueOf(176), "LEGACY_STANDING_BANNER");
    idpos113.put(Integer.valueOf(177), "LEGACY_WALL_BANNER");
    idpos113.put(Integer.valueOf(178), "LEGACY_DAYLIGHT_DETECTOR_INVERTED");
    idpos113.put(Integer.valueOf(179), "LEGACY_RED_SANDSTONE");
    idpos113.put(Integer.valueOf(180), "LEGACY_RED_SANDSTONE_STAIRS");
    idpos113.put(Integer.valueOf(181), "LEGACY_DOUBLE_STONE_SLAB2");
    idpos113.put(Integer.valueOf(182), "LEGACY_STONE_SLAB2");
    idpos113.put(Integer.valueOf(183), "LEGACY_SPRUCE_FENCE_GATE");
    idpos113.put(Integer.valueOf(184), "LEGACY_BIRCH_FENCE_GATE");
    idpos113.put(Integer.valueOf(185), "LEGACY_JUNGLE_FENCE_GATE");
    idpos113.put(Integer.valueOf(186), "LEGACY_DARK_OAK_FENCE_GATE");
    idpos113.put(Integer.valueOf(187), "LEGACY_ACACIA_FENCE_GATE");
    idpos113.put(Integer.valueOf(188), "LEGACY_SPRUCE_FENCE");
    idpos113.put(Integer.valueOf(189), "LEGACY_BIRCH_FENCE");
    idpos113.put(Integer.valueOf(190), "LEGACY_JUNGLE_FENCE");
    idpos113.put(Integer.valueOf(191), "LEGACY_DARK_OAK_FENCE");
    idpos113.put(Integer.valueOf(192), "LEGACY_ACACIA_FENCE");
    idpos113.put(Integer.valueOf(193), "LEGACY_SPRUCE_DOOR");
    idpos113.put(Integer.valueOf(194), "LEGACY_BIRCH_DOOR");
    idpos113.put(Integer.valueOf(195), "LEGACY_JUNGLE_DOOR");
    idpos113.put(Integer.valueOf(196), "LEGACY_ACACIA_DOOR");
    idpos113.put(Integer.valueOf(197), "LEGACY_DARK_OAK_DOOR");
    idpos113.put(Integer.valueOf(198), "LEGACY_END_ROD");
    idpos113.put(Integer.valueOf(199), "LEGACY_CHORUS_PLANT");
    idpos113.put(Integer.valueOf(200), "LEGACY_CHORUS_FLOWER");
    idpos113.put(Integer.valueOf(201), "LEGACY_PURPUR_BLOCK");
    idpos113.put(Integer.valueOf(202), "LEGACY_PURPUR_PILLAR");
    idpos113.put(Integer.valueOf(203), "LEGACY_PURPUR_STAIRS");
    idpos113.put(Integer.valueOf(204), "LEGACY_PURPUR_DOUBLE_SLAB");
    idpos113.put(Integer.valueOf(205), "LEGACY_PURPUR_SLAB");
    idpos113.put(Integer.valueOf(206), "LEGACY_END_BRICKS");
    idpos113.put(Integer.valueOf(207), "LEGACY_BEETROOT_BLOCK");
    idpos113.put(Integer.valueOf(208), "LEGACY_GRASS_PATH");
    idpos113.put(Integer.valueOf(209), "LEGACY_END_GATEWAY");
    idpos113.put(Integer.valueOf(210), "LEGACY_COMMAND_REPEATING");
    idpos113.put(Integer.valueOf(211), "LEGACY_COMMAND_CHAIN");
    idpos113.put(Integer.valueOf(212), "LEGACY_FROSTED_ICE");
    idpos113.put(Integer.valueOf(213), "LEGACY_MAGMA");
    idpos113.put(Integer.valueOf(214), "LEGACY_NETHER_WART_BLOCK");
    idpos113.put(Integer.valueOf(215), "LEGACY_RED_NETHER_BRICK");
    idpos113.put(Integer.valueOf(216), "LEGACY_BONE_BLOCK");
    idpos113.put(Integer.valueOf(217), "LEGACY_STRUCTURE_VOID");
    idpos113.put(Integer.valueOf(218), "LEGACY_OBSERVER");
    idpos113.put(Integer.valueOf(219), "LEGACY_WHITE_SHULKER_BOX");
    idpos113.put(Integer.valueOf(220), "LEGACY_ORANGE_SHULKER_BOX");
    idpos113.put(Integer.valueOf(221), "LEGACY_MAGENTA_SHULKER_BOX");
    idpos113.put(Integer.valueOf(222), "LEGACY_LIGHT_BLUE_SHULKER_BOX");
    idpos113.put(Integer.valueOf(223), "LEGACY_YELLOW_SHULKER_BOX");
    idpos113.put(Integer.valueOf(224), "LEGACY_LIME_SHULKER_BOX");
    idpos113.put(Integer.valueOf(225), "LEGACY_PINK_SHULKER_BOX");
    idpos113.put(Integer.valueOf(226), "LEGACY_GRAY_SHULKER_BOX");
    idpos113.put(Integer.valueOf(227), "LEGACY_SILVER_SHULKER_BOX");
    idpos113.put(Integer.valueOf(228), "LEGACY_CYAN_SHULKER_BOX");
    idpos113.put(Integer.valueOf(229), "LEGACY_PURPLE_SHULKER_BOX");
    idpos113.put(Integer.valueOf(230), "LEGACY_BLUE_SHULKER_BOX");
    idpos113.put(Integer.valueOf(231), "LEGACY_BROWN_SHULKER_BOX");
    idpos113.put(Integer.valueOf(232), "LEGACY_GREEN_SHULKER_BOX");
    idpos113.put(Integer.valueOf(233), "LEGACY_RED_SHULKER_BOX");
    idpos113.put(Integer.valueOf(234), "LEGACY_BLACK_SHULKER_BOX");
    idpos113.put(Integer.valueOf(235), "LEGACY_WHITE_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(236), "LEGACY_ORANGE_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(237), "LEGACY_MAGENTA_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(238), "LEGACY_LIGHT_BLUE_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(239), "LEGACY_YELLOW_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(240), "LEGACY_LIME_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(241), "LEGACY_PINK_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(242), "LEGACY_GRAY_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(243), "LEGACY_SILVER_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(244), "LEGACY_CYAN_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(245), "LEGACY_PURPLE_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(246), "LEGACY_BLUE_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(247), "LEGACY_BROWN_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(248), "LEGACY_GREEN_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(249), "LEGACY_RED_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(250), "LEGACY_BLACK_GLAZED_TERRACOTTA");
    idpos113.put(Integer.valueOf(251), "LEGACY_CONCRETE");
    idpos113.put(Integer.valueOf(252), "LEGACY_CONCRETE_POWDER");
    idpos113.put(Integer.valueOf(255), "LEGACY_STRUCTURE_BLOCK");
    idpos113.put(Integer.valueOf(256), "LEGACY_IRON_SPADE");
    idpos113.put(Integer.valueOf(257), "LEGACY_IRON_PICKAXE");
    idpos113.put(Integer.valueOf(258), "LEGACY_IRON_AXE");
    idpos113.put(Integer.valueOf(259), "LEGACY_FLINT_AND_STEEL");
    idpos113.put(Integer.valueOf(260), "LEGACY_APPLE");
    idpos113.put(Integer.valueOf(261), "LEGACY_BOW");
    idpos113.put(Integer.valueOf(262), "LEGACY_ARROW");
    idpos113.put(Integer.valueOf(263), "LEGACY_COAL");
    idpos113.put(Integer.valueOf(264), "LEGACY_DIAMOND");
    idpos113.put(Integer.valueOf(265), "LEGACY_IRON_INGOT");
    idpos113.put(Integer.valueOf(266), "LEGACY_GOLD_INGOT");
    idpos113.put(Integer.valueOf(267), "LEGACY_IRON_SWORD");
    idpos113.put(Integer.valueOf(268), "LEGACY_WOOD_SWORD");
    idpos113.put(Integer.valueOf(269), "LEGACY_WOOD_SPADE");
    idpos113.put(Integer.valueOf(270), "LEGACY_WOOD_PICKAXE");
    idpos113.put(Integer.valueOf(271), "LEGACY_WOOD_AXE");
    idpos113.put(Integer.valueOf(272), "LEGACY_STONE_SWORD");
    idpos113.put(Integer.valueOf(273), "LEGACY_STONE_SPADE");
    idpos113.put(Integer.valueOf(274), "LEGACY_STONE_PICKAXE");
    idpos113.put(Integer.valueOf(275), "LEGACY_STONE_AXE");
    idpos113.put(Integer.valueOf(276), "LEGACY_DIAMOND_SWORD");
    idpos113.put(Integer.valueOf(277), "LEGACY_DIAMOND_SPADE");
    idpos113.put(Integer.valueOf(278), "LEGACY_DIAMOND_PICKAXE");
    idpos113.put(Integer.valueOf(279), "LEGACY_DIAMOND_AXE");
    idpos113.put(Integer.valueOf(280), "LEGACY_STICK");
    idpos113.put(Integer.valueOf(281), "LEGACY_BOWL");
    idpos113.put(Integer.valueOf(282), "LEGACY_MUSHROOM_SOUP");
    idpos113.put(Integer.valueOf(283), "LEGACY_GOLD_SWORD");
    idpos113.put(Integer.valueOf(284), "LEGACY_GOLD_SPADE");
    idpos113.put(Integer.valueOf(285), "LEGACY_GOLD_PICKAXE");
    idpos113.put(Integer.valueOf(286), "LEGACY_GOLD_AXE");
    idpos113.put(Integer.valueOf(287), "LEGACY_STRING");
    idpos113.put(Integer.valueOf(288), "LEGACY_FEATHER");
    idpos113.put(Integer.valueOf(289), "LEGACY_SULPHUR");
    idpos113.put(Integer.valueOf(290), "LEGACY_WOOD_HOE");
    idpos113.put(Integer.valueOf(291), "LEGACY_STONE_HOE");
    idpos113.put(Integer.valueOf(292), "LEGACY_IRON_HOE");
    idpos113.put(Integer.valueOf(293), "LEGACY_DIAMOND_HOE");
    idpos113.put(Integer.valueOf(294), "LEGACY_GOLD_HOE");
    idpos113.put(Integer.valueOf(295), "LEGACY_SEEDS");
    idpos113.put(Integer.valueOf(296), "LEGACY_WHEAT");
    idpos113.put(Integer.valueOf(297), "LEGACY_BREAD");
    idpos113.put(Integer.valueOf(298), "LEGACY_LEATHER_HELMET");
    idpos113.put(Integer.valueOf(299), "LEGACY_LEATHER_CHESTPLATE");
    idpos113.put(Integer.valueOf(300), "LEGACY_LEATHER_LEGGINGS");
    idpos113.put(Integer.valueOf(301), "LEGACY_LEATHER_BOOTS");
    idpos113.put(Integer.valueOf(302), "LEGACY_CHAINMAIL_HELMET");
    idpos113.put(Integer.valueOf(303), "LEGACY_CHAINMAIL_CHESTPLATE");
    idpos113.put(Integer.valueOf(304), "LEGACY_CHAINMAIL_LEGGINGS");
    idpos113.put(Integer.valueOf(305), "LEGACY_CHAINMAIL_BOOTS");
    idpos113.put(Integer.valueOf(306), "LEGACY_IRON_HELMET");
    idpos113.put(Integer.valueOf(307), "LEGACY_IRON_CHESTPLATE");
    idpos113.put(Integer.valueOf(308), "LEGACY_IRON_LEGGINGS");
    idpos113.put(Integer.valueOf(309), "LEGACY_IRON_BOOTS");
    idpos113.put(Integer.valueOf(310), "LEGACY_DIAMOND_HELMET");
    idpos113.put(Integer.valueOf(311), "LEGACY_DIAMOND_CHESTPLATE");
    idpos113.put(Integer.valueOf(312), "LEGACY_DIAMOND_LEGGINGS");
    idpos113.put(Integer.valueOf(313), "LEGACY_DIAMOND_BOOTS");
    idpos113.put(Integer.valueOf(314), "LEGACY_GOLD_HELMET");
    idpos113.put(Integer.valueOf(315), "LEGACY_GOLD_CHESTPLATE");
    idpos113.put(Integer.valueOf(316), "LEGACY_GOLD_LEGGINGS");
    idpos113.put(Integer.valueOf(317), "LEGACY_GOLD_BOOTS");
    idpos113.put(Integer.valueOf(318), "LEGACY_FLINT");
    idpos113.put(Integer.valueOf(319), "LEGACY_PORK");
    idpos113.put(Integer.valueOf(320), "LEGACY_GRILLED_PORK");
    idpos113.put(Integer.valueOf(321), "LEGACY_PAINTING");
    idpos113.put(Integer.valueOf(322), "LEGACY_GOLDEN_APPLE");
    idpos113.put(Integer.valueOf(323), "LEGACY_SIGN");
    idpos113.put(Integer.valueOf(324), "LEGACY_WOOD_DOOR");
    idpos113.put(Integer.valueOf(325), "LEGACY_BUCKET");
    idpos113.put(Integer.valueOf(326), "LEGACY_WATER_BUCKET");
    idpos113.put(Integer.valueOf(327), "LEGACY_LAVA_BUCKET");
    idpos113.put(Integer.valueOf(328), "LEGACY_MINECART");
    idpos113.put(Integer.valueOf(329), "LEGACY_SADDLE");
    idpos113.put(Integer.valueOf(330), "LEGACY_IRON_DOOR");
    idpos113.put(Integer.valueOf(331), "LEGACY_REDSTONE");
    idpos113.put(Integer.valueOf(332), "LEGACY_SNOW_BALL");
    idpos113.put(Integer.valueOf(333), "LEGACY_BOAT");
    idpos113.put(Integer.valueOf(334), "LEGACY_LEATHER");
    idpos113.put(Integer.valueOf(335), "LEGACY_MILK_BUCKET");
    idpos113.put(Integer.valueOf(336), "LEGACY_CLAY_BRICK");
    idpos113.put(Integer.valueOf(337), "LEGACY_CLAY_BALL");
    idpos113.put(Integer.valueOf(338), "LEGACY_SUGAR_CANE");
    idpos113.put(Integer.valueOf(339), "LEGACY_PAPER");
    idpos113.put(Integer.valueOf(340), "LEGACY_BOOK");
    idpos113.put(Integer.valueOf(341), "LEGACY_SLIME_BALL");
    idpos113.put(Integer.valueOf(342), "LEGACY_STORAGE_MINECART");
    idpos113.put(Integer.valueOf(343), "LEGACY_POWERED_MINECART");
    idpos113.put(Integer.valueOf(344), "LEGACY_EGG");
    idpos113.put(Integer.valueOf(345), "LEGACY_COMPASS");
    idpos113.put(Integer.valueOf(346), "LEGACY_FISHING_ROD");
    idpos113.put(Integer.valueOf(347), "LEGACY_WATCH");
    idpos113.put(Integer.valueOf(348), "LEGACY_GLOWSTONE_DUST");
    idpos113.put(Integer.valueOf(349), "LEGACY_RAW_FISH");
    idpos113.put(Integer.valueOf(350), "LEGACY_COOKED_FISH");
    idpos113.put(Integer.valueOf(351), "LEGACY_INK_SACK");
    idpos113.put(Integer.valueOf(352), "LEGACY_BONE");
    idpos113.put(Integer.valueOf(353), "LEGACY_SUGAR");
    idpos113.put(Integer.valueOf(354), "LEGACY_CAKE");
    idpos113.put(Integer.valueOf(355), "LEGACY_BED");
    idpos113.put(Integer.valueOf(356), "LEGACY_DIODE");
    idpos113.put(Integer.valueOf(357), "LEGACY_COOKIE");
    idpos113.put(Integer.valueOf(358), "LEGACY_MAP");
    idpos113.put(Integer.valueOf(359), "LEGACY_SHEARS");
    idpos113.put(Integer.valueOf(360), "LEGACY_MELON");
    idpos113.put(Integer.valueOf(361), "LEGACY_PUMPKIN_SEEDS");
    idpos113.put(Integer.valueOf(362), "LEGACY_MELON_SEEDS");
    idpos113.put(Integer.valueOf(363), "LEGACY_RAW_BEEF");
    idpos113.put(Integer.valueOf(364), "LEGACY_COOKED_BEEF");
    idpos113.put(Integer.valueOf(365), "LEGACY_RAW_CHICKEN");
    idpos113.put(Integer.valueOf(366), "LEGACY_COOKED_CHICKEN");
    idpos113.put(Integer.valueOf(367), "LEGACY_ROTTEN_FLESH");
    idpos113.put(Integer.valueOf(368), "LEGACY_ENDER_PEARL");
    idpos113.put(Integer.valueOf(369), "LEGACY_BLAZE_ROD");
    idpos113.put(Integer.valueOf(370), "LEGACY_GHAST_TEAR");
    idpos113.put(Integer.valueOf(371), "LEGACY_GOLD_NUGGET");
    idpos113.put(Integer.valueOf(372), "LEGACY_NETHER_STALK");
    idpos113.put(Integer.valueOf(373), "LEGACY_POTION");
    idpos113.put(Integer.valueOf(374), "LEGACY_GLASS_BOTTLE");
    idpos113.put(Integer.valueOf(375), "LEGACY_SPIDER_EYE");
    idpos113.put(Integer.valueOf(376), "LEGACY_FERMENTED_SPIDER_EYE");
    idpos113.put(Integer.valueOf(377), "LEGACY_BLAZE_POWDER");
    idpos113.put(Integer.valueOf(378), "LEGACY_MAGMA_CREAM");
    idpos113.put(Integer.valueOf(379), "LEGACY_BREWING_STAND_ITEM");
    idpos113.put(Integer.valueOf(380), "LEGACY_CAULDRON_ITEM");
    idpos113.put(Integer.valueOf(381), "LEGACY_EYE_OF_ENDER");
    idpos113.put(Integer.valueOf(382), "LEGACY_SPECKLED_MELON");
    idpos113.put(Integer.valueOf(383), "LEGACY_MONSTER_EGG");
    idpos113.put(Integer.valueOf(384), "LEGACY_EXP_BOTTLE");
    idpos113.put(Integer.valueOf(385), "LEGACY_FIREBALL");
    idpos113.put(Integer.valueOf(386), "LEGACY_BOOK_AND_QUILL");
    idpos113.put(Integer.valueOf(387), "LEGACY_WRITTEN_BOOK");
    idpos113.put(Integer.valueOf(388), "LEGACY_EMERALD");
    idpos113.put(Integer.valueOf(389), "LEGACY_ITEM_FRAME");
    idpos113.put(Integer.valueOf(390), "LEGACY_FLOWER_POT_ITEM");
    idpos113.put(Integer.valueOf(391), "LEGACY_CARROT_ITEM");
    idpos113.put(Integer.valueOf(392), "LEGACY_POTATO_ITEM");
    idpos113.put(Integer.valueOf(393), "LEGACY_BAKED_POTATO");
    idpos113.put(Integer.valueOf(394), "LEGACY_POISONOUS_POTATO");
    idpos113.put(Integer.valueOf(395), "LEGACY_EMPTY_MAP");
    idpos113.put(Integer.valueOf(396), "LEGACY_GOLDEN_CARROT");
    idpos113.put(Integer.valueOf(397), "LEGACY_SKULL_ITEM");
    idpos113.put(Integer.valueOf(398), "LEGACY_CARROT_STICK");
    idpos113.put(Integer.valueOf(399), "LEGACY_NETHER_STAR");
    idpos113.put(Integer.valueOf(400), "LEGACY_PUMPKIN_PIE");
    idpos113.put(Integer.valueOf(401), "LEGACY_FIREWORK");
    idpos113.put(Integer.valueOf(402), "LEGACY_FIREWORK_CHARGE");
    idpos113.put(Integer.valueOf(403), "LEGACY_ENCHANTED_BOOK");
    idpos113.put(Integer.valueOf(404), "LEGACY_REDSTONE_COMPARATOR");
    idpos113.put(Integer.valueOf(405), "LEGACY_NETHER_BRICK_ITEM");
    idpos113.put(Integer.valueOf(406), "LEGACY_QUARTZ");
    idpos113.put(Integer.valueOf(407), "LEGACY_EXPLOSIVE_MINECART");
    idpos113.put(Integer.valueOf(408), "LEGACY_HOPPER_MINECART");
    idpos113.put(Integer.valueOf(409), "LEGACY_PRISMARINE_SHARD");
    idpos113.put(Integer.valueOf(410), "LEGACY_PRISMARINE_CRYSTALS");
    idpos113.put(Integer.valueOf(411), "LEGACY_RABBIT");
    idpos113.put(Integer.valueOf(412), "LEGACY_COOKED_RABBIT");
    idpos113.put(Integer.valueOf(413), "LEGACY_RABBIT_STEW");
    idpos113.put(Integer.valueOf(414), "LEGACY_RABBIT_FOOT");
    idpos113.put(Integer.valueOf(415), "LEGACY_RABBIT_HIDE");
    idpos113.put(Integer.valueOf(416), "LEGACY_ARMOR_STAND");
    idpos113.put(Integer.valueOf(417), "LEGACY_IRON_BARDING");
    idpos113.put(Integer.valueOf(418), "LEGACY_GOLD_BARDING");
    idpos113.put(Integer.valueOf(419), "LEGACY_DIAMOND_BARDING");
    idpos113.put(Integer.valueOf(420), "LEGACY_LEASH");
    idpos113.put(Integer.valueOf(421), "LEGACY_NAME_TAG");
    idpos113.put(Integer.valueOf(422), "LEGACY_COMMAND_MINECART");
    idpos113.put(Integer.valueOf(423), "LEGACY_MUTTON");
    idpos113.put(Integer.valueOf(424), "LEGACY_COOKED_MUTTON");
    idpos113.put(Integer.valueOf(425), "LEGACY_BANNER");
    idpos113.put(Integer.valueOf(426), "LEGACY_END_CRYSTAL");
    idpos113.put(Integer.valueOf(427), "LEGACY_SPRUCE_DOOR_ITEM");
    idpos113.put(Integer.valueOf(428), "LEGACY_BIRCH_DOOR_ITEM");
    idpos113.put(Integer.valueOf(429), "LEGACY_JUNGLE_DOOR_ITEM");
    idpos113.put(Integer.valueOf(430), "LEGACY_ACACIA_DOOR_ITEM");
    idpos113.put(Integer.valueOf(431), "LEGACY_DARK_OAK_DOOR_ITEM");
    idpos113.put(Integer.valueOf(432), "LEGACY_CHORUS_FRUIT");
    idpos113.put(Integer.valueOf(433), "LEGACY_CHORUS_FRUIT_POPPED");
    idpos113.put(Integer.valueOf(434), "LEGACY_BEETROOT");
    idpos113.put(Integer.valueOf(435), "LEGACY_BEETROOT_SEEDS");
    idpos113.put(Integer.valueOf(436), "LEGACY_BEETROOT_SOUP");
    idpos113.put(Integer.valueOf(437), "LEGACY_DRAGONS_BREATH");
    idpos113.put(Integer.valueOf(438), "LEGACY_SPLASH_POTION");
    idpos113.put(Integer.valueOf(439), "LEGACY_SPECTRAL_ARROW");
    idpos113.put(Integer.valueOf(440), "LEGACY_TIPPED_ARROW");
    idpos113.put(Integer.valueOf(441), "LEGACY_LINGERING_POTION");
    idpos113.put(Integer.valueOf(442), "LEGACY_SHIELD");
    idpos113.put(Integer.valueOf(443), "LEGACY_ELYTRA");
    idpos113.put(Integer.valueOf(444), "LEGACY_BOAT_SPRUCE");
    idpos113.put(Integer.valueOf(445), "LEGACY_BOAT_BIRCH");
    idpos113.put(Integer.valueOf(446), "LEGACY_BOAT_JUNGLE");
    idpos113.put(Integer.valueOf(447), "LEGACY_BOAT_ACACIA");
    idpos113.put(Integer.valueOf(448), "LEGACY_BOAT_DARK_OAK");
    idpos113.put(Integer.valueOf(449), "LEGACY_TOTEM");
    idpos113.put(Integer.valueOf(450), "LEGACY_SHULKER_SHELL");
    idpos113.put(Integer.valueOf(452), "LEGACY_IRON_NUGGET");
    idpos113.put(Integer.valueOf(453), "LEGACY_KNOWLEDGE_BOOK");
    idpos113.put(Integer.valueOf(2256), "LEGACY_GOLD_RECORD");
    idpos113.put(Integer.valueOf(2257), "LEGACY_GREEN_RECORD");
    idpos113.put(Integer.valueOf(2258), "LEGACY_RECORD_3");
    idpos113.put(Integer.valueOf(2259), "LEGACY_RECORD_4");
    idpos113.put(Integer.valueOf(2260), "LEGACY_RECORD_5");
    idpos113.put(Integer.valueOf(2261), "LEGACY_RECORD_6");
    idpos113.put(Integer.valueOf(2262), "LEGACY_RECORD_7");
    idpos113.put(Integer.valueOf(2263), "LEGACY_RECORD_8");
    idpos113.put(Integer.valueOf(2264), "LEGACY_RECORD_9");
    idpos113.put(Integer.valueOf(2265), "LEGACY_RECORD_10");
    idpos113.put(Integer.valueOf(2266), "LEGACY_RECORD_11");
    idpos113.put(Integer.valueOf(2267), "LEGACY_RECORD_12");
  }
  
  public static Material getMaterial(int id) {
    if (CoreVersion.getVersion().esMenorIgual(CoreVersion.v1_12_x)) {
    	 return Material.getMaterial(idpre113.get(Integer.valueOf(id))); 
    }
    return Material.getMaterial(idpos113.get(Integer.valueOf(id)));
  }
  
  
  /**
   * Resuelve un {@link Material} desde su nombre, aplicando alias legacy unicamente
   * cuando {@link Material#matchMaterial(String)} y {@link Material#valueOf(String)} devuelven {@code null}.
   * <p>
   * Nota: {@code GRASS} se mapea a {@code GRASS_BLOCK} cuando no existe {@code GRASS} (1.20.3–26.4+).
   * Para hierba corta en 1.20.3+, especifique {@code SHORT_GRASS}.
   *
   * @param name Nombre del material (con o sin prefijo {@code minecraft:}).
   * @return {@link Material} encontrado o {@code null} si no existe equivalencia.
   */
  public static Material matchMaterial(String name) {
    if (name == null) {
      return null;
    }
    String normalized = name.trim().toUpperCase(Locale.ROOT);
    if (normalized.isEmpty()) {
      return null;
    }
    if (normalized.startsWith("MINECRAFT:")) {
      normalized = normalized.substring("MINECRAFT:".length());
    }
    Material direct = resolveDirectMaterial(normalized);
    if (direct != null) {
      return direct;
    }
    String[] aliases = LEGACY_MATERIAL_ALIASES.get(normalized);
    if (aliases != null) {
      for (String candidate : aliases) {
        Material resolved = resolveDirectMaterial(candidate);
        if (resolved != null) {
          return resolved;
        }
      }
    }
    return null;
  }

  private static Material resolveDirectMaterial(String upperName) {
    try {
      Material matched = Material.matchMaterial(upperName);
      if (matched != null) {
        return matched;
      }
    } catch (Throwable ignored) {
      // Continuar con valueOf.
    }
    try {
      return Material.valueOf(upperName);
    } catch (IllegalArgumentException ignored) {
      return null;
    }
  }

  public static Material getMaterial(String mate) {
    Material resolved = matchMaterial(mate);
    return resolved != null ? resolved : Material.AIR;
  }

  public static Material getMaterial(String... mates) {
    if (mates == null) {
      return Material.AIR;
    }
    for (int i = 0; i < mates.length; i++) {
      Material resolved = matchMaterial(mates[i]);
      if (resolved != null) {
        return resolved;
      }
    }
    return Material.AIR;
  }


  private static final String[] LEGACY_BUTTONS = {
      "ACACIA_BUTTON", "BIRCH_BUTTON", "DARK_OAK_BUTTON", "JUNGLE_BUTTON", "OAK_BUTTON",
      "SPRUCE_BUTTON", "STONE_BUTTON", "WOOD_BUTTON", "CRIMSON_BUTTON", "WARPED_BUTTON",
      "MANGROVE_BUTTON", "BAMBOO_BUTTON", "CHERRY_BUTTON"
  };
  private static final String[] LEGACY_TRAPDOORS = {
      "ACACIA_TRAPDOOR", "BIRCH_TRAPDOOR", "DARK_OAK_TRAPDOOR", "IRON_TRAPDOOR", "JUNGLE_TRAPDOOR",
      "OAK_TRAPDOOR", "SPRUCE_TRAPDOOR", "TRAP_DOOR", "CRIMSON_TRAPDOOR", "WARPED_TRAPDOOR",
      "MANGROVE_TRAPDOOR", "BAMBOO_TRAPDOOR", "CHERRY_TRAPDOOR"
  };
  private static final String[] LEGACY_DOORS = {
      "ACACIA_DOOR", "BIRCH_DOOR", "DARK_OAK_DOOR", "IRON_DOOR", "JUNGLE_DOOR",
      "OAK_DOOR", "SPRUCE_DOOR", "WOOD_DOOR", "WOODEN_DOOR", "CRIMSON_DOOR", "WARPED_DOOR",
      "MANGROVE_DOOR", "BAMBOO_DOOR", "CHERRY_DOOR"
  };
  private static final String[] LEGACY_FENCE_GATES = {
      "ACACIA_FENCE_GATE", "BIRCH_FENCE_GATE", "DARK_OAK_FENCE_GATE", "JUNGLE_FENCE_GATE",
      "FENCE_GATE", "OAK_FENCE_GATE", "SPRUCE_FENCE_GATE", "CRIMSON_FENCE_GATE",
      "WARPED_FENCE_GATE", "MANGROVE_FENCE_GATE", "BAMBOO_FENCE_GATE", "CHERRY_FENCE_GATE"
  };
  private static final String[] LEGACY_FARMLAND = {
      "FARMLAND", "SOIL", "SOUL_SOIL", "LEGACY_SOIL"
  };

  public static boolean isButton(Material material) {
    if (material == null) {
      return false;
    }
    try {
      if (Tag.BUTTONS.isTagged(material)) {
        return true;
      }
    } catch (NoClassDefFoundError | NoSuchFieldError ignored) {
      // Fallback to legacy material names below.
    }
    return isMaterial(material, LEGACY_BUTTONS);
  }

  public static boolean isTrapdoor(Material material) {
    if (material == null) {
      return false;
    }
    try {
      if (Tag.TRAPDOORS.isTagged(material)) {
        return true;
      }
    } catch (NoClassDefFoundError | NoSuchFieldError ignored) {
      // Fallback to legacy material names below.
    }
    return isMaterial(material, LEGACY_TRAPDOORS);
  }

  public static boolean isDoor(Material material) {
    if (material == null) {
      return false;
    }
    try {
      if (Tag.DOORS.isTagged(material)) {
        return true;
      }
    } catch (NoClassDefFoundError | NoSuchFieldError ignored) {
      // Fallback to legacy material names below.
    }
    return isMaterial(material, LEGACY_DOORS);
  }

  public static boolean isFenceGate(Material material) {
    if (material == null) {
      return false;
    }
    try {
      if (Tag.FENCE_GATES.isTagged(material)) {
        return true;
      }
    } catch (NoClassDefFoundError | NoSuchFieldError ignored) {
      // Fallback to legacy material names below.
    }
    return isMaterial(material, LEGACY_FENCE_GATES);
  }

  public static boolean isFarmland(Material material) {
    if (material == null) {
      return false;
    }
    return isMaterial(material, LEGACY_FARMLAND);
  }

  @SuppressWarnings("deprecation")
  public static void setDamage(ItemStack item, int damage) {
    if (item == null || damage < 0) {
      return;
    }
    if (CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_13)) {
      try {
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof Damageable) {
          ((Damageable) meta).setDamage(damage);
          item.setItemMeta(meta);
        }
        return;
      } catch (NoClassDefFoundError | NoSuchMethodError ignored) {
        // Fallback to legacy durability below.
      }
    }
    item.setDurability((short) damage);
  }

  public static boolean isMaterial(Material material,String... mates) {
	for(int i =0; i<mates.length;i++) {
		 String mate = mates[i].trim();
		 if(material == getMaterial(mate)) {
			return true;
		 }else {
			continue;
		 }
	}
	return false;
 }
 
 	@SuppressWarnings("deprecation")
	public static ItemStack createItem(int amount ,String name,Material mate,int shrt) {
		ItemStack i = new ItemStack(mate,amount,(short)shrt);
		ItemMeta im = i.getItemMeta();
		String n = CoreColor.colorCodes(name);
		if(im!=null) {
			im.setDisplayName(n);
			i.setItemMeta(im);
		}
		
		return i;
	}
 	
 	@SuppressWarnings("deprecation")
	public static ItemStack createItem(String name,Material mate,int shrt) {
		ItemStack i = new ItemStack(mate,1,(short)shrt);
		ItemMeta im = i.getItemMeta();
		String n = CoreColor.colorCodes(name);
		im.setDisplayName(n);
		i.setItemMeta(im);
		return i;
	}
 	@SuppressWarnings("deprecation")
	public static ItemStack createItem(String name,List<String> lore,String mate,int shrt) {
		ItemStack i = new ItemStack(getMaterial(mate),1,(short)shrt);
		ItemMeta im = i.getItemMeta();
		name = CoreColor.colorCodes(name);
		im.setDisplayName(name);
		lore = CoreColor.rColorList(lore);
		im.setLore(lore);
		i.setItemMeta(im);
		return i;
	}
 	@SuppressWarnings("deprecation")
	public static ItemStack createItem(String name,List<String> lore,Material mate,int shrt) {
		ItemStack item = new ItemStack(mate,1,(short)shrt);
		ItemMeta itemMeta = item.getItemMeta();
		itemMeta.setDisplayName(CoreColor.colorCodes(name));
		itemMeta.setLore(CoreColor.rColorList(lore));
		item.setItemMeta(itemMeta);
		return item;
	}
 
}
