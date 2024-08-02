package rip.snake.marry.players;

import com.google.common.collect.Maps;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;
import rip.snake.marry.data.MarryPlayer;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Data
@RequiredArgsConstructor
public class MarryPlayers {

    private final Marry plugin;

    private final Map<String, LocalPlayer> localPlayers = Maps.newConcurrentMap();
    private final Map<UUID, MarryPlayer> players = Maps.newConcurrentMap();
    private final Map<String, Marriage> marriages = Maps.newConcurrentMap();

    public void loadPlayer(UUID uniqueId, String username) {
        plugin.getLogger().info("Loading player " + username + " (" + uniqueId + ")...");
        MarryPlayer player = plugin.getDatabase().getPlayerDAO().get(uniqueId);

        if (player == null) {
            plugin.getLogger().info("Player not found, creating new player...");
            player = new MarryPlayer();
            player.setUniqueId(uniqueId);
            player.setUsername(username);
            player.setGenre("none");

            // Save the user to the database
            plugin.getDatabase().getPlayerDAO().save(player);
        }

        this.loadMarriage(player);
        this.players.put(uniqueId, player);
        this.localPlayers.put(player.getUsername().toLowerCase(Locale.ROOT), new LocalPlayer(player));
    }

    public void savePlayer(UUID uniqueId) {
        MarryPlayer player = this.players.get(uniqueId);
        if (player == null) return;
        plugin.getDatabase().getPlayerDAO().save(player);
    }

    public void saveAsyncPlayer(UUID uniqueId, boolean remove) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            if (remove) {
                this.savePlayerAndRemove(uniqueId);
            } else {
                this.savePlayer(uniqueId);
            }
        });
    }

    public void savePlayerAndRemove(UUID uniqueId) {
        this.savePlayer(uniqueId);
        MarryPlayer player = this.players.remove(uniqueId);
        if (player == null) return;
        this.localPlayers.remove(player.getUsername().toLowerCase(Locale.ROOT));
        this.canUnloadMarriage(player);
    }

    private void loadMarriage(MarryPlayer player) {
        if (player.getMarriageId() == null) return;

        ObjectId marriageId = player.getMarriageId();
        Marriage marriage = this.marriages.getOrDefault(marriageId.toHexString(), null);

        if (marriage == null) {
            plugin.getLogger().info("Marriage not found locally, searching for " + marriageId.toHexString() + " externally...");
            marriage = plugin.getDatabase().getMarriageDAO().get(marriageId);
        }

        if (marriage == null) {
            plugin.getLogger().info("Marriage not found externally, deleting player marriage...");
            player.setMarriageId(null);
            this.marriages.remove(marriageId.toHexString());
            this.savePlayer(player.getUniqueId());
            return;
        }

        player.setMarriageId(marriage.getId());
        this.marriages.put(marriageId.toHexString(), marriage);
    }

    public void canUnloadMarriage(MarryPlayer player) {
        if (player.getMarriageId() == null) return;
        ObjectId marriageId = player.getMarriageId();
        Marriage marriage = this.marriages.get(marriageId.toHexString());
        if (marriage == null) return;

        UUID otherPlayer = player.getUniqueId().equals(marriage.getPlayer_one().getUniqueId()) ? marriage.getPlayer_two().getUniqueId() : marriage.getPlayer_one().getUniqueId();

        if (Bukkit.getPlayer(otherPlayer) != null) return;

        plugin.getLogger().info("Unloading marriage " + marriageId.toHexString() + "...");
        this.marriages.remove(marriage.getId().toHexString());
    }

    public MarryPlayer getPlayer(UUID uniqueId) {
        return this.players.get(uniqueId);
    }

    public Marriage getMarriage(String marriageId) {
        return this.marriages.get(marriageId);
    }

    public LocalPlayer getLocalPlayer(String name) {
        return this.localPlayers.get(name.toLowerCase(Locale.ROOT));
    }
}
