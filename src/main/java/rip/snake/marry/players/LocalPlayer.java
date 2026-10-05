package rip.snake.marry.players;

import lombok.Data;
import net.jodah.expiringmap.ExpiringMap;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.utils.Langer;

import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Data
public class LocalPlayer {

    private final MarryPlayer player;

    private final Map<String, MarryPlayer> marriageRequests = ExpiringMap.builder()
            .maxSize(100)
            .asyncExpirationListener(this::onMarryExpiration)
            .expiration(30, TimeUnit.SECONDS)
            .build();
    private final Map<String, MarryPlayer> divorceRequests = ExpiringMap.builder()
            .maxSize(100)
            .asyncExpirationListener(this::onDivorceExpiration)
            .expiration(30, TimeUnit.SECONDS)
            .build();
    private final Map<String, MarryPlayer> tpRequests = ExpiringMap.builder()
            .maxSize(100)
            .asyncExpirationListener(this::onTpExpiration)
            .expiration(30, TimeUnit.SECONDS)
            .build();

    private boolean marryChatEnabled;

    public LocalPlayer(MarryPlayer player) {
        this.player = player;
    }

    /**
     * Adds a marriage request from another player.
     *
     * @param requestPlayer The player sending the request.
     */
    public void addMarryRequest(MarryPlayer requestPlayer) {
        Player playerEntity = Bukkit.getPlayer(this.player.getUniqueId());
        if (playerEntity == null) return;

        this.marriageRequests.put(requestPlayer.getUsername().toLowerCase(Locale.ROOT), requestPlayer);
        Langer.sendMessage(playerEntity, "marry.proposal",
                "&a{0} has sent a marry request to you. <click:run_command:'/marry accept {0}'><green>Click to accept</click> " +
                        "<click:run_command:'/marry deny {0}'><red>Click to deny</click>",
                requestPlayer.getUsername());
    }

    /**
     * Handles a marriage request by accepting or denying it.
     *
     * @param username The username of the player whose request is being handled.
     * @param accept   True to accept the request, false to deny it.
     */
    private void handleMarryRequest(String username, boolean accept) {
        Player localPlayer = Bukkit.getPlayer(this.player.getUniqueId());
        if (localPlayer == null) return;

        MarryPlayer requestMarryPlayer = this.marriageRequests.remove(username.toLowerCase(Locale.ROOT));


        if (requestMarryPlayer == null) {
            Langer.sendMessage(localPlayer, "marry.no-request", "&cNo request found from {0}.", username);
            return;
        }

        if (!requestMarryPlayer.isOnline()) {
            Langer.sendMessage(localPlayer, "marry.offline", "&c{0} is offline.", username);
            return;
        }

        if (accept) {
            createMarriage(requestMarryPlayer);
            Langer.sendMessage(localPlayer, "marry.accepted-sender", "&aYou have accepted the marry request from {0}.", username);
            Langer.sendMessage(requestMarryPlayer.getBukkitPlayer(), "marry.accepted", "&aYour marry request to {0} has been accepted.", this.player.getUsername());
        } else {
            sendMarryDenialMessages(localPlayer, requestMarryPlayer);
        }
    }

    /**
     * Denies a marriage request from a specified username.
     *
     * @param username The username of the player whose request is being denied.
     */
    public void denyMarryRequest(String username) {
        handleMarryRequest(username, false);
    }

    /**
     * Accepts a marriage request from a specified username.
     *
     * @param username The username of the player whose request is being accepted.
     */
    public void acceptMarryRequest(String username) {
        handleMarryRequest(username, true);
    }

    /**
     * Handles expiration of a marriage request.
     *
     * @param key           The key of the expired entry.
     * @param requestPlayer The player whose request expired.
     */
    private void onMarryExpiration(String key, MarryPlayer requestPlayer) {
        Player player = Bukkit.getPlayer(requestPlayer.getUniqueId());
        if (player == null) return;
        Langer.sendMessage(player, "marry.expired", "&c{0} did not respond to your request.",
                this.player.getUsername());
    }

    /**
     * Sends denial messages to both involved players.
     *
     * @param localPlayer        The local player who denied the request.
     * @param requestMarryPlayer The player whose request was denied.
     */
    private void sendMarryDenialMessages(Player localPlayer, MarryPlayer requestMarryPlayer) {
        Player requestPlayer = Bukkit.getPlayer(requestMarryPlayer.getUniqueId());
        if (requestPlayer != null) {
            Langer.sendMessage(localPlayer, "marry.denied-sender", "&cYou have denied the marry request from {0}.", requestPlayer.getName());
            Langer.sendMessage(requestPlayer, "marry.denied", "&cYour marry request to {0} has been denied.", this.player.getUsername());
        }
    }

