package rip.snake.marry.players;

import com.google.common.collect.Maps;
import lombok.Data;
import org.bson.types.ObjectId;
import org.bukkit.entity.Player;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.utils.Langer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Manages marriages
 *
 * <p>
 * This class is responsible for managing marriages.
 * It provides methods to load, save, and remove marriages.
 * </p>
 *
 * @see Marriage The marriage data class
 */
@Data
public class Marries {

    private final Marry plugin;
    private final Map<ObjectId, Marriage> marriages = Maps.newConcurrentMap();

    public Marries(Marry plugin) {
        this.plugin = plugin;
    }

    /**
     * Create a marriage asynchronously
     *
     * @param marriage The marriage to create
     * @return A future that completes when the marriage is created
     */
    public CompletableFuture<ObjectId> createMarriageAsync(Marriage marriage) {
        return CompletableFuture.supplyAsync(() -> this.createMarriage(marriage));
    }

    /**
     * Create a marriage and save it to the database
     *
     * @param marriage The marriage to create
     */
    public ObjectId createMarriage(Marriage marriage) {
        Marriage savedMarriage = plugin.getDatabase().getMarriageDAO().save(marriage);
        this.marriages.put(savedMarriage.getId(), savedMarriage);
        return savedMarriage.getId();
    }

    /**
     * Load a marriage from the database synchronously
     *
     * @param id The id of the marriage
     * @return True if the marriage was loaded, false otherwise
     */
    public boolean loadMarriage(ObjectId id) {
        if (id == null) return false;
        if (this.marriages.containsKey(id)) return true;
        Marriage marriage = plugin.getDatabase().getMarriageDAO().get(id);
        if (marriage == null) return false;
        this.marriages.put(id, marriage);
        return true;
    }

    /**
     * Load a marriage from the database asynchronously
     *
     * @param id     The id of the marriage
     * @param remove True if the marriage should be removed, false otherwise
     * @return A future that completes when the marriage is loaded
     */
    public CompletableFuture<Boolean> saveAsyncMarriage(ObjectId id, boolean remove) {
        return CompletableFuture.supplyAsync(() -> this.saveMarriage(id, remove));
    }

    /**
     * Save a marriage to the database
     *
     * @param id     The id of the marriage
     * @param remove True if the marriage should be removed, false otherwise
     * @return True if the marriage was saved, false otherwise
     */
    public boolean saveMarriage(ObjectId id, boolean remove) {
        Marriage marriage = remove ? this.marriages.remove(id) : this.marriages.get(id);
        if (marriage == null) return false;

        plugin.getDatabase().getMarriageDAO().save(marriage);
        return true;
    }

    /**
     * Check if a player has unloaded and save the marriage if both players are offline
     *
     * @param id     The id of the marriage
     * @param quitId The id of the player who quit
     */
    public void checkUnload(ObjectId id, UUID quitId) {
        if (id == null) return;

        Marriage marriage = this.marriages.getOrDefault(id, null);
        if (marriage == null) return; // Exit if marriage doesn't exist

        UUID playerOneId = marriage.getPlayer_one().getUniqueId();
        UUID playerTwoId = marriage.getPlayer_two().getUniqueId();

        // Skip if the quitting player is not part of the marriage
        if (!playerOneId.equals(quitId) && !playerTwoId.equals(quitId)) return;

        // Determine the other player who did not quit
        UUID otherPlayerId = playerOneId.equals(quitId) ? playerTwoId : playerOneId;

        // Check if the other player is online
        Player otherPlayer = plugin.getServer().getPlayer(otherPlayerId);

        // If the other player is online, skip saving
        if (otherPlayer != null) return;

        Marry.getInstance().getLogger().info("Both players are offline, saving marriage and removing from cache");
        // Both players are offline, save the marriage and remove from cache
        this.saveMarriage(id, true);
    }

    /**
     * Divorce two players in a marriage
     *
     * @param marryPlayer The player who is divorcing
     * @return True if the players were divorced, false otherwise
     */
    public boolean divorce(MarryPlayer marryPlayer) {
        ObjectId marriageId = marryPlayer.getMarriageId();
        Marriage marriage = plugin.getMarriages().getMarriage(marriageId);
        if (marriage == null) return false;

        MarryPlayer oppositePlayer = marriage.getOppositePlayer(marryPlayer.getUniqueId());

        oppositePlayer.setMarriageId(null);
        marryPlayer.setMarriageId(null);

        plugin.getMarriages().removeMarriage(marriage.getId());
        plugin.getPlayers().savePlayer(marryPlayer.getUniqueId(), false);
        plugin.getDatabase().getPlayerDAO().save(oppositePlayer);

        if (marryPlayer.isOnline()) {
            Langer.sendMessage(marryPlayer.getBukkitPlayer(), "divorce.divorced", "&aYou have divorced your partner {0}.", oppositePlayer.getUsername());
        }

        // verify if opposite player is online
        if (oppositePlayer.isOnline()) {
            plugin.getPlayers().getPlayer(oppositePlayer.getUniqueId()).setMarriageId(null);
            Langer.sendMessage(oppositePlayer.getBukkitPlayer(), "divorce.divorced", "&aYou have divorced your partner {0}.", marryPlayer.getUsername());
        }

        Langer.broadcastMessage("divorce.global-announcement", "&c{0} and {1} have divorced!", marryPlayer.getUsername(), oppositePlayer.getUsername());

        return true;
    }

    /**
     * Divorce two players in a marriage asynchronously
     *
     * @param marryPlayer The player who is divorcing
     * @return A future that completes when the players are divorced
     */
    public CompletableFuture<Boolean> divorceAsync(MarryPlayer marryPlayer) {
        return CompletableFuture.supplyAsync(() -> this.divorce(marryPlayer));
    }

    public Marriage getMarriage(ObjectId marriageId) {
        return this.marriages.get(marriageId);
    }

    public void removeMarriage(ObjectId id) {
        this.marriages.remove(id);
        plugin.getDatabase().getMarriageDAO().delete(id);
    }
}
