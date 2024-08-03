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

    private static @NotNull List<String> getSuggestions(Player senderPlayer, MarryPlayer player) {
        List<String> suggestions = new ArrayList<>();

        if (player.getMarriageId() != null) {
            suggestions.add("set-home");
            suggestions.add("del-home");
            suggestions.add("home");
        } else {
            suggestions.add("accept");
            suggestions.add("deny");

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if (!onlinePlayer.getName().equalsIgnoreCase(senderPlayer.getName())) {
                    suggestions.add(onlinePlayer.getName());
                }
            }
        }
        return suggestions;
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
        } else {
            handleSingleCommands(senderPlayer, args, localPlayer, slot);
        }
    }

    @Override
    public @NotNull Collection<String> suggest(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        CommandSender sender = commandSourceStack.getSender();
        if (!(sender instanceof Player senderPlayer)) return List.of();

        MarryPlayer player = plugin.getPlayers().getPlayer(senderPlayer.getUniqueId());
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(senderPlayer.getName());

        if (args.length > 2) return List.of();
        if (args.length == 1) {
            if (localPlayer == null || localPlayer.getMarriageRequests().isEmpty()) return List.of();
            return localPlayer.getMarriageRequests().keySet();
        }

        return getSuggestions(senderPlayer, player);
    }

    private void handleSingleCommands(Player senderPlayer, String[] args, LocalPlayer localPlayer, String slot) {
        if (slot.equalsIgnoreCase("accept")) {
            if (args.length == 2) {
                localPlayer.acceptRequest(args[1]);
            } else {
                Langer.sendMessage(senderPlayer, "marry.accept-help", "&c/marry accept <player>");
            }
        } else if (slot.equalsIgnoreCase("deny")) {
            if (args.length == 2) {
                localPlayer.denyRequest(args[1]);
            } else {
                Langer.sendMessage(senderPlayer, "marry.deny-help", "&c/marry deny <player>");
            }
        } else {
            handleMarryRequest(senderPlayer, slot);
        }
    }

    private void handleMarryRequest(Player senderPlayer, String slot) {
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

        if (targetPlayer.getMarriageId() != null) {
            Langer.sendMessage(senderPlayer, "marry.target-already-married", "&cThe player is already married.");
            return;
        }

        Langer.sendMessage(senderPlayer, "marry.marry-request", "&aYou have sent a marry request to {0}.", target.getName());
        plugin.getLocalPlayers().getLocalPlayer(target.getName()).addRequest(plugin.getPlayers().getPlayer(senderPlayer.getUniqueId()));
    }

    private void handleMarriedCommands(Player player, String[] args) {
        MarryPlayer marryPlayer = plugin.getPlayers().getPlayer(player.getUniqueId());
        Marriage marriage = plugin.getMarriages().getMarriage(marryPlayer.getMarriageId());

        if (marriage == null) {
            Langer.sendMessage(player, "marry.marriage-not-found", "&cMarriage not found.");
            return;
        }

        if (args.length == 0) {
            Langer.sendMessage(player, "marry.married-help", "&c/marry <set-home|del-home|home>");
            return;
        }

        String slot = args[0];

        switch (slot.toLowerCase()) {
            case "set-home" -> setHome(player, args, marriage);
            case "del-home" -> deleteHome(player, args, marriage);
            case "home" -> teleportHome(player, args, marriage);
            case "info" -> displayMarriageInfo(player, marryPlayer, marriage);
            default -> Langer.sendMessage(player, "marry.invalid-command", "&cInvalid command.");
        }
    }

    private void setHome(Player player, String[] args, Marriage marriage) {
        String homeName = (args.length == 2) ? args[1] : "default";
        marriage.addHome(homeName, player.getLocation());
        Langer.sendMessage(player, "marry.home.set", "&aYou have set {0} as your marry home.", homeName);
    }

    private void deleteHome(Player player, String[] args, Marriage marriage) {
        String homeName = (args.length == 2) ? args[1] : "default";

        if (marriage.getHome(homeName) == null) {
            Langer.sendMessage(player, "marry.home.not-found", "&cHome not found.");
            return;
        }

        marriage.removeHome(homeName);
        Langer.sendMessage(player, "marry.home.del", "&aYou have deleted {0} as your marry home.", homeName);
    }

    private void teleportHome(Player player, String[] args, Marriage marriage) {
        String homeName = (args.length == 2) ? args[1] : "default";
        Location home = marriage.getHome(homeName);

        if (home == null) {
            Langer.sendMessage(player, "marry.home.not-found", "&cHome not found.");
            return;
        }

        player.teleportAsync(home);
        Langer.sendMessage(player, "marry.home.teleporting", "&aYou have been teleported to {0}.", homeName);
    }

    private void displayMarriageInfo(Player player, MarryPlayer marryPlayer, Marriage marriage) {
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
