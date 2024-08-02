package rip.snake.marry.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import rip.snake.marry.Marry;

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
            plugin.reloadConfig();
            sender.sendMessage(cf("<green>Config reloaded."));
        } else {
            sender.sendMessage(cf("<red>Unknown command."));
        }
    }

    @Override
    public @NotNull Collection<String> suggest(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        if (args.length > 0) return List.of();

        CommandSender sender = commandSourceStack.getSender();
        if (!sender.hasPermission("marry.admin")) {
            return List.of();
        }

        List<String> suggestions = new ArrayList<>();

        suggestions.add("reload");

        return suggestions;
    }
}
