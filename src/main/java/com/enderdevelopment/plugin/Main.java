package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class Main extends JavaPlugin implements Listener {

    private NamespacedKey luckyKey;
    private final Set<Location> luckyBlocks = new HashSet<>();

    @Override
    public void onEnable() {
        luckyKey = new NamespacedKey(this, "lucky_block");
        registerRecipe();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Lucky Block enabled: craft with 8 gold ingots around a dropper.");
    }

    @Override
    public void onDisable() {
        luckyBlocks.clear();
    }

    private void registerRecipe() {
        ItemStack luckyItem = createLuckyItem();
        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(this, "lucky_block_recipe"), luckyItem);
        recipe.shape("GGG", "GDG", "GGG");
        recipe.setIngredient('G', Material.GOLD_INGOT);
        recipe.setIngredient('D', Material.DROPPER);
        getServer().addRecipe(recipe);
    }

    private ItemStack createLuckyItem() {
        ItemStack item = new ItemStack(Material.DROPPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Lucky Block").color(NamedTextColor.YELLOW));
            meta.lore(java.util.List.of(
                    Component.text("Break it and hope for luck!").color(NamedTextColor.WHITE)
            ));
            meta.getPersistentDataContainer().set(luckyKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    private boolean isLuckyItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        Byte flag = item.getItemMeta().getPersistentDataContainer().get(luckyKey, PersistentDataType.BYTE);
        return flag != null && flag == (byte) 1;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (isLuckyItem(event.getItemInHand())) {
            luckyBlocks.add(event.getBlockPlaced().getLocation());
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Location loc = event.getBlock().getLocation();
        if (!luckyBlocks.remove(loc)) {
            return;
        }
        event.setDropItems(false);
        event.setExpToDrop(0);
        rollReward(event.getBlock().getLocation().add(0.5, 0.5, 0.5), event.getPlayer().getName());
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        if (luckyBlocks.contains(event.getClickedBlock().getLocation())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Component.text("This Lucky Block wants to be broken!").color(NamedTextColor.YELLOW));
        }
    }

    private void rollReward(Location loc, String playerName) {
        World world = loc.getWorld();
        int roll = ThreadLocalRandom.current().nextInt(4);
        switch (roll) {
            case 0 -> {
                world.dropItemNaturally(loc, new ItemStack(Material.DIAMOND, 5));
                getLogger().info(playerName + " got 5 diamonds from a Lucky Block.");
            }
            case 1 -> {
                Creeper creeper = (Creeper) world.spawnEntity(loc, EntityType.CREEPER);
                creeper.setPowered(true);
                getLogger().info(playerName + " got a charged creeper from a Lucky Block!");
            }
            case 2 -> {
                ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
                ItemMeta meta = sword.getItemMeta();
                if (meta != null) {
                    Enchantment sharpness = Registry.ENCHANTMENT.get(NamespacedKey.minecraft("sharpness"));
                    if (sharpness != null) {
                        meta.addEnchant(sharpness, 5, true);
                    }
                    meta.displayName(Component.text("Lucky Blade").color(NamedTextColor.AQUA));
                    sword.setItemMeta(meta);
                }
                world.dropItemNaturally(loc, sword);
                getLogger().info(playerName + " got a Sharpness V diamond sword from a Lucky Block.");
            }
            case 3 -> {
                for (int i = 0; i < 3; i++) {
                    TNTPrimed tnt = (TNTPrimed) world.spawnEntity(loc, EntityType.TNT);
                    tnt.setFuseTicks(80);
                }
                getLogger().info(playerName + " got 3 primed TNT from a Lucky Block!");
            }
        }
    }
}
