package rip.snake.marry.listeners.player;

import org.bukkit.event.EventHandler;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import rip.snake.marry.Marry;
import rip.snake.marry.listeners.BaseListener;

import java.util.UUID;

public class PlayerListener extends BaseListener {

    public PlayerListener(Marry plugin) {
        super(plugin);
    }

    @EventHandler
    public void onPlayerLogin(AsyncPlayerPreLoginEvent event) {
        String username = event.getName();
        UUID uuid = event.getUniqueId();



    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {

    }

}
