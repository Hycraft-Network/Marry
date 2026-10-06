package rip.snake.marry.utils;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Getter
public class MarryListMenu implements InventoryHolder {

    private Inventory inventory;
    private final int page;
    private final int pages;
    private final int previousSlot;
    private final int nextSlot;

    private MarryListMenu(int page, int pages, int previousSlot, int nextSlot) {
        this.page = page;
        this.pages = pages;
        this.previousSlot = previousSlot;
        this.nextSlot = nextSlot;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * Opens the couples menu for a player at the given page.
     * Marriages are loaded asynchronously from the database.
     *
     * @param player The player to open the menu for
     * @param page   The requested page (1-based)
     */
    public static void open(Player player, int page) {
        Marry plugin = Marry.getInstance();

        CompletableFuture
                .supplyAsync(() -> plugin.getDatabase().getMarriageDAO().findAll())
                .thenAcceptAsync(marriages -> {
                    if (marriages.isEmpty()) {
                        Langer.sendMessage(player, "list.empty", "&cNo hay parejas casadas.");
                        return;
                    }

                    String sort = plugin.getConfig().getString("couples-menu.sort", "longest");
                    Comparator<Marriage> comparator = Comparator.comparing(
                            marriage -> marriage.getStartDate() == null ? new Date(0) : marriage.getStartDate());
                    if (sort.equalsIgnoreCase("newest")) comparator = comparator.reversed();
                    List<Marriage> sorted = marriages.stream().sorted(comparator).toList();

                    int size = plugin.getConfig().getInt("couples-menu.size", 54);
                    int previousSlot = Math.min(plugin.getConfig().getInt("couples-menu.previous-page.slot", 45), size - 1);
                    int nextSlot = Math.min(plugin.getConfig().getInt("couples-menu.next-page.slot", 53), size - 1);

                    int perPage = Math.max(size - 2, 1);
                    int pages = Math.max((int) Math.ceil(sorted.size() / (double) perPage), 1);
                    int currentPage = Math.min(Math.max(page, 1), pages);

                    MarryListMenu menu = new MarryListMenu(currentPage, pages, previousSlot, nextSlot);
                    menu.build(sorted.subList((currentPage - 1) * perPage, Math.min(currentPage * perPage, sorted.size())), size, (currentPage - 1) * perPage);
                    player.openInventory(menu.getInventory());
                }, runnable -> Bukkit.getScheduler().runTask(plugin, runnable));
    }

    /**
     * Builds the inventory contents for this menu page.
     *
     * @param content The marriages shown on this page
     * @param size    The inventory size
     * @param offset  The global index of the first marriage on this page
     */
    private void build(List<Marriage> content, int size, int offset) {
        Marry plugin = Marry.getInstance();
        String title = plugin.getConfig().getString("couples-menu.title", "&8      Parejas casadas")
                .replace("{page}", String.valueOf(page))
                .replace("{pages}", String.valueOf(pages));

        this.inventory = Bukkit.createInventory(this, size, StringUtils.c(title));

        applyFiller(size);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        int slot = 0;
        int index = 0;
        for (Marriage marriage : content) {
            while (slot == previousSlot || slot == nextSlot) slot++;
            if (slot >= size) break;

            inventory.setItem(slot, buildCoupleItem(marriage, dateFormat, offset + index + 1));
            slot++;
            index++;
        }

        if (page > 1) {
            inventory.setItem(previousSlot, buildNavItem("couples-menu.previous-page", "&#FCE83F◀ ¡Página anterior!"));
        }
        if (page < pages) {
            inventory.setItem(nextSlot, buildNavItem("couples-menu.next-page", "&#FCE83F▶ ¡Página siguiente!"));
        }
    }

    private void applyFiller(int size) {
        Marry plugin = Marry.getInstance();
        Material material = Material.matchMaterial(
                plugin.getConfig().getString("couples-menu.filler.material", ""));
        if (material == null) return;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(StringUtils.c(plugin.getConfig().getString("couples-menu.filler.name", "&r")));
        int modelData = plugin.getConfig().getInt("couples-menu.filler.model-data", 0);
        if (modelData > 0) meta.setCustomModelData(modelData);
        item.setItemMeta(meta);

        for (int i = 0; i < size; i++) inventory.setItem(i, item);
    }

    private ItemStack buildCoupleItem(Marriage marriage, SimpleDateFormat dateFormat, int rank) {
        Marry plugin = Marry.getInstance();
        Material material = Material.matchMaterial(
                plugin.getConfig().getString("couples-menu.couple-item.material", "RED_BED"));
        if (material == null) material = Material.PAPER;

        String playerOne = marriage.getPlayer_one() == null ? "?" : marriage.getPlayer_one().getUsername();
        String playerTwo = marriage.getPlayer_two() == null ? "?" : marriage.getPlayer_two().getUsername();
        String date = marriage.getStartDate() == null ? "N/A" : dateFormat.format(marriage.getStartDate());
        String time = StringUtils.formatTime(marriage.calculateDatingTime());

        String name = plugin.getConfig().getString("couples-menu.couple-item.name", "&d{player1} &f❤ &d{player2}");
        List<String> loreConfig = plugin.getConfig().getStringList("couples-menu.couple-item.lore");

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(StringUtils.c(applyPlaceholders(name, playerOne, playerTwo, date, time, rank)));

        List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
        for (String line : loreConfig) {
            lore.add(StringUtils.c(applyPlaceholders(line, playerOne, playerTwo, date, time, rank)));
        }
        meta.lore(lore);

        int modelData = plugin.getConfig().getInt("couples-menu.couple-item.model-data", 0);
        if (modelData > 0) meta.setCustomModelData(modelData);

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack buildNavItem(String path, String defName) {
        Marry plugin = Marry.getInstance();
        Material material = Material.matchMaterial(plugin.getConfig().getString(path + ".material", "ARROW"));
        if (material == null) material = Material.ARROW;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(StringUtils.c(plugin.getConfig().getString(path + ".name", defName)));
        int modelData = plugin.getConfig().getInt(path + ".model-data", 0);
        if (modelData > 0) meta.setCustomModelData(modelData);
        item.setItemMeta(meta);
        return item;
    }

    private String applyPlaceholders(String text, String playerOne, String playerTwo, String date, String time, int rank) {
        return text
                .replace("{player1}", playerOne)
                .replace("{player2}", playerTwo)
                .replace("{date}", date)
                .replace("{time}", time)
                .replace("{rank}", String.valueOf(rank));
    }

}
