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
import rip.snake.marry.utils.Langer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class MarryCommand implements BasicCommand {

    private final Marry plugin = Marry.getInstance();

    public MarryCommand() {
        LifecycleEventManager<Plugin> lifecycleManager = plugin.getLifecycleManager();
        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register("marry", this);
        });
    }

    @Override
    public void execute(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        CommandSender sender = commandSourceStack.getSender();
        if (!(sender instanceof Player senderPlayer)) return;
        if (args.length == 0) {
            Langer.sendMessage(senderPlayer, "marry.help", "&c/marry <player>");
            return;
        }
        MarryPlayer player = plugin.getPlayers().getPlayer(senderPlayer.getUniqueId());

        String slot = args[0];

        if (slot.equalsIgnoreCase("set-home")) {
            Langer.sendMessage(senderPlayer, "marry.home.set", "&aYou have set your marry home.");
            return;
        } else if (slot.equalsIgnoreCase("del-home")) {
            Langer.sendMessage(senderPlayer, "marry.home.del", "&aYou have deleted your marry home.");
            return;
        } else if (slot.equalsIgnoreCase("home")) {
            Langer.sendMessage(senderPlayer, "marry.home.list", "&aTeleporting to your marry home...");
            return;
        }

        if (player.getMarriage() != null) {
            Langer.sendMessage(senderPlayer, "marry.already-married", "&cYou are already married.");
            return;
        }

        Player target = Bukkit.getPlayer(slot);

        if (target == null) {
            Langer.sendMessage(senderPlayer, "marry.not-found", "&cPlayer not found.");
            return;
        }

        if (target.getName().equalsIgnoreCase(senderPlayer.getName())) {
            Langer.sendMessage(senderPlayer, "marry.self", "&cYou can't marry yourself.");
            return;
        }

        MarryPlayer targetPlayer = plugin.getPlayers().getPlayer(target.getUniqueId());
        if (targetPlayer.getMarriage() != null) {
            Langer.sendMessage(senderPlayer, "marry.target-already-married", "&cThe player is already married.");
            return;
        }

        Langer.sendMessage(senderPlayer, "marry.marrying", "&aMarrying {0}...", target.getName());
    }

    @Override
    public @NotNull Collection<String> suggest(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        if (args.length > 0) return List.of();
        CommandSender sender = commandSourceStack.getSender();
        if (!(sender instanceof Player senderPlayer)) return List.of();
        MarryPlayer player = plugin.getPlayers().getPlayer(senderPlayer.getUniqueId());

        List<String> suggestions = new ArrayList<>();

        if (player.getMarriage() != null) {
            suggestions.add("set-home");
            suggestions.add("del-home");
            suggestions.add("home");
        }

        if (player.getMarriage() == null) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if (onlinePlayer.getName().equalsIgnoreCase(senderPlayer.getName())) continue;
                suggestions.add(onlinePlayer.getName());
            }
        }

        return suggestions;
    }
}
