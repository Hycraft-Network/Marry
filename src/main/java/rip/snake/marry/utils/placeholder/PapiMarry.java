package rip.snake.marry.utils.placeholder;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.utils.Langer;
import rip.snake.marry.utils.StringUtils;

@SuppressWarnings("ALL")
public class PapiMarry extends PlaceholderExpansion {

    private Marry plugin = Marry.getInstance();

    @Override
    public @NotNull String getIdentifier() {
        return "marry";
    }

    @Override
    public @NotNull String getAuthor() {
        return "iSnakeBuzz_";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player rawPlayer, @NotNull String params) {
        MarryPlayer marryPlayer = plugin.getPlayers().getPlayer(rawPlayer.getUniqueId());

        if (marryPlayer == null) {
            return Langer.getMessage("placeholder.player-not-found", "Player not found");
        }

        if (params.equalsIgnoreCase("is_married")) {
            return marryPlayer.getMarriageId() != null ? "Yes" : "No";
        } else if (params.equalsIgnoreCase("genre")) {
            return plugin.getConfig().getString("genres." + marryPlayer.getGenre(), "Unknown");
        }

        if (marryPlayer.getMarriageId() == null) return Langer.getMessage("placeholder.not-married", "Not married");
        Marriage marriage = plugin.getMarriages().getMarriage(marryPlayer.getMarriageId());
        if (marriage == null) return Langer.getMessage("placeholder.marriage-not-found", "Marriage not found");

        if (params.equalsIgnoreCase("partner")) {
            return marriage.getOppositePlayer(marryPlayer.getUniqueId()).getUsername();
        } else if (params.equalsIgnoreCase("dating_time")) {
            return StringUtils.formatTime(marriage.calculateDatingTime());
        }

        return String.format("Params 2: %s", params);
    }
}
