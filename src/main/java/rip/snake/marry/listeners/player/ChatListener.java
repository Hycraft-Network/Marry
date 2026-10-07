package rip.snake.marry.listeners.player;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.listeners.BaseListener;
import rip.snake.marry.players.LocalPlayer;
import rip.snake.marry.utils.Langer;

public class ChatListener extends BaseListener {

    public ChatListener(Marry plugin) {
        super(plugin);
    }

    /**
     * First line of defence: cancel and drop every recipient before other plugins
     * (formatters, relays) get to see a private message.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onChatEarly(AsyncChatEvent event) {
        if (!isMarryChat(event.getPlayer())) return;
        hide(event);
    }

    /**
     * Last word: re-cancel in case another plugin un-cancelled the event or restored
     * the viewers, then deliver the message to the couple only.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(player.getName());
        if (localPlayer == null || !localPlayer.isMarryChatEnabled()) return;

        // Always cancel — a private message must never leak to public chat.
        hide(event);

        MarryPlayer marryPlayer = plugin.getPlayers().getPlayer(player.getUniqueId());
        Marriage marriage = marryPlayer == null || marryPlayer.getMarriageId() == null
                ? null
                : plugin.getMarriages().getMarriage(marryPlayer.getMarriageId());

        if (marriage == null) {
            localPlayer.setMarryChatEnabled(false);
            Langer.sendMessage(player, "chat.not-married", "&cNo estas casado, marry chat desactivado.");
            return;
        }

        String message = PlainTextComponentSerializer.plainText().serialize(event.originalMessage());
        sendMarriageMessage(player, marriage, message);
    }

    private boolean isMarryChat(Player player) {
        LocalPlayer localPlayer = plugin.getLocalPlayers().getLocalPlayer(player.getName());
        return localPlayer != null && localPlayer.isMarryChatEnabled();
    }

    private static void hide(AsyncChatEvent event) {
        event.setCancelled(true);
        event.viewers().clear();
    }

    /**
     * Sends a private marriage message to the player and their partner.
     *
     * @param player   The sender
     * @param marriage The player's marriage
     * @param message  The message content
     */
    public static void sendMarriageMessage(Player player, Marriage marriage, String message) {
        MarryPlayer oppositePlayer = marriage.getOppositePlayer(player.getUniqueId());
        Player partner = Bukkit.getPlayer(oppositePlayer.getUniqueId());

        if (partner == null) {
            Langer.sendMessage(player, "chat.partner-offline", "&cTu pareja no esta en linea.");
            return;
        }

        String def = "&d❤ &f{0}&7: &f{1}";
        Langer.sendMessage(player, "chat.format", def, player.getName(), message);
        Langer.sendMessage(partner, "chat.format", def, player.getName(), message);
    }

}
