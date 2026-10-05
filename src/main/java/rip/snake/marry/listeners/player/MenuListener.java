package rip.snake.marry.listeners.player;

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
        if (slot == menu.getPreviousSlot() && menu.getPage() > 1) {
            MarryListMenu.open((Player) event.getWhoClicked(), menu.getPage() - 1);
        } else if (slot == menu.getNextSlot() && menu.getPage() < menu.getPages()) {
            MarryListMenu.open((Player) event.getWhoClicked(), menu.getPage() + 1);
        }
    }

}
