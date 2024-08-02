package rip.snake.marry.players;

import lombok.Data;
import net.jodah.expiringmap.ExpiringMap;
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

    public void addRequest(MarryPlayer requestPlayer) {
        Player player = Bukkit.getPlayer(this.player.getUniqueId());
        if (player == null) return;

        this.marriageRequests.put(requestPlayer.getUsername().toLowerCase(Locale.ROOT), requestPlayer);
        Langer.sendMessage(player, "marry.receive-marry-request", "&a{0} has sent a marry request to you. <click:run_command:'/marry accept {1}'><green>Click to accept</click> <click:run_command:'/marry deny {1}'><red>Click to deny</click>", this.player.getUsername(), requestPlayer.getUsername());
    }

    public void denyRequest(String username) {
        Player localPlayer = Bukkit.getPlayer(this.player.getUniqueId());
        if (localPlayer == null) return;

        MarryPlayer requestMarryPlayer = this.marriageRequests.remove(username.toLowerCase(Locale.ROOT));
        if (requestMarryPlayer == null) {
            Langer.sendMessage(localPlayer, "marry.no-request-found", "&cNo request found from {0}.", username);
            return;
        }
        Player requestPlayer = Bukkit.getPlayer(requestMarryPlayer.getUniqueId());
        if (requestPlayer == null) return;

        Langer.sendMessage(localPlayer, "marry.denied", "&cYou have denied the marry request from {0}.", requestPlayer.getName());
        Langer.sendMessage(requestPlayer, "request-denied", "&cYour marry request to {0} has been denied.", this.player.getUsername());
    }

    public void acceptRequest(String username) {
        Player localPlayer = Bukkit.getPlayer(this.player.getUniqueId());
        if (localPlayer == null) return;

        MarryPlayer player = this.marriageRequests.remove(username.toLowerCase(Locale.ROOT));
        if (player == null) {
            Langer.sendMessage(localPlayer, "marry.no-request-found", "&cNo request found from {0}.", username);
            return;
        }

        Marriage marriage = new Marriage();
        marriage.setPlayer_one(this.player);
        marriage.setPlayer_two(player);
        marriage.setStartDate(new Date());

        // Saving the marriage async and players
        Bukkit.getScheduler().runTaskAsynchronously(Marry.getInstance(), () -> {
            Marriage updatedMarriage = Marry.getInstance().getDatabase().getMarriageDAO().save(marriage);

            this.player.setMarriageId(updatedMarriage.getId());
            player.setMarriageId(updatedMarriage.getId());

            Marry.getInstance().getPlayers().savePlayer(this.player.getUniqueId());
            Marry.getInstance().getPlayers().savePlayer(player.getUniqueId());
        });

        Langer.sendMessage(localPlayer, "marry.accepted", "&aYou have accepted the marry request from {0}.", username);
        return;
    }

    private void onExpiration(String key, MarryPlayer requestPlayer) {
        Player player = Bukkit.getPlayer(requestPlayer.getUniqueId());
        if (player == null) return;
        Langer.sendMessage(player, "marry.player-request-expired", "&c{0} do not responded to your request.", this.player.getUsername());
    }


}
