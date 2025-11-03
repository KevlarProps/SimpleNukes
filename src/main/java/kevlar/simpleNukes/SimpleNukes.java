package kevlar.simpleNukes;

import org.bukkit.plugin.java.JavaPlugin;

public final class SimpleNukes extends JavaPlugin {
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        // Initialize config manager
        configManager = new ConfigManager(this);
        configManager.loadConfig();

        // Register listener
        getServer().getPluginManager().registerEvents(new NukeListener(this, configManager), this);

        // Register command
        NukeCommand command = new NukeCommand(this, configManager);
        getCommand("simplenukes").setExecutor(command);
        getCommand("simplenukes").setTabCompleter(new NukeTabCompleter(configManager));

        getLogger().info("SimpleNukes has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("SimpleNukes has been disabled!");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
