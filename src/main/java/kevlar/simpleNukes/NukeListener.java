package kevlar.simpleNukes;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class NukeListener implements Listener {
    private final SimpleNukes plugin;
    private final ConfigManager configManager;
    private final NamespacedKey nukeKey;

    public NukeListener(SimpleNukes plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.nukeKey = new NamespacedKey(plugin, "nuke_item");
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        if (event.getClickedBlock() == null) {
            return;
        }

        ItemStack item = event.getItem();
        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        String nukeName = container.get(nukeKey, PersistentDataType.STRING);
        
        if (nukeName == null) {
            return;
        }

        NukeItem nukeItem = configManager.getNukeItem(nukeName);
        if (nukeItem == null) {
            return;
        }

        event.setCancelled(true);
        event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
        Location location = event.getClickedBlock().getLocation().add(0.5, 0, 0.5);

        // Kill entities in radius (including players)
        for (Entity entity : location.getWorld().getNearbyEntities(location, nukeItem.getKillRadius(), 
                nukeItem.getKillRadius(), nukeItem.getKillRadius())) {
            if (entity instanceof LivingEntity livingEntity) {
                // Set health to 0 to trigger death and item drops
                livingEntity.setHealth(0);
            }
        }

        // Apply potion effects to entities in radius
        for (Entity entity : location.getWorld().getNearbyEntities(location, nukeItem.getEffectRadius(), 
                nukeItem.getEffectRadius(), nukeItem.getEffectRadius())) {
            if (entity instanceof LivingEntity livingEntity) {
                for (org.bukkit.potion.PotionEffect effect : nukeItem.getPotionEffects()) {
                    livingEntity.addPotionEffect(effect);
                }
            }
        }

        // Broadcast message
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        String message = ChatColor.translateAlternateColorCodes('&', "&cA nuke has been dropped at (" + x + ", " + y + ", " + z + ")!");
        plugin.getServer().broadcastMessage(message);

        // Remove the nuke item from player's inventory
        Player player = event.getPlayer();
        org.bukkit.inventory.EquipmentSlot hand = event.getHand();
        
        // Schedule removal on next tick to ensure it happens after all event processing
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            ItemStack toRemove = null;
            
            if (hand == org.bukkit.inventory.EquipmentSlot.HAND) {
                toRemove = player.getInventory().getItemInMainHand();
            } else if (hand == org.bukkit.inventory.EquipmentSlot.OFF_HAND) {
                toRemove = player.getInventory().getItemInOffHand();
            }
            
            // Verify it's still a nuke item
            if (toRemove != null && toRemove.getType() != Material.AIR) {
                ItemMeta itemMeta = toRemove.getItemMeta();
                if (itemMeta != null) {
                    PersistentDataContainer itemContainer = itemMeta.getPersistentDataContainer();
                    String itemNukeName = itemContainer.get(nukeKey, PersistentDataType.STRING);
                    
                    if (nukeName.equals(itemNukeName)) {
                        // Remove the item
                        if (toRemove.getAmount() > 1) {
                            toRemove.setAmount(toRemove.getAmount() - 1);
                            if (hand == org.bukkit.inventory.EquipmentSlot.HAND) {
                                player.getInventory().setItemInMainHand(toRemove);
                            } else {
                                player.getInventory().setItemInOffHand(toRemove);
                            }
                        } else {
                            // Remove completely
                            if (hand == org.bukkit.inventory.EquipmentSlot.HAND) {
                                player.getInventory().setItemInMainHand(null);
                            } else {
                                player.getInventory().setItemInOffHand(null);
                            }
                        }
                        player.updateInventory();
                    }
                }
            }
        });
    }

}

