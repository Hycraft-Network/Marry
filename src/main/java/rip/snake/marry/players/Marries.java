package rip.snake.marry.players;

import com.google.common.collect.Maps;
import lombok.Data;
import org.bson.types.ObjectId;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;

import java.util.Map;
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

}
