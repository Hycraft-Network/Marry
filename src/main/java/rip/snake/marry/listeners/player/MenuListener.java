package rip.snake.marry.listeners.player;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import rip.snake.marry.Marry;
import rip.snake.marry.listeners.BaseListener;
import rip.snake.marry.utils.MarryListMenu;

public class MenuListener extends BaseListener {

    public MenuListener(Marry plugin) {
        super(plugin);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MarryListMenu menu)) return;

        event.setCancelled(true);

        int slot = event.getRawSlot();
        int targetPage = -1;
        if (slot == menu.getPreviousSlot() && menu.getPage() > 1) {
            targetPage = menu.getPage() - 1;
        } else if (slot == menu.getNextSlot() && menu.getPage() < menu.getPages()) {
            targetPage = menu.getPage() + 1;
        }
        if (targetPage < 0) return;

        Player player = (Player) event.getWhoClicked();
        playClickSound(player);
        MarryListMenu.open(player, targetPage);
    }

    private void playClickSound(Player player) {
        String soundId = plugin.getConfig().getString("couples-menu.sound", "");
        if (soundId == null || soundId.isEmpty()) return;

        try {
            player.playSound(Sound.sound(Key.key(soundId), Sound.Source.AMBIENT, 1f, 1f));
        } catch (Exception ignored) {
        }
    }

}
