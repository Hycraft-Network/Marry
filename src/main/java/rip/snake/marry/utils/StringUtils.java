package rip.snake.blast.utils;

import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import rip.snake.blast.Blast;
import rip.snake.blast.base.BlastPlayer;
import rip.snake.blast.utils.colors.LegacyProcessor;

import java.util.Collection;

import static rip.snake.blast.utils.colors.Legacy.deColor;

public class StringUtils {

    public static final MiniMessage miniMessage = MiniMessage.builder().postProcessor(new LegacyProcessor()).build();

    /**
     * Convert string to component and apply MiniMessage formatting
     *
     * @param string The string to format
     * @return The formatted component
     */
    public static Component c(String string) {
        if (string == null) return null;

        string = deColor(string);
        //string = translateHexColorCodes(string);
        //string = ChatColor.translateAlternateColorCodes('&', string);
        //return LegacyComponentSerializer.legacySection().deserialize(string);
        return miniMessage.deserialize(string);
    }

    /**
     * Convert string to component and apply MiniMessage formatting
     *
     * @param string The string to format
     * @param args   The arguments to format
     * @return The formatted component
     */
    public static Component cf(String string, Object... args) {
        return c(String.format(string, args));
    }

    /**
     * Convert string to component and apply MiniMessage formatting
     *
     * @param string The string to format
     * @return The formatted component
     */
    public static Component cf(String string) {
        if (string == null) return null;
        return c(string).decoration(TextDecoration.ITALIC, false);
    }

    /**
     * Strip all tags from a string
     *
     * @param string The string to strip tags from
     * @return The string without tags
     */
    public static String stripTags(String string) {
        return miniMessage.stripTags(string);
    }

    /**
     * Strip all color codes from a component
     *
     * @param component The component to strip color codes from
     * @return The component without color codes
     */
    public static String stripColor(Component component) {
        return stripTags(miniMessage.serialize(component));
    }

    /**
     * Format time to a readable format
     *
     * @param time The time to format
     * @return The formatted time
     */
    public static String formatTime(long time) {
        String[] timeFields = getStrings(time);

        StringBuilder sb = new StringBuilder();
        int fieldCount = 0;
        boolean firstNonZeroFieldFound = false;

        for (String field : timeFields) {
            if (!field.startsWith("00")) {
                firstNonZeroFieldFound = true;
            }

            if (firstNonZeroFieldFound && fieldCount < 2) {
                sb.append(field).append(" ");
                fieldCount++;
            }
        }

        if (sb.isEmpty()) {
            sb.append("00s");
        }

        return sb.toString().trim();
    }

    /**
     * Convert string to component and apply MiniMessage formatting
     *
     * @param sender  The sender of the message
     * @param target  The target of the message
     * @param message The message to format
     */
    public static void sendPrivateMessage(BlastPlayer sender, BlastPlayer target, String message) {
        String text = Blast.getInstance().getConfig().getString("messages.tell.format", "&7MSG &8┃ %luckperms_prefix%%player_name%&8:&r %message%")
                .replace("%message%", StringUtils.stripColors(message));

        target.sendMessage(PlaceholderAPI.setPlaceholders(sender.getBukkitPlayer(), text));
        target.setLastMessageTarget(sender.getBukkitPlayer());

        sender.sendMessage(PlaceholderAPI.setPlaceholders(target.getBukkitPlayer(), text));
        sender.setLastMessageTarget(target.getBukkitPlayer());
    }

    /**
     * Removing all color codes from a string
     *
     * @param text The text to remove color codes from
     * @return The text without color codes
     */
    public static String stripColors(String text) {
        return ChatColor.stripColor(miniMessage.stripTags(text));
    }


    @NotNull
    private static String[] getStrings(long time) {
        long days = time / (1000 * 60 * 60 * 24);
        long hours = (time % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60);
        long minutes = (time % (1000 * 60 * 60)) / (1000 * 60);
        long seconds = (time % (1000 * 60)) / 1000;

        return new String[]{
                days > 0 ? String.format("%02d", days) + "d" : "00d",
                hours > 0 ? String.format("%02d", hours) + "h" : "00h",
                minutes > 0 ? String.format("%02d", minutes) + "m" : "00m",
                seconds > 0 ? String.format("%02d", seconds) + "s" : "00s"
        };
    }

    /**
     * Convert location to string
     *
     * @param location The location to convert
     * @return The location as a string
     */
    public static String locationToString(Location location) {
        return "%s:%d:%d:%d:%s:%s".formatted(location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ(), location.getYaw(), location.getPitch());
    }

    /**
     * Convert string to location
     *
     * @param string The string to convert
     * @return The location
     */
    public static Location stringToLocation(String string) {
        String[] split = string.split(":");
        return new Location(Bukkit.getWorld(split[0]), Integer.parseInt(split[1]), Integer.parseInt(split[2]), Integer.parseInt(split[3]), Float.parseFloat(split[4]), Float.parseFloat(split[5]));
    }

    /**
     * Convert location to string
     *
     * @param location The location to convert
     * @return The location as a string
     */
    public static String locationToPrettyString(Location location) {
        return "world=%s, x=%s, y=%d, z=%d".formatted(location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    /**
     * Get the player's group
     *
     * @param player         The player to get the group of
     * @param possibleGroups The possible groups
     * @return The player's group
     */
    public static String getPlayerGroup(Player player, Collection<String> possibleGroups) {
        for (String group : possibleGroups) {
            if (player.hasPermission("group." + group)) {
                return group;
            }
        }
        return "default";
    }

}
