package rip.snake.marry.listeners;

import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import rip.snake.marry.Marry;

public abstract class BaseListener implements Listener {

    protected final Marry plugin;

    public BaseListener(Marry plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

}
