package kevlar.simpleNukes;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ConfigManager {
    private final SimpleNukes plugin;
    private final Map<String, NukeItem> nukeItems = new HashMap<>();

    public ConfigManager(SimpleNukes plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        
        nukeItems.clear();
        FileConfiguration config = plugin.getConfig();
        
        ConfigurationSection itemsSection = config.getConfigurationSection("items");
        if (itemsSection != null) {
            for (String key : itemsSection.getKeys(false)) {
                try {
                    ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
                    if (itemSection != null) {
                        NukeItem item = NukeItem.fromConfig(itemSection, key);
                        nukeItems.put(key.toLowerCase(), item);
                    }
                } catch (Exception e) {
                    plugin.getLogger().warning("Failed to load nuke item '" + key + "': " + e.getMessage());
                }
            }
        }
        
        plugin.getLogger().info("Loaded " + nukeItems.size() + " nuke item(s) from config.");
    }

    public NukeItem getNukeItem(String name) {
        return nukeItems.get(name.toLowerCase());
    }

    public Set<String> getNukeItemNames() {
        return nukeItems.keySet();
    }

    public Map<String, NukeItem> getAllNukeItems() {
        return new HashMap<>(nukeItems);
    }
}

