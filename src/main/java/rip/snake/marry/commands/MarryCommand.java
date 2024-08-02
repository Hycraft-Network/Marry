package rip.snake.marry.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.players.LocalPlayer;
import rip.snake.marry.utils.Langer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static rip.snake.marry.utils.StringUtils.cf;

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
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(senderPlayer.getName());

        String slot = args[0];

        if (player.getMarriageId() != null) {
            handleMarriedCommands(senderPlayer, args);
            return;
        }

        if (slot.equalsIgnoreCase("accept")) {
            if (args.length != 2) {
                Langer.sendMessage(senderPlayer, "marry.accept-help", "&c/marry accept <player>");
                return;
            }
            String targetName = args[1];

            localPlayer.acceptRequest(targetName);
            return;
        } else if (slot.equalsIgnoreCase("deny")) {
            if (args.length != 2) {
                Langer.sendMessage(senderPlayer, "marry.deny-help", "&c/marry deny <player>");
                return;
            }
            String targetName = args[1];

            localPlayer.denyRequest(targetName);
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
        LocalPlayer targetLocalPlayer = plugin.getLocalPlayers().getLocalPlayer(target.getName());

        if (targetPlayer.getMarriageId() != null) {
            Langer.sendMessage(senderPlayer, "marry.target-already-married", "&cThe player is already married.");
            return;
        }

        Langer.sendMessage(senderPlayer, "marry.marry-request", "&aYou have sent a marry request to {0}.", target.getName());
        targetLocalPlayer.addRequest(player);
    }

    @Override
    public @NotNull Collection<String> suggest(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        if (args.length > 1) return List.of();
        CommandSender sender = commandSourceStack.getSender();
        if (!(sender instanceof Player senderPlayer)) return List.of();
        MarryPlayer player = plugin.getPlayers().getPlayer(senderPlayer.getUniqueId());
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(senderPlayer.getName());

        if (args.length == 1) {
            if (localPlayer == null) return List.of();
            if (localPlayer.getMarriageRequests().isEmpty()) return List.of();
            return localPlayer.getMarriageRequests().keySet();
        }

        List<String> suggestions = new ArrayList<>();
        suggestions.add("accept");

        if (player.getMarriageId() != null) {
            suggestions.add("set-home");
            suggestions.add("del-home");
            suggestions.add("home");
        }

        if (player.getMarriageId() == null) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if (onlinePlayer.getName().equalsIgnoreCase(senderPlayer.getName())) continue;
                suggestions.add(onlinePlayer.getName());
            }
        }

        return suggestions;
    }

    private void handleMarriedCommands(Player player, String[] args) {
        if (args.length == 0) {
            Langer.sendMessage(player, "marry.married-help", "&c/marry <set-home|del-home|home>");
            return;
        }

        MarryPlayer marryPlayer = plugin.getPlayers().getPlayer(player.getUniqueId());
        Marriage marriage = plugin.getMarriages().getMarriage(marryPlayer.getMarriageId());

        if (marriage == null) {
            Langer.sendMessage(player, "marry.marriage-not-found", "&cMarriage not found.");
            return;
        }

        String slot = args[0];

        if (slot.equalsIgnoreCase("set-home")) {
            if (args.length != 2) {
                marriage.addHome("default", player.getLocation());
                String defaultName = Langer.getMessage("marry.home.default-name", "default");
                Langer.sendMessage(player, "marry.home.set", "&aYou have been set {0} as your marry home.", defaultName);
                return;
            }

            String homeName = args[1];
            marriage.addHome(homeName, player.getLocation());
            Langer.sendMessage(player, "marry.home.set", "&aYou have been set {0} as your marry home.", homeName);
        } else if (slot.equalsIgnoreCase("del-home")) {
            if (args.length != 2) {
                marriage.removeHome("default");
                String defaultName = Langer.getMessage("marry.home.default-name", "default");
                Langer.sendMessage(player, "marry.home.del", "&aYou have deleted {0} as your marry home.", defaultName);
                return;
            }

            String homeName = args[1];

            if (marriage.getHome(homeName) == null) {
                Langer.sendMessage(player, "marry.home.not-found", "&cHome not found.");
                return;
            }

            marriage.removeHome(homeName);
            Langer.sendMessage(player, "marry.home.del", "&aYou have deleted {0} as your marry home.", "default");
        } else if (slot.equalsIgnoreCase("home")) {
            if (args.length != 2) {
                Location home = marriage.getHome("default");
                if (home == null) {
                    Langer.sendMessage(player, "marry.home.not-found", "&cHome not found.");
                    return;
                }

                String defaultName = Langer.getMessage("marry.home.default-name", "default");
                Langer.sendMessage(player, "marry.home.teleporting", "&aYou have been teleported to {0}.", defaultName);
                player.teleportAsync(home);
                return;
            }

            String homeName = args[1];
            Location home = marriage.getHome(homeName);

            if (home == null) {
                Langer.sendMessage(player, "marry.home.not-found", "&cHome not found.");
                return;
            }

            player.teleportAsync(home);
            Langer.sendMessage(player, "marry.home.teleporting", "&aYou have been teleported to {0}.", homeName);
        } else if (slot.equalsIgnoreCase("info")) {
            boolean areEquals = marriage.getId().toString().equals(marryPlayer.getMarriageId().toHexString());
            String areEqualsColor = areEquals ? "<green>" : "<red>";

            player.sendMessage(cf("Marriage Info for " + marriage.getId().toString() + " (HEX: " + areEqualsColor + marriage.getId().toHexString() + "<reset>)"));
            player.sendMessage("Player 1: " + marriage.getPlayer_one().getUsername());
            player.sendMessage("Player 2: " + marriage.getPlayer_two().getUsername());
            player.sendMessage("Start Date: " + marriage.getStartDate());
            player.sendMessage("Homes:");
            for (String homeName : marriage.getHomeNames().keySet()) {
                Location home = marriage.getHome(homeName);
                player.sendMessage("  - " + homeName + ": " + home);
            }

        }
    }

}