    /**
     * Creates a marriage between the local player and another player.
     *
     * @param requestMarryPlayer The player being married to.
     */
    private void createMarriage(MarryPlayer requestMarryPlayer) {
        Marriage marriage = new Marriage();
        marriage.setPlayer_one(this.player);
        marriage.setPlayer_two(requestMarryPlayer);
        marriage.setStartDate(new Date());

        // Save the marriage and update players asynchronously
        Bukkit.getScheduler().runTaskAsynchronously(Marry.getInstance(), () -> {
            ObjectId marriageId = Marry.getInstance().getMarriages().createMarriage(marriage);
            this.player.setMarriageId(marriageId);
            requestMarryPlayer.setMarriageId(marriageId);

            Marry.getInstance().getPlayers().savePlayer(this.player.getUniqueId(), false);
            Marry.getInstance().getPlayers().savePlayer(requestMarryPlayer.getUniqueId(), false);

            Langer.broadcastMessage("marry.global-announcement", "&a{0} and {1} are now married!",
                    this.player.getUsername(), requestMarryPlayer.getUsername());
        });
    }

    /**
     * Adds a divorce request from another player.
     *
     * @param requestPlayer The player sending the request.
     */
    public void addDivorceRequest(MarryPlayer requestPlayer) {
        Player playerEntity = Bukkit.getPlayer(this.player.getUniqueId());
        if (playerEntity == null) return;

        this.divorceRequests.put(requestPlayer.getUsername().toLowerCase(Locale.ROOT), requestPlayer);
        Langer.sendMessage(playerEntity, "divorce.request",
                "&c{0} has sent a divorce request to you. <click:run_command:'/marry accept {0}'><red>Click to accept</click> " +
                        "<click:run_command:'/marry deny {0}'><green>Click to deny</click>",
                requestPlayer.getUsername());
        Langer.sendMessage(requestPlayer.getBukkitPlayer(), "divorce.request-sender",
                "&cYou have sent a divorce request to {0}.", this.player.getUsername());
    }

    /**
     * Handles a divorce request by accepting or denying it.
     *
     * @param username The username of the player whose request is being handled.
     * @param accept   True to accept the request, false to deny it.
     */
    private void handleDivorceRequest(String username, boolean accept) {
        Player localPlayer = Bukkit.getPlayer(this.player.getUniqueId());
        if (localPlayer == null) return;

        MarryPlayer requestDivorcePlayer = this.divorceRequests.remove(username.toLowerCase(Locale.ROOT));
        if (requestDivorcePlayer == null) {
            Langer.sendMessage(localPlayer, "divorce.no-request", "&cNo request found from {0}.", username);
            return;
        }

        if (accept) {
            endMarriage(requestDivorcePlayer);
            Langer.sendMessage(localPlayer, "divorce.accepted-sender", "&aYou have accepted the divorce request from {0}.", username);
            Langer.sendMessage(requestDivorcePlayer.getBukkitPlayer(), "divorce.accepted", "&aYour divorce request to {0} has been accepted.", this.player.getUsername());
        } else {
            sendDivorceDenialMessages(localPlayer, requestDivorcePlayer);
        }
    }

    /**
     * Denies a divorce request from a specified username.
     *
     * @param username The username of the player whose request is being denied.
     */
    public void denyDivorceRequest(String username) {
        handleDivorceRequest(username, false);
    }

    /**
     * Accepts a divorce request from a specified username.
     *
     * @param username The username of the player whose request is being accepted.
     */
    public void acceptDivorceRequest(String username) {
        handleDivorceRequest(username, true);
    }

    /**
     * Handles expiration of a divorce request.
     *
     * @param key           The key of the expired entry.
     * @param requestPlayer The player whose request expired.
     */
    private void onDivorceExpiration(String key, MarryPlayer requestPlayer) {
        Player player = Bukkit.getPlayer(requestPlayer.getUniqueId());
        if (player == null) return;
        Langer.sendMessage(player, "divorce.expired",
                "&c{0} did not respond to your request.",
                this.player.getUsername());
    }

    /**
     * Sends denial messages to both involved players.
     *
     * @param localPlayer          The local player who denied the request.
     * @param requestDivorcePlayer The player whose request was denied.
     */
    private void sendDivorceDenialMessages(Player localPlayer, MarryPlayer requestDivorcePlayer) {
        Player requestPlayer = Bukkit.getPlayer(requestDivorcePlayer.getUniqueId());
        if (requestPlayer != null) {
            Langer.sendMessage(localPlayer, "divorce.denied-sender", "&cYou have denied the divorce request from {0}.", requestPlayer.getName());
            Langer.sendMessage(requestPlayer, "divorce.denied", "&cYour divorce request to {0} has been denied.", this.player.getUsername());
        }
    }

