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
            .asyncExpirationListener(this::onExpiration)
            .expiration(30, TimeUnit.SECONDS)
            .build();

    public LocalPlayer(MarryPlayer player) {
        this.player = player;
    }

    /**
     * Adds a marriage request from another player.
     * @param requestPlayer The player sending the request.
     */
    public void addRequest(MarryPlayer requestPlayer) {
        Player playerEntity = Bukkit.getPlayer(this.player.getUniqueId());
        if (playerEntity == null) return;

        this.marriageRequests.put(requestPlayer.getUsername().toLowerCase(Locale.ROOT), requestPlayer);
        Langer.sendMessage(playerEntity, "marry.receive-marry-request",
                "&a{0} has sent a marry request to you. <click:run_command:'/marry accept {1}'><green>Click to accept</click> " +
                        "<click:run_command:'/marry deny {1}'><red>Click to deny</click>",
                this.player.getUsername(), requestPlayer.getUsername());
    }

    /**
     * Handles a marriage request by accepting or denying it.
     * @param username The username of the player whose request is being handled.
     * @param accept True to accept the request, false to deny it.
     */
    private void handleRequest(String username, boolean accept) {
        Player localPlayer = Bukkit.getPlayer(this.player.getUniqueId());
        if (localPlayer == null) return;

        MarryPlayer requestMarryPlayer = this.marriageRequests.remove(username.toLowerCase(Locale.ROOT));
        if (requestMarryPlayer == null) {
            Langer.sendMessage(localPlayer, "marry.no-request-found", "&cNo request found from {0}.", username);
            return;
        }

        if (accept) {
            createMarriage(requestMarryPlayer);
            Langer.sendMessage(localPlayer, "marry.accepted", "&aYou have accepted the marry request from {0}.", username);
        } else {
            sendDenialMessages(localPlayer, requestMarryPlayer);
        }
    }

    /**
     * Denies a marriage request from a specified username.
     * @param username The username of the player whose request is being denied.
     */
    public void denyRequest(String username) {
        handleRequest(username, false);
    }

    /**
     * Accepts a marriage request from a specified username.
     * @param username The username of the player whose request is being accepted.
     */
    public void acceptRequest(String username) {
        handleRequest(username, true);
    }

    /**
     * Handles expiration of a marriage request.
     * @param key The key of the expired entry.
     * @param requestPlayer The player whose request expired.
     */
    private void onExpiration(String key, MarryPlayer requestPlayer) {
        Player player = Bukkit.getPlayer(requestPlayer.getUniqueId());
        if (player == null) return;
        Langer.sendMessage(player, "marry.player-request-expired",
                "&c{0} did not respond to your request.",
                this.player.getUsername());
    }

    /**
     * Sends denial messages to both involved players.
     * @param localPlayer The local player who denied the request.
     * @param requestMarryPlayer The player whose request was denied.
     */
    private void sendDenialMessages(Player localPlayer, MarryPlayer requestMarryPlayer) {
        Player requestPlayer = Bukkit.getPlayer(requestMarryPlayer.getUniqueId());
        if (requestPlayer != null) {
            Langer.sendMessage(localPlayer, "marry.denied", "&cYou have denied the marry request from {0}.", requestPlayer.getName());
            Langer.sendMessage(requestPlayer, "request-denied", "&cYour marry request to {0} has been denied.", this.player.getUsername());
        }
    }

    /**
     * Creates a marriage between the local player and another player.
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
        });
    }
}
