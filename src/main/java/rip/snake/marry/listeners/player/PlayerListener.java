package rip.snake.marry.listeners.player;

import org.bukkit.event.EventHandler;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import rip.snake.marry.Marry;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.listeners.BaseListener;

import java.util.UUID;

public class PlayerListener extends BaseListener {

    public PlayerListener(Marry plugin) {
        super(plugin);
    }

    @EventHandler
    public void onPlayerLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) return;

        String username = event.getName();
        UUID uuid = event.getUniqueId();

        MarryPlayer marryPlayer = plugin.getPlayers().loadPlayer(uuid, username);
        plugin.getLocalPlayers().loadLocalPlayer(marryPlayer);
    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) { // Save player if login is not allowed, prevents memory leaks due to PlayerQuitEvent doesn't fire
        if (event.getResult() == PlayerLoginEvent.Result.ALLOWED) return;
        UUID uniqueId = event.getPlayer().getUniqueId();
        String username = event.getPlayer().getName();
        this.handleQuit(uniqueId, username);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        String username = event.getPlayer().getName();
        this.handleQuit(uuid, username);
    }

    private void handleQuit(UUID uniqueId, String username) {
        MarryPlayer marryPlayer = plugin.getPlayers().getPlayers().get(uniqueId);

        plugin.getPlayers().savePlayerAsync(uniqueId, true);
        plugin.getLocalPlayers().removeLocalPlayer(username);
        plugin.getMarriages().checkUnload(marryPlayer.getMarriageId(), uniqueId);
    }

}