    /**
     * Adds a teleport request from the partner.
     *
     * @param requestPlayer The player sending the request.
     */
    public void addTpRequest(MarryPlayer requestPlayer) {
        Player playerEntity = Bukkit.getPlayer(this.player.getUniqueId());
        if (playerEntity == null) return;

        this.tpRequests.put(requestPlayer.getUsername().toLowerCase(Locale.ROOT), requestPlayer);
        Langer.sendMessage(playerEntity, "tp.request",
                "&d{0} quiere teletransportarse hacia ti. <click:run_command:'/marry tpaccept'><green>Aceptar</green></click> " +
                        "<click:run_command:'/marry tpdeny'><red>Rechazar</red></click>",
                requestPlayer.getUsername());
        Langer.sendMessage(requestPlayer.getBukkitPlayer(), "tp.request-sender",
                "&aHas enviado una solicitud de teleport a {0}.", this.player.getUsername());
    }

    /**
     * Handles the pending teleport request by accepting or denying it.
     *
     * @param accept True to accept the request, false to deny it.
     */
    private void handleTpRequest(boolean accept) {
        Player localPlayer = Bukkit.getPlayer(this.player.getUniqueId());
        if (localPlayer == null) return;

        MarryPlayer requestPlayer = this.tpRequests.values().stream().findFirst().orElse(null);
        if (requestPlayer == null) {
            Langer.sendMessage(localPlayer, "tp.no-request", "&cNo tienes ninguna solicitud de teleport.");
            return;
        }

        this.tpRequests.remove(requestPlayer.getUsername().toLowerCase(Locale.ROOT));

        Player requester = Bukkit.getPlayer(requestPlayer.getUniqueId());
        if (requester == null) {
            Langer.sendMessage(localPlayer, "tp.requester-offline", "&c{0} ya no esta en linea.", requestPlayer.getUsername());
            return;
        }

        if (accept) {
            requester.teleportAsync(localPlayer.getLocation());
            Langer.sendMessage(requester, "tp.teleported", "&aFuiste teletransportado hacia {0}.", this.player.getUsername());
            Langer.sendMessage(localPlayer, "tp.accepted-sender", "&aAceptaste la solicitud de teleport de {0}.", requestPlayer.getUsername());
        } else {
            Langer.sendMessage(localPlayer, "tp.denied-sender", "&cRechazaste la solicitud de teleport de {0}.", requestPlayer.getUsername());
            Langer.sendMessage(requester, "tp.denied", "&c{0} rechazo tu solicitud de teleport.", this.player.getUsername());
        }
    }

    /**
     * Accepts the pending teleport request.
     */
    public void acceptTpRequest() {
        handleTpRequest(true);
    }

    /**
     * Denies the pending teleport request.
     */
    public void denyTpRequest() {
        handleTpRequest(false);
    }

    /**
     * Handles expiration of a teleport request.
     *
     * @param key           The key of the expired entry.
     * @param requestPlayer The player whose request expired.
     */
    private void onTpExpiration(String key, MarryPlayer requestPlayer) {
        Player player = Bukkit.getPlayer(requestPlayer.getUniqueId());
        if (player == null) return;
        Langer.sendMessage(player, "tp.expired", "&cTu solicitud de teleport a {0} ha expirado.", this.player.getUsername());
    }

    /**
     * Ends the marriage between the local player and another player.
     *
     * @param requestDivorcePlayer The player being divorced from.
     */
    private void endMarriage(MarryPlayer requestDivorcePlayer) {
        Marriage marriage = Marry.getInstance().getMarriages().getMarriage(this.player.getMarriageId());
        if (marriage != null) {
            // Remove the marriage and update players asynchronously
            Bukkit.getScheduler().runTaskAsynchronously(Marry.getInstance(), () -> {
                Marry.getInstance().getMarriages().removeMarriage(marriage.getId());
                this.player.setMarriageId(null);
                requestDivorcePlayer.setMarriageId(null);

                Marry.getInstance().getPlayers().savePlayer(this.player.getUniqueId(), false);
                Marry.getInstance().getPlayers().savePlayer(requestDivorcePlayer.getUniqueId(), false);

                Langer.broadcastMessage("divorce.global-announcement", "&c{0} and {1} have divorced!",
                        this.player.getUsername(), requestDivorcePlayer.getUsername());
            });
        }
    }

}
