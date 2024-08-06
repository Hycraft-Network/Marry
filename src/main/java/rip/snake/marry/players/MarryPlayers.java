package rip.snake.marry.players;

import com.google.common.collect.Maps;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import rip.snake.marry.Marry;
import rip.snake.marry.data.MarryPlayer;

import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Data
@RequiredArgsConstructor
public class MarryPlayers {

    private final Marry plugin;
    private final Map<UUID, MarryPlayer> players = Maps.newConcurrentMap();

    /**
     * Get the player from the database, if they don't exist create them
     * Then load them into the cache
     *
     * @param uniqueId The unique id of the player
     * @param username The username of the player
     */
    public MarryPlayer loadPlayer(UUID uniqueId, String username) {
        MarryPlayer marryPlayer = plugin.getDatabase().getPlayerDAO().get(uniqueId);

        if (marryPlayer == null) {
            marryPlayer = this.createPlayer(uniqueId, username);
        }
        // If the player isn't new, check if they have a marriage
        else {
            boolean hasMarriage = plugin.getMarriages().loadMarriage(marryPlayer.getMarriageId());

            // Set null if the marriage doesn't exist.
            // Sometimes the marriage might be deleted from the database due to divorce
            if (!hasMarriage) {
                marryPlayer.setMarriageId(null);
            }
        }

        marryPlayer.setLastOnline(new Date());
        marryPlayer.setUsername(username);

        this.players.put(uniqueId, marryPlayer);
        return marryPlayer;
    }

    /**
     * Create a new player into the database
     *
     * @param uniqueId The unique id of the player
     * @param username The username of the player
     * @return The newly created player
     */
    public MarryPlayer createPlayer(UUID uniqueId, String username) {
        MarryPlayer newMarryPlayer = new MarryPlayer();
        newMarryPlayer.setUniqueId(uniqueId);
        newMarryPlayer.setUsername(username);
        newMarryPlayer.setMarriageId(null);
        newMarryPlayer.setGenre("none");
        newMarryPlayer.setLastOnline(new Date());
        return plugin.getDatabase().getPlayerDAO().save(newMarryPlayer);
    }

    /**
     * Save the cached player into the database asynchronously
     *
     * @param uniqueId The unique id of the player
     * @param remove   If the player need to be removed from the cache
     * @return If the player was saved successfully
     */
    public CompletableFuture<Boolean> savePlayerAsync(UUID uniqueId, boolean remove) {
        return CompletableFuture.completedFuture(this.savePlayer(uniqueId, remove));
    }

    /**
     * Save the cached player into the database synchronously
     *
     * @param uniqueId The unique id of the player
     * @param remove   If the player need to be removed from the cache
     * @return If the player was saved successfully
     */
    public boolean savePlayer(UUID uniqueId, boolean remove) {
        MarryPlayer cachedMarryPlayer = remove ? this.players.remove(uniqueId) : this.players.get(uniqueId);
        if (cachedMarryPlayer == null) return false;
        plugin.getDatabase().getPlayerDAO().save(cachedMarryPlayer);
        return true;
    }

    public MarryPlayer getPlayer(UUID uniqueId) {
        return this.players.get(uniqueId);
    }
}
