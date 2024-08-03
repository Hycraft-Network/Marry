package rip.snake.marry.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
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
        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register("marry", this));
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

        String command = args[0].toLowerCase();

        if (player.getMarriageId() != null) {
            handleMarriedCommands(senderPlayer, command, args);
            return;
        }

        handleSingleCommands(senderPlayer, localPlayer, command, args);
    }

    private void handleSingleCommands(Player senderPlayer, LocalPlayer localPlayer, String command, String[] args) {
        switch (command) {
            case "accept":
                handleAcceptCommand(senderPlayer, localPlayer, args);
                break;
            case "deny":
                handleDenyCommand(senderPlayer, localPlayer, args);
                break;
            default:
                handleMarryRequest(senderPlayer, command);
                break;
        }
    }

    private void handleAcceptCommand(Player senderPlayer, LocalPlayer localPlayer, String[] args) {
        if (args.length != 2) {
            Langer.sendMessage(senderPlayer, "marry.accept-help", "&c/marry accept <player>");
            return;
        }
        localPlayer.acceptRequest(args[1]);
    }

    private void handleDenyCommand(Player senderPlayer, LocalPlayer localPlayer, String[] args) {
        if (args.length != 2) {
            Langer.sendMessage(senderPlayer, "marry.deny-help", "&c/marry deny <player>");
            return;
        }
        localPlayer.denyRequest(args[1]);
    }

    private void handleMarryRequest(Player senderPlayer, String targetName) {
        Player target = Bukkit.getPlayer(targetName);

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

        LocalPlayer targetLocalPlayer = plugin.getLocalPlayers().getLocalPlayer(target.getName());
        Langer.sendMessage(senderPlayer, "marry.marry-request", "&aYou have sent a marry request to {0}.", target.getName());
        targetLocalPlayer.addRequest(plugin.getPlayers().getPlayer(senderPlayer.getUniqueId()));
    }

    @Override
    public @NotNull Collection<String> suggest(@NotNull CommandSourceStack commandSourceStack, @NotNull String[] args) {
        if (args.length > 1) return List.of();

        CommandSender sender = commandSourceStack.getSender();
        if (!(sender instanceof Player senderPlayer)) return List.of();

        MarryPlayer player = plugin.getPlayers().getPlayer(senderPlayer.getUniqueId());
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(senderPlayer.getName());

        if (args.length == 1) {
            return getSingleCommandSuggestions(localPlayer, player, senderPlayer);
        }

        return new ArrayList<>();
    }

    private Collection<String> getSingleCommandSuggestions(LocalPlayer localPlayer, MarryPlayer player, Player senderPlayer) {
        if (localPlayer == null || localPlayer.getMarriageRequests().isEmpty()) return List.of();

        List<String> suggestions = new ArrayList<>(localPlayer.getMarriageRequests().keySet());
        suggestions.add("accept");

        if (player.getMarriageId() != null) {
            suggestions.add("set-home");
            suggestions.add("del-home");
            suggestions.add("home");
        } else {
            Bukkit.getOnlinePlayers().stream()
                    .filter(onlinePlayer -> !onlinePlayer.getName().equalsIgnoreCase(senderPlayer.getName()))
                    .forEach(onlinePlayer -> suggestions.add(onlinePlayer.getName()));
        }

        return suggestions;
    }

    private void handleMarriedCommands(Player player, String command, String[] args) {
        MarryPlayer marryPlayer = plugin.getPlayers().getPlayer(player.getUniqueId());
        Marriage marriage = plugin.getMarriages().getMarriage(marryPlayer.getMarriageId());

        if (marriage == null) {
            Langer.sendMessage(player, "marry.marriage-not-found", "&cMarriage not found.");
            return;
        }

        switch (command) {
            case "set-home":
                handleSetHomeCommand(player, marriage, args);
                break;
            case "del-home":
                handleDelHomeCommand(player, marriage, args);
                break;
            case "home":
                handleHomeCommand(player, marriage, args);
                break;
            case "info":
                handleInfoCommand(player, marriage, marryPlayer);
                break;
            default:
                Langer.sendMessage(player, "marry.married-help", "&c/marry <set-home|del-home|home>");
                break;
        }
    }

    private void handleSetHomeCommand(Player player, Marriage marriage, String[] args) {
        String homeName = args.length == 2 ? args[1] : "default";
        marriage.addHome(homeName, player.getLocation());
        Langer.sendMessage(player, "marry.home.set", "&aYou have been set {0} as your marry home.", homeName);
    }

    private void handleDelHomeCommand(Player player, Marriage marriage, String[] args) {
        String homeName = args.length == 2 ? args[1] : "default";

        if (marriage.getHome(homeName) == null) {
            Langer.sendMessage(player, "marry.home.not-found", "&cHome not found.");
            return;
        }

        marriage.removeHome(homeName);
        Langer.sendMessage(player, "marry.home.del", "&aYou have deleted {0} as your marry home.", homeName);
    }

    private void handleHomeCommand(Player player, Marriage marriage, String[] args) {
        String homeName = args.length == 2 ? args[1] : "default";
        Location home = marriage.getHome(homeName);

        if (home == null) {
            Langer.sendMessage(player, "marry.home.not-found", "&cHome not found.");
            return;
        }

        player.teleportAsync(home);
        Langer.sendMessage(player, "marry.home.teleporting", "&aYou have been teleported to {0}.", homeName);
    }

    private void handleInfoCommand(Player player, Marriage marriage, MarryPlayer marryPlayer) {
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
