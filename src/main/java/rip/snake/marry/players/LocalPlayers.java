package rip.snake.marry.players;

import com.google.common.collect.Maps;
import rip.snake.marry.data.MarryPlayer;

import java.util.Locale;
import java.util.Map;

public class LocalPlayers {

    private final Map<String, LocalPlayer> localPlayers = Maps.newConcurrentMap();

    /**
     * Load a local player into the cache
     *
     * @param player The player to load
     */
    public void loadLocalPlayer(MarryPlayer player) {
        this.localPlayers.put(player.getUsername().toLowerCase(Locale.ROOT), new LocalPlayer(player));
    }

    /**
     * Get a local player from the cache by their name
     *
     * @param name The name of the player
     * @return The local player
     */
    public LocalPlayer getLocalPlayer(String name) {
        return this.localPlayers.get(name.toLowerCase(Locale.ROOT));
    }

    /**
     * Remove a local player from the cache
     *
     * @param name The name of the player
     */
    public void removeLocalPlayer(String name) {
        this.localPlayers.remove(name.toLowerCase(Locale.ROOT));
    }

}
