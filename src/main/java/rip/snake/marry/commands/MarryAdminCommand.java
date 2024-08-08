package rip.snake.marry.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import rip.snake.marry.Marry;
import rip.snake.marry.data.MarryPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static rip.snake.marry.utils.StringUtils.cf;

@SuppressWarnings("UnstableApiUsage")
public class MarryAdminCommand implements BasicCommand {

    private final Marry plugin = Marry.getInstance();

    public MarryAdminCommand() {
        LifecycleEventManager<Plugin> lifecycleManager = plugin.getLifecycleManager();
        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register("marryadmin", this);
            event.registrar().register("ma", this);
        });
    }

    @Override
    public void execute(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        CommandSender sender = commandSourceStack.getSender();

        if (!sender.hasPermission("marry.admin")) {
            sender.sendMessage(cf("<red>You don't have permission to use this command."));
            return;
        }

        if (args.length == 0) {
            sender.sendMessage(cf("<red>Please specify a command."));
            return;
        }

        String command = args[0];

        if (command.equalsIgnoreCase("reload")) {
            plugin.reload();
            sender.sendMessage(cf("<green>Config reloaded."));
        } else if (command.equalsIgnoreCase("divorce")) {
            if (args.length < 2) {
                sender.sendMessage(cf("<red>Please specify a player."));
                return;
            }

            String username = args[1];
            Player bukkitPlayer = Bukkit.getPlayer(username);

            if (bukkitPlayer == null) {
                sender.sendMessage(cf("<red>Player not found."));
                return;
            }

            MarryPlayer marryPlayer = plugin.getPlayers().getPlayer(bukkitPlayer.getUniqueId());

            if (marryPlayer == null) {
                sender.sendMessage(cf("<red>Error getting player data."));
                return;
            }

            if (marryPlayer.getMarriageId() == null) {
                sender.sendMessage(cf("<red>Player is not married."));
                return;
            }

            plugin.getMarriages().divorceAsync(marryPlayer).thenAccept(divorced -> {
                if (divorced) {
                    sender.sendMessage(cf("<green>Player divorced."));
                } else {
                    sender.sendMessage(cf("<red>Error divorcing player."));
                }
            });
        }
    }

    @Override
    public @NotNull Collection<String> suggest(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        if (args.length > 2) return List.of();

        CommandSender sender = commandSourceStack.getSender();
        if (!sender.hasPermission("admin")) {
            return List.of();
        }

        List<String> suggestions = new ArrayList<>();

        suggestions.add("reload");
        suggestions.add("divorce");

        if (args.length >= 1 && args[0].equalsIgnoreCase("divorce")) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                suggestions.add(onlinePlayer.getName());
            }
        }

        return suggestions;
    }
}
