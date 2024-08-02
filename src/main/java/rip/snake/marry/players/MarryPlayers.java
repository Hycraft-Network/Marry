package rip.snake.marry.players;

import com.google.common.collect.Maps;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;
import rip.snake.marry.data.MarryPlayer;

import java.util.Map;
import java.util.UUID;

@Data
@RequiredArgsConstructor
public class MarryPlayers {

    private final Marry plugin;
    private final Map<UUID, MarryPlayer> players = Maps.newConcurrentMap();
    private final Map<String, Marriage> marriages = Maps.newConcurrentMap();

    public void loadPlayer(UUID uniqueId, String username) {
        MarryPlayer player = plugin.getDatabase().getPlayerDAO().get(uniqueId);

        if (player == null) {
            player = new MarryPlayer();
            player.setUniqueId(uniqueId);
            player.setUsername(username);
            player.setGenre("none");

            // Save the user to the database
            plugin.getDatabase().getPlayerDAO().save(player);
        }

        this.players.put(uniqueId, player);
    }

    public void savePlayer(UUID uniqueId) {
        MarryPlayer player = this.players.get(uniqueId);
        if (player == null) return;
        plugin.getDatabase().getPlayerDAO().save(player);
    }

    public void savePlayerAndRemove(UUID uniqueId) {
        this.savePlayer(uniqueId);
        this.players.remove(uniqueId);
    }

}
