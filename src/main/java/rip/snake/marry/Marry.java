package rip.snake.marry;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import rip.snake.marry.commands.bukkit.MarryAdminCommand;
import rip.snake.marry.commands.bukkit.MarryCommand;
import rip.snake.marry.database.Database;
import rip.snake.marry.listeners.player.ChatListener;
import rip.snake.marry.listeners.player.MenuListener;
import rip.snake.marry.listeners.player.PlayerListener;
import rip.snake.marry.players.LocalPlayers;
import rip.snake.marry.players.Marries;
import rip.snake.marry.players.MarryPlayers;
import rip.snake.marry.utils.placeholder.PapiMarry;

@Getter
public final class Marry extends JavaPlugin {

    @Getter
    private static Marry instance;

    private final Database database = new Database(this);

    private final Marries marriages = new Marries(this);
    private final MarryPlayers players = new MarryPlayers(this);
    private final LocalPlayers localPlayers = new LocalPlayers();

    private PapiMarry papiMarry;

    public Marry() {
        instance = this;
    }

    @Override
    public void onEnable() {

        new PlayerListener(this);
        new ChatListener(this);
        new MenuListener(this);
        new MarryCommand();
        new MarryAdminCommand();

        this.saveDefaultConfig();
        this.database.register();

        this.papiMarry = new PapiMarry();
        this.papiMarry.register();
    }

    @Override
    public void onDisable() {
        this.database.unregister();
    }

    public void reload() {
        this.papiMarry.unregister();
        this.papiMarry.register();
        this.reloadConfig();
    }

}
