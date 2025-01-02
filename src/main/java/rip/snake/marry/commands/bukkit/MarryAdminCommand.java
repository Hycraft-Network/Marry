package rip.snake.marry.commands.bukkit;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import rip.snake.marry.Marry;
import rip.snake.marry.data.MarryPlayer;

import java.util.ArrayList;
import java.util.List;

import static rip.snake.marry.utils.StringUtils.cf;

public class MarryAdminCommand implements CommandExecutor, TabCompleter {

    private final Marry plugin = Marry.getInstance();

    public MarryAdminCommand() {
        plugin.getCommand("marryadmin").setExecutor(this);
        plugin.getCommand("marryadmin").setTabCompleter(this);
        plugin.getCommand("ma").setExecutor(this);
        plugin.getCommand("ma").setTabCompleter(this);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (!sender.hasPermission("marry.admin")) {
            sender.sendMessage(cf("<red>You don't have permission to use this command."));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(cf("<red>Please specify a command."));
            return true;
        }

        String cmd = args[0];

        if (cmd.equalsIgnoreCase("reload")) {
            plugin.reload();
            sender.sendMessage(cf("<green>Config reloaded."));
        } else if (cmd.equalsIgnoreCase("divorce")) {
            if (args.length < 2) {
                sender.sendMessage(cf("<red>Please specify a player."));
                return true;
            }

            String username = args[1];
            Player bukkitPlayer = Bukkit.getPlayer(username);

            if (bukkitPlayer == null) {
                sender.sendMessage(cf("<red>Player not found."));
                return true;
            }

            MarryPlayer marryPlayer = plugin.getPlayers().getPlayer(bukkitPlayer.getUniqueId());

            if (marryPlayer == null) {
                sender.sendMessage(cf("<red>Error getting player data."));
                return true;
            }

            if (marryPlayer.getMarriageId() == null) {
                sender.sendMessage(cf("<red>Player is not married."));
                return true;
            }

            plugin.getMarriages().divorceAsync(marryPlayer).thenAccept(divorced -> {
                if (divorced) {
                    sender.sendMessage(cf("<green>Player divorced."));
                } else {
                    sender.sendMessage(cf("<red>Error divorcing player."));
                }
            });
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
        if (args.length > 2) return List.of();

        if (!sender.hasPermission("marry.admin")) {
            return List.of();
        }

        List<String> suggestions = new ArrayList<>();

        if (args.length == 1) {
            suggestions.add("reload");
            suggestions.add("divorce");
            return suggestions;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("divorce")) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                suggestions.add(onlinePlayer.getName());
            }
        }

        return suggestions;
    }
} 