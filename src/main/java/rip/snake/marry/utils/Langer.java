package rip.snake.marry.utils;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import rip.snake.marry.Marry;

@UtilityClass
public class Langer {

    private final Marry plugin = Marry.getInstance();

    /**
     * Send formatted message to player with arguments in place of {0}, {1}, etc.
     *
     * @param player player to send message to
     * @param path   path to message
     * @param args   arguments to replace
     */
    public void sendMessage(Player player, String path, Object... args) {
        String message = plugin.getConfig().getString("messages." + path, "<red>Config doesn't not contains path: " + path);
        player.sendMessage(StringUtils.cf(parse(message, args)));
    }

    /**
     * Send formatted message to player with arguments in place of {0}, {1}, etc.
     *
     * @param player player to send message to
     * @param path   path to message
     * @param args   arguments to replace
     */
    public void sendMessage(Player player, String path, String def, Object... args) {
        String message = plugin.getConfig().getString("messages." + path, def);
        player.sendMessage(StringUtils.cf(parse(message, args)));
    }

    /**
     * Get formatted message to player with arguments in place of {0}, {1}, etc.
     *
     * @param path path to message
     * @param args arguments to replace
     * @return parsed message
     */
    public Component getMessage(String path, Object... args) {
        return getMessage(path, "<red>Config doesn't not contains path: " + path, args);
    }

    /**
     * Get formatted message to player with arguments in place of {0}, {1}, etc.
     *
     * @param path path to message
     * @param def  default message
     * @param args arguments
     * @return parsed message
     */
    public Component getMessage(String path, String def, Object... args) {
        return StringUtils.cf(parse(plugin.getConfig().getString(path, def), args));
    }

    /**
     * Get a message from config with default value.
     *
     * @param path path to message
     * @param def  default value
     * @return message from config
     */
    public String getMessage(String path, String def) {
        return plugin.getConfig().getString(path, def);
    }

    /**
     * Broadcast formatted message to all players with arguments in place of {0}, {1}, etc.
     *
     * @param path path to message
     * @param def  default message
     * @param args arguments to replace
     */
    public void broadcastMessage(String path, String def, Object... args) {
        String message = plugin.getConfig().getString("messages." + path, def);
        org.bukkit.Bukkit.broadcast(StringUtils.cf(parse(message, args)));
    }

    /**
     * Transform object to placeholders in string following format {0}, {1}, etc.
     *
     * @param message message to parse
     * @param args    arguments to replace
     * @return parsed message
     */
    private String parse(String message, Object... args) {
        if (message == null) return null;
        if (args == null) return message;
        if (args.length == 0) return message;

        for (int i = 0; i < args.length; i++) {
            message = message.replace("{" + i + "}", args[i].toString());
        }

        return message;
    }

}
