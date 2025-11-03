package kevlar.simpleNukes;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NukeTabCompleter implements TabCompleter {
    private final ConfigManager configManager;

    public NukeTabCompleter(ConfigManager configManager) {
        this.configManager = configManager;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // Complete subcommands
            List<String> subcommands = new ArrayList<>();
            if (sender.hasPermission("simplenukes.give")) {
                subcommands.add("give");
            }
            if (sender.hasPermission("simplenukes.reload")) {
                subcommands.add("reload");
            }
            
            String input = args[0].toLowerCase();
            for (String subcommand : subcommands) {
                if (subcommand.toLowerCase().startsWith(input)) {
                    completions.add(subcommand);
                }
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            // Complete item names for give command
            if (sender.hasPermission("simplenukes.give")) {
                String input = args[1].toLowerCase();
                completions.addAll(configManager.getNukeItemNames().stream()
                    .filter(name -> name.toLowerCase().startsWith(input))
                    .collect(Collectors.toList()));
            }
        }

        return completions;
    }
}

