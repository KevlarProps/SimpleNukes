package kevlar.simpleNukes;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class NukeCommand implements CommandExecutor {
    private final SimpleNukes plugin;
    private final ConfigManager configManager;

    public NukeCommand(SimpleNukes plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&cUsage: /simplenukes <give|reload> [item-name]"));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("simplenukes.reload")) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&cYou don't have permission to use this command."));
                return true;
            }

            configManager.loadConfig();
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aConfiguration reloaded!"));
            return true;
        }

        if (args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("simplenukes.give")) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&cYou don't have permission to use this command."));
                return true;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&cThis command can only be used by players."));
                return true;
            }

            if (args.length < 2) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&cUsage: /simplenukes give <item-name>"));
                return true;
            }

            String itemName = args[1].toLowerCase();
            NukeItem nukeItem = configManager.getNukeItem(itemName);

            if (nukeItem == null) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&cUnknown nuke item: " + itemName));
                return true;
            }

            ItemStack item = createNukeItem(nukeItem);
            Player player = (Player) sender;
            
            if (player.getInventory().firstEmpty() == -1) {
                player.getWorld().dropItem(player.getLocation(), item);
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aNuke item dropped at your location (inventory full)."));
            } else {
                player.getInventory().addItem(item);
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aYou received a " + nukeItem.getDisplayName() + "&a!"));
            }

            return true;
        }

        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&cUnknown subcommand. Use 'give' or 'reload'."));
        return true;
    }

    private ItemStack createNukeItem(NukeItem nukeItem) {
        ItemStack item = new ItemStack(nukeItem.getMaterial());
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            // Set display name
            String displayName = ChatColor.translateAlternateColorCodes('&', nukeItem.getDisplayName());
            meta.setDisplayName(displayName);

            // Set lore
            if (!nukeItem.getLore().isEmpty()) {
                List<String> lore = nukeItem.getLore().stream()
                    .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                    .toList();
                meta.setLore(lore);
            }

            // Set custom model data
            if (nukeItem.getCustomModelData() != null) {
                meta.setCustomModelData(nukeItem.getCustomModelData());
            }

            // Set persistent data to identify this as a nuke item
            PersistentDataContainer container = meta.getPersistentDataContainer();
            org.bukkit.NamespacedKey nukeKey = new org.bukkit.NamespacedKey(plugin, "nuke_item");
            container.set(nukeKey, PersistentDataType.STRING, nukeItem.getName());

            item.setItemMeta(meta);
        }

        return item;
    }
}

