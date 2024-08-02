package rip.snake.marry;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import rip.snake.marry.commands.MarryCommand;
import rip.snake.marry.database.Database;

@Getter
public final class Marry extends JavaPlugin {

    @Getter
    private static Marry instance;
    private final Database database = new Database(this);

    public Marry() {
        instance = this;
    }

    @Override
    public void onEnable() {
        new MarryCommand();

        this.saveDefaultConfig();
        this.database.register();
    }

    @Override
    public void onDisable() {
        this.database.unregister();
    }
}
