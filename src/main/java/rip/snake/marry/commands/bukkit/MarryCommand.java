package rip.snake.marry.commands.bukkit;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.listeners.player.ChatListener;
import rip.snake.marry.players.LocalPlayer;
import rip.snake.marry.utils.Langer;
import rip.snake.marry.utils.MarryListMenu;
import rip.snake.marry.utils.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import static rip.snake.marry.utils.StringUtils.cf;

public class MarryCommand implements CommandExecutor, TabCompleter {

    private final Marry plugin = Marry.getInstance();

    public MarryCommand() {
        plugin.getCommand("marry").setExecutor(this);
        plugin.getCommand("marry").setTabCompleter(this);
    }

    private static @NotNull List<String> getSuggestions(Player senderPlayer, MarryPlayer player) {
        List<String> suggestions = new ArrayList<>(
                List.of("genre", "list")
        );

        if (player.getMarriageId() != null) {
            suggestions.add("set-home");
            suggestions.add("del-home");
            suggestions.add("home");
            suggestions.add("divorce");
            suggestions.add("chest");
            suggestions.add("kiss");
            suggestions.add("hug");
            suggestions.add("gift");
            suggestions.add("tp");
            suggestions.add("chat");
            suggestions.add("info");
            suggestions.add("status");
            suggestions.add("seen");
            suggestions.add("list");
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
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (!(sender instanceof Player senderPlayer)) return true;
        MarryPlayer player = plugin.getPlayers().getPlayer(senderPlayer.getUniqueId());

        if (!sender.hasPermission("marry.use")) {
            Langer.sendMessage(senderPlayer, "no-permission", "&cYou don't have permission to use this command.");
            return true;
        }

        if (player == null) {
            Langer.sendMessage(senderPlayer, "player-error", "&cError while getting player data.");
            return true;
        }

        if (args.length == 0) {
            if (player.getMarriageId() == null) {
                Langer.sendMessage(senderPlayer, "help.default", "&c/marry <player/accept/deny>");
            } else {
                Langer.sendMessage(senderPlayer, "help.default-married", "&c/marry <set-home|del-home|home>");
            }
            return true;
        }

        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(senderPlayer.getName());
        String slot = args[0];

        if (handleGenre(senderPlayer, player, args)) return true;
        if (slot.equalsIgnoreCase("list")) {
            handleList(senderPlayer, args);
            return true;
        }
        if (player.getMarriageId() != null) {
            handleMarriedCommands(senderPlayer, args);
        } else {
            handleSingleCommands(senderPlayer, args, localPlayer, slot);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
        if (!(sender instanceof Player senderPlayer)) return List.of();

        MarryPlayer player = plugin.getPlayers().getPlayer(senderPlayer.getUniqueId());
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(senderPlayer.getName());

        if (args.length == 1) {
            if (localPlayer != null && !localPlayer.getMarriageRequests().isEmpty()) {
                return new ArrayList<>(localPlayer.getMarriageRequests().keySet());
            }
        }
        if (args.length == 2) {
            String slot = args[0];

            if (slot.equalsIgnoreCase("genre")) {
                ConfigurationSection genresSection = plugin.getConfig().getConfigurationSection("genres");
                if (genresSection != null) {
                    return new ArrayList<>(genresSection.getKeys(false));
                }
            }
        }

        return getSuggestions(senderPlayer, player);
    }

    private void handleSingleCommands(Player senderPlayer, String[] args, LocalPlayer localPlayer, String slot) {
        if (slot.equalsIgnoreCase("accept")) {
            if (args.length == 2) {
                localPlayer.acceptMarryRequest(args[1]);
            } else {
                Langer.sendMessage(senderPlayer, "help.accept", "&c/marry accept <player>");
            }
        } else if (slot.equalsIgnoreCase("deny")) {
            if (args.length == 2) {
                localPlayer.denyMarryRequest(args[1]);
            } else {
                Langer.sendMessage(senderPlayer, "help.deny", "&c/marry deny <player>");
            }
        } else {
            handleMarryRequest(senderPlayer, slot);
        }
    }

    private void handleMarryRequest(Player senderPlayer, String slot) {
        Player target = Bukkit.getPlayer(slot);

        if (target == null) {
            Langer.sendMessage(senderPlayer, "marry.offline", "&c{0} is offline.", slot);
            return;
        }

        if (target.getName().equalsIgnoreCase(senderPlayer.getName())) {
            Langer.sendMessage(senderPlayer, "marry.self", "&cYou can't marry yourself.");
            return;
        }

        MarryPlayer targetPlayer = plugin.getPlayers().getPlayer(target.getUniqueId());

        if (targetPlayer.getMarriageId() != null) {
            Langer.sendMessage(senderPlayer, "marry.already-married-partner", "&c{0} is already married.", target.getName());
            return;
        }

        Langer.sendMessage(senderPlayer, "marry.proposal-sender", "&aYou have sent a marry request to {0}.", target.getName());
        plugin.getLocalPlayers().getLocalPlayer(target.getName()).addMarryRequest(plugin.getPlayers().getPlayer(senderPlayer.getUniqueId()));
    }

    private void handleMarriedCommands(Player player, String[] args) {
        MarryPlayer marryPlayer = plugin.getPlayers().getPlayer(player.getUniqueId());
        Marriage marriage = plugin.getMarriages().getMarriage(marryPlayer.getMarriageId());

        if (marriage == null) {
            Langer.sendMessage(player, "marry.not-found", "&cMarriage not found.");
            return;
        }

        String slot = args[0];

        switch (slot.toLowerCase(Locale.ROOT)) {
            case "set-home", "sethome" -> setHome(player, args, marriage);
            case "del-home", "delhome" -> deleteHome(player, args, marriage);
            case "home" -> teleportHome(player, args, marriage);
            case "divorce" -> handleDivorce(player, marryPlayer, marriage);
            case "chest" -> handleChest(player, marriage);
            case "kiss" -> handleKiss(player, marriage);
            case "hug" -> handleHug(player, marriage);
            case "gift" -> handleGift(player, marriage);
            case "tp" -> handleTp(player, marryPlayer, marriage);
            case "tpaccept" -> handleTpAcceptDeny(player, true);
            case "tpdeny" -> handleTpAcceptDeny(player, false);
            case "chat" -> handleChat(player, marriage, args);
            case "info" -> handleInfo(player, marriage);
            case "status" -> handleStatus(player, marriage);
            case "seen" -> handleSeen(player, marriage);
            case "accept", "deny" -> handleDivorceAcceptDeny(player, marriage, slot.toLowerCase(Locale.ROOT));
            default -> Langer.sendMessage(player, "invalid-command", "&cInvalid command.");
        }
    }

    private void handleKiss(Player player, Marriage marriage) {
        MarryPlayer oppositePlayer = marriage.getOppositePlayer(player.getUniqueId());
        Player partner = Bukkit.getPlayer(oppositePlayer.getUniqueId());

        if (partner == null) {
            Langer.sendMessage(player, "partner.offline", "&cYour partner is offline.");
            return;
        }

        Langer.sendMessage(player, "kiss.sender", "&aYou kissed {0}.", partner.getName());
        Langer.sendMessage(partner, "kiss.receiver", "&d{0} kissed you.", player.getName());
    }

    private void handleHug(Player player, Marriage marriage) {
        MarryPlayer oppositePlayer = marriage.getOppositePlayer(player.getUniqueId());
        Player partner = Bukkit.getPlayer(oppositePlayer.getUniqueId());

        if (partner == null) {
            Langer.sendMessage(player, "partner.offline", "&cYour partner is offline.");
            return;
        }

        Langer.sendMessage(player, "hug.sender", "&aYou hugged {0}.", partner.getName());
        Langer.sendMessage(partner, "hug.receiver", "&d{0} hugged you.", player.getName());
    }

    private void handleGift(Player player, Marriage marriage) {
        MarryPlayer oppositePlayer = marriage.getOppositePlayer(player.getUniqueId());
        Player partner = Bukkit.getPlayer(oppositePlayer.getUniqueId());

        if (partner == null) {
            Langer.sendMessage(player, "partner.offline", "&cYour partner is offline.");
            return;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            Langer.sendMessage(player, "gift.no-item", "&cYou must hold an item in your hand.");
            return;
        }

        player.getInventory().setItemInMainHand(null);
        if (partner.getInventory().firstEmpty() == -1) {
            partner.getWorld().dropItem(partner.getLocation(), item);
            Langer.sendMessage(partner, "gift.inventory-full", "&cYour inventory is full, the gift was dropped on the ground.");
        } else {
            partner.getInventory().addItem(item);
        }

        Langer.sendMessage(player, "gift.sender", "&aYou gave a gift to {0}.", partner.getName());
        Langer.sendMessage(partner, "gift.receiver", "&d{0} gave you a gift.", player.getName());
    }

    private void handleTp(Player player, MarryPlayer marryPlayer, Marriage marriage) {
        MarryPlayer oppositePlayer = marriage.getOppositePlayer(player.getUniqueId());
        Player partner = Bukkit.getPlayer(oppositePlayer.getUniqueId());

        if (partner == null) {
            Langer.sendMessage(player, "partner.offline", "&cYour partner is offline.");
            return;
        }

        LocalPlayer partnerLocal = plugin.getLocalPlayers().getLocalPlayer(oppositePlayer.getUsername());
        if (partnerLocal == null) return;

        partnerLocal.addTpRequest(marryPlayer);
    }

    private void handleTpAcceptDeny(Player player, boolean accept) {
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(player.getName());
        if (localPlayer == null) return;

        if (accept) {
            localPlayer.acceptTpRequest();
        } else {
            localPlayer.denyTpRequest();
        }
    }

    private void handleChat(Player player, Marriage marriage, String[] args) {
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(player.getName());
        if (localPlayer == null) return;

        if (args.length == 1) {
            localPlayer.setMarryChatEnabled(!localPlayer.isMarryChatEnabled());
            Langer.sendMessage(player,
                    localPlayer.isMarryChatEnabled() ? "chat.enabled" : "chat.disabled",
                    localPlayer.isMarryChatEnabled() ? "&aMarry chat enabled." : "&cMarry chat disabled.");
            return;
        }

        String message = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        ChatListener.sendMarriageMessage(player, marriage, message);
    }

    private void handleInfo(Player player, Marriage marriage) {
        MarryPlayer oppositePlayer = marriage.getOppositePlayer(player.getUniqueId());
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        String startDate = marriage.getStartDate() == null ? "N/A" : dateFormat.format(marriage.getStartDate());

        Langer.sendMessage(player, "info.header", "&d&l--- Matrimonio ---");
        Langer.sendMessage(player, "info.partner", "&7Pareja: &f{0}", oppositePlayer.getUsername());
        Langer.sendMessage(player, "info.since", "&7Casados desde: &f{0}", startDate);
        Langer.sendMessage(player, "info.time", "&7Tiempo juntos: &f{0}", StringUtils.formatTime(marriage.calculateDatingTime()));

        if (oppositePlayer.isOnline()) {
            Langer.sendMessage(player, "info.online", "&7Estado: &aEn linea");
        } else {
            Langer.sendMessage(player, "info.offline", "&7Estado: &cDesconectado hace {0}", getLastSeen(oppositePlayer));
        }

        if (marriage.getHome("default") != null) {
            Langer.sendMessage(player, "info.home-set", "&7Hogar: &aEstablecido");
        } else {
            Langer.sendMessage(player, "info.home-not-set", "&7Hogar: &cNo establecido");
        }
    }

    private void handleStatus(Player player, Marriage marriage) {
        MarryPlayer oppositePlayer = marriage.getOppositePlayer(player.getUniqueId());

        if (oppositePlayer.isOnline()) {
            Langer.sendMessage(player, "status.online", "&d❤ &fCasado/a con {0} &7— &aen linea", oppositePlayer.getUsername());
        } else {
            Langer.sendMessage(player, "status.offline", "&d❤ &fCasado/a con {0} &7— &cdesconectado hace {1}", oppositePlayer.getUsername(), getLastSeen(oppositePlayer));
        }
    }

    private void handleSeen(Player player, Marriage marriage) {
        MarryPlayer oppositePlayer = marriage.getOppositePlayer(player.getUniqueId());

        if (oppositePlayer.isOnline()) {
            Langer.sendMessage(player, "seen.online", "&a{0} esta en linea ahora.", oppositePlayer.getUsername());
        } else if (oppositePlayer.getLastOnline() == null) {
            Langer.sendMessage(player, "seen.never", "&cNo hay registro de conexion de {0}.", oppositePlayer.getUsername());
        } else {
            Langer.sendMessage(player, "seen.offline", "&7{0} se conecto por ultima vez hace {1}.", oppositePlayer.getUsername(), getLastSeen(oppositePlayer));
        }
    }

    private String getLastSeen(MarryPlayer marryPlayer) {
        Date lastOnline = marryPlayer.getLastOnline();
        if (lastOnline == null) return "N/A";
        return StringUtils.formatTime(System.currentTimeMillis() - lastOnline.getTime());
    }

    private void handleList(Player player, String[] args) {
        int page = 1;
        if (args.length == 2) {
            try {
                page = Integer.parseInt(args[1]);
            } catch (NumberFormatException ignored) {
            }
        }
        MarryListMenu.open(player, Math.max(page, 1));
    }

    private void handleDivorceAcceptDeny(Player player, Marriage marriage, String slot) {
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(player.getName());
        if (slot.equalsIgnoreCase("deny")) {
            localPlayer.denyDivorceRequest(marriage.getOppositePlayer(player.getUniqueId()).getUsername());
        } else {
            localPlayer.acceptDivorceRequest(marriage.getOppositePlayer(player.getUniqueId()).getUsername());
        }
    }

    private void handleChest(Player player, Marriage marriage) {
        if (marriage.getSharedInventory() == null) {
            Langer.sendMessage(player, "chest.not-found", "&cShared chest not found.");
            return;
        }

        player.openInventory(marriage.getSharedInventory());
    }

    private void setHome(Player player, String[] args, Marriage marriage) {
        String homeName = /*(args.length == 2) ? args[1] :*/ "default";
        marriage.addHome(homeName, player.getLocation());

        String defaultHomeName = Langer.getMessage("home.default-name", "default");
        String placeholder = homeName.equals("default") ? defaultHomeName : homeName;

        Langer.sendMessage(player, "home.set", "&aYou have set {0} as your marry home.", placeholder);
    }

    private void deleteHome(Player player, String[] args, Marriage marriage) {
        String homeName = /*(args.length == 2) ? args[1] :*/ "default";

        if (marriage.getHome(homeName) == null) {
            Langer.sendMessage(player, "home.not-found", "&cHome not found.");
            return;
        }

        marriage.removeHome(homeName);

        String defaultHomeName = Langer.getMessage("home.default-name", "default");
        String placeholder = homeName.equals("default") ? defaultHomeName : homeName;

        Langer.sendMessage(player, "home.del", "&aYou have deleted {0} as your marry home.", placeholder);
    }

    private void teleportHome(Player player, String[] args, Marriage marriage) {
        String homeName = /*(args.length == 2) ? args[1] :*/ "default";
        Location home = marriage.getHome(homeName);

        if (home == null) {
            Langer.sendMessage(player, "home.not-found", "&cHome not found.");
            return;
        }

        player.teleportAsync(home);
        Langer.sendMessage(player, "home.teleporting", "&aYou have been teleported to {0}.", homeName);
    }

    private boolean handleGenre(Player player, MarryPlayer marryPlayer, String[] args) {
        if (!args[0].equalsIgnoreCase("genre")) return false;

        if (args.length == 1) {
            Langer.sendMessage(player, "genre.help", "&c/marry genre <genre>");
            return true;
        }

        String genre = args[1];
        String prefix = plugin.getConfig().getString("genres." + genre, null);

        if (prefix == null) {
            Langer.sendMessage(player, "genre.not-found", "&cGenre not found.");
            return true;
        }

        marryPlayer.setGenre(genre);
        Langer.sendMessage(player, "genre.set", "&aYou have set your genre to {0}.", genre);
        return true;
    }

    private void handleDivorce(Player player, MarryPlayer marryPlayer, Marriage marriage) {
        if (!plugin.getConfig().getBoolean("divorce.can-divorce", true)) {
            Langer.sendMessage(player, "divorce.disabled", "&cDivorce is disabled.");
            return;
        }

        boolean needPartnerOnline = plugin.getConfig().getBoolean("divorce.need-partner-online", false);
        int divorceOfflineTimeNeeded = plugin.getConfig().getInt("divorce.offline-time-needed", 30);

        MarryPlayer oppositePlayer = marriage.getOppositePlayer(player.getUniqueId());
        Player partner = Bukkit.getPlayer(oppositePlayer.getUniqueId());

        // Check if partner needs to be online for divorce
        if (needPartnerOnline) {
            // Partner must be online
            if (partner == null) {
                Langer.sendMessage(player, "partner.offline", "&cYour partner is offline.");
                return;
            }

            plugin.getLocalPlayers().getLocalPlayer(oppositePlayer.getUsername()).addDivorceRequest(marryPlayer);
            return;
        } else {
            // Partner does not need to be online but check if offline time is enough
            int elapsedTimeSinceOffline = oppositePlayer.getElapsedTimeSinceOffline();
            boolean isElapseTimeEnough = (elapsedTimeSinceOffline / 1000) >= divorceOfflineTimeNeeded;

            if (!isElapseTimeEnough && !oppositePlayer.isOnline()) {
                int remainingTime = (divorceOfflineTimeNeeded * 1000) - elapsedTimeSinceOffline;
                Langer.sendMessage(player, "partner.not-offline", "&cYour partner has not been offline long enough. Wait {0}", StringUtils.formatTime(remainingTime));
                return;
            }

            if (oppositePlayer.isOnline()) {
                plugin.getLocalPlayers().getLocalPlayer(oppositePlayer.getUsername()).addDivorceRequest(marryPlayer);
                return;
            }
        }

        plugin.getMarriages().divorceAsync(marryPlayer).thenAccept(divorced -> {
            if (divorced) {
                Langer.sendMessage(player, "divorce.divorced", "&aYou have divorced your partner.", oppositePlayer.getUsername());
            } else {
                Langer.sendMessage(player, "divorce.error", "&cError while divorcing.");
            }
        });
    }

}