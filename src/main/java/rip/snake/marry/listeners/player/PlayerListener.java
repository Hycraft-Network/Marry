package rip.snake.marry.listeners.player;

import org.bukkit.event.EventHandler;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import rip.snake.marry.Marry;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.listeners.BaseListener;

import java.util.Date;
import java.util.UUID;

import static rip.snake.marry.utils.StringUtils.cf;

public class PlayerListener extends BaseListener {

    public PlayerListener(Marry plugin) {
        super(plugin);
    }

    @SuppressWarnings("CallToPrintStackTrace")
    @EventHandler
    public void onPlayerLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) return;

        String username = event.getName();
        UUID uuid = event.getUniqueId();

        try {
            MarryPlayer marryPlayer = plugin.getPlayers().loadPlayer(uuid, username);
            plugin.getLocalPlayers().loadLocalPlayer(marryPlayer);
        } catch (Exception e) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, cf("Try again later"));
            e.printStackTrace();
        }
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
        if (marryPlayer == null) return;

        marryPlayer.setLastOnline(new Date());
        plugin.getPlayers().savePlayerAsync(uniqueId, true);
        plugin.getLocalPlayers().removeLocalPlayer(username);
        plugin.getMarriages().checkUnload(marryPlayer.getMarriageId(), uniqueId);
    }

}
