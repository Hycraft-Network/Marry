package rip.snake.marry.utils;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

/**
 * The /marry list menu. Everything about its presentation is read from
 * {@code couples-menu.*} in config.yml (see the commented defaults there).
 */
@Getter
public class MarryListMenu implements InventoryHolder {

    private static final String PATH = "couples-menu";
    private static final String DEFAULT_DATE_FORMAT = "dd/MM/yyyy";

    private Inventory inventory;
    private final int page;
    private final int pages;
    private final int previousSlot;
    private final int nextSlot;
    /** Slots for the couples, in order. Null = legacy sequential layout. */
    private final @Nullable List<Integer> coupleSlots;

    private MarryListMenu(int page, int pages, int previousSlot, int nextSlot, @Nullable List<Integer> coupleSlots) {
        this.page = page;
        this.pages = pages;
        this.previousSlot = previousSlot;
        this.nextSlot = nextSlot;
        this.coupleSlots = coupleSlots;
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

                    FileConfiguration config = plugin.getConfig();
                    List<Marriage> sorted = marriages.stream().sorted(comparator(config.getString(PATH + ".sort", "longest"))).toList();

                    int size = Math.min(Math.max(config.getInt(PATH + ".size", 54) / 9, 1), 6) * 9;
                    int previousSlot = Math.min(Math.max(config.getInt(PATH + ".previous-page.slot", 45), 0), size - 1);
                    int nextSlot = Math.min(Math.max(config.getInt(PATH + ".next-page.slot", 53), 0), size - 1);

                    List<Integer> coupleSlots = readCoupleSlots(plugin, size, previousSlot, nextSlot);

                    int perPage = coupleSlots != null ? coupleSlots.size() : Math.max(size - 2, 1);
                    int pages = Math.max((int) Math.ceil(sorted.size() / (double) perPage), 1);
                    int currentPage = Math.min(Math.max(page, 1), pages);

                    MarryListMenu menu = new MarryListMenu(currentPage, pages, previousSlot, nextSlot, coupleSlots);
                    menu.build(sorted.subList((currentPage - 1) * perPage, Math.min(currentPage * perPage, sorted.size())), size, (currentPage - 1) * perPage);
                    player.openInventory(menu.getInventory());
                }, runnable -> Bukkit.getScheduler().runTask(plugin, runnable));
    }

    /**
     * sort: longest (oldest marriage first) | newest | alphabetical (by first player name)
     */
    private static Comparator<Marriage> comparator(String sort) {
        if (sort.equalsIgnoreCase("alphabetical")) {
            return Comparator.comparing(marriage -> marriage.getPlayer_one() == null
                    ? "" : String.valueOf(marriage.getPlayer_one().getUsername()).toLowerCase());
        }
        Comparator<Marriage> byDate = Comparator.comparing(
                marriage -> marriage.getStartDate() == null ? new Date(0) : marriage.getStartDate());
        return sort.equalsIgnoreCase("newest") ? byDate.reversed() : byDate;
    }

    /**
     * Reads couples-menu.couple-slots. Returns null (legacy sequential layout) when the
     * key is absent or has no valid slot. Slots used by the page buttons are removed.
     */
    private static @Nullable List<Integer> readCoupleSlots(Marry plugin, int size, int previousSlot, int nextSlot) {
        List<?> raw = plugin.getConfig().getList(PATH + ".couple-slots");
        if (raw == null || raw.isEmpty()) return null;

        List<Integer> slots = new ArrayList<>(SlotParser.parse(raw, size,
                msg -> plugin.getLogger().warning("[" + PATH + ".couple-slots] " + msg)));
        slots.remove(Integer.valueOf(previousSlot));
        slots.remove(Integer.valueOf(nextSlot));

        if (slots.isEmpty()) {
            plugin.getLogger().warning("[" + PATH + ".couple-slots] sin slots validos, usando la distribucion por defecto.");
            return null;
        }
        return slots;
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
        String title = plugin.getConfig().getString(PATH + ".title", "&8      Parejas casadas")
                .replace("{page}", String.valueOf(page))
                .replace("{pages}", String.valueOf(pages));

        this.inventory = Bukkit.createInventory(this, size, StringUtils.c(title));

        applyFiller(size);
        applyDecorations(size);

        String pattern = plugin.getConfig().getString(PATH + ".date-format", DEFAULT_DATE_FORMAT);
        SimpleDateFormat dateFormat;
        try {
            dateFormat = new SimpleDateFormat(pattern);
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("[" + PATH + ".date-format] formato no valido '" + pattern + "', usando " + DEFAULT_DATE_FORMAT);
            dateFormat = new SimpleDateFormat(DEFAULT_DATE_FORMAT);
        }

        if (coupleSlots != null) {
            for (int index = 0; index < content.size() && index < coupleSlots.size(); index++) {
                inventory.setItem(coupleSlots.get(index), buildCoupleItem(content.get(index), dateFormat, offset + index + 1));
            }
        } else {
            int slot = 0;
            int index = 0;
            for (Marriage marriage : content) {
                while (slot == previousSlot || slot == nextSlot) slot++;
                if (slot >= size) break;

                inventory.setItem(slot, buildCoupleItem(marriage, dateFormat, offset + index + 1));
                slot++;
                index++;
            }
        }

        applyPageButton(page > 1, previousSlot, PATH + ".previous-page", "&#FCE83F◀ ¡Página anterior!");
        applyPageButton(page < pages, nextSlot, PATH + ".next-page", "&#FCE83F▶ ¡Página siguiente!");
    }

    /**
     * Shows the page button when there is a page in that direction; otherwise shows
     * couples-menu.page-button-hidden if configured (default: whatever is in the slot).
     */
    private void applyPageButton(boolean available, int slot, String path, String defName) {
        if (available) {
            inventory.setItem(slot, buildItem(path, Material.ARROW, defName, UnaryOperator.identity()));
            return;
        }
        // Button slots are never used by couples, so overwriting them is safe.
        ItemStack hidden = buildItem(PATH + ".page-button-hidden", null, "&r", UnaryOperator.identity());
        if (hidden != null) inventory.setItem(slot, hidden);
    }

    private void applyFiller(int size) {
        ItemStack item = buildItem(PATH + ".filler", null, "&r", UnaryOperator.identity());
        if (item == null) return;

        for (int i = 0; i < size; i++) inventory.setItem(i, item);
    }

    /**
     * couples-menu.decorations.<id>: slots (numbers/ranges) + material/name/lore/model-data.
     */
    private void applyDecorations(int size) {
        Marry plugin = Marry.getInstance();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection(PATH + ".decorations");
        if (section == null) return;

        for (String id : section.getKeys(false)) {
            String path = PATH + ".decorations." + id;
            List<Integer> slots = SlotParser.parse(plugin.getConfig().getList(path + ".slots"), size,
                    msg -> plugin.getLogger().warning("[" + path + ".slots] " + msg));
            ItemStack item = buildItem(path, null, "&r", UnaryOperator.identity());
            if (item == null || slots.isEmpty()) continue;

            for (int slot : slots) inventory.setItem(slot, item.clone());
        }
    }

    private ItemStack buildCoupleItem(Marriage marriage, SimpleDateFormat dateFormat, int rank) {
        String playerOne = marriage.getPlayer_one() == null ? "?" : marriage.getPlayer_one().getUsername();
        String playerTwo = marriage.getPlayer_two() == null ? "?" : marriage.getPlayer_two().getUsername();
        String date = marriage.getStartDate() == null ? "N/A" : dateFormat.format(marriage.getStartDate());
        String time = StringUtils.formatTime(marriage.calculateDatingTime());

        return buildItem(PATH + ".couple-item", Material.PAPER, "&d{player1} &f❤ &d{player2}",
                text -> applyPlaceholders(text, playerOne, playerTwo, date, time, rank));
    }

    /**
     * Builds an item from a config section: material, name, lore, model-data.
     *
     * @param path        The config path of the section
     * @param defMaterial Material used when the key is missing or invalid; null means
     *                    "no item" in that case (used by optional items like filler)
     * @param defName     Display name used when the key is missing
     * @param placeholders Applied to name and every lore line
     * @return The item, or null when there is no (valid) material and no default
     */
    private @Nullable ItemStack buildItem(String path, @Nullable Material defMaterial, String defName,
                                          UnaryOperator<String> placeholders) {
        Marry plugin = Marry.getInstance();
        FileConfiguration config = plugin.getConfig();

        String raw = config.getString(path + ".material", defMaterial == null ? "" : defMaterial.name());
        Material material = raw == null || raw.isEmpty() ? null : Material.matchMaterial(raw);
        if (material == null) {
            if (raw != null && !raw.isEmpty()) {
                plugin.getLogger().warning("[" + path + ".material] material no valido: '" + raw + "'");
            }
            material = defMaterial;
        }
        if (material == null) return null;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(noItalic(placeholders.apply(config.getString(path + ".name", defName))));

        List<String> loreConfig = config.getStringList(path + ".lore");
        if (!loreConfig.isEmpty()) {
            List<Component> lore = new ArrayList<>();
            for (String line : loreConfig) lore.add(noItalic(placeholders.apply(line)));
            meta.lore(lore);
        }

        int modelData = config.getInt(path + ".model-data", 0);
        if (modelData > 0) meta.setCustomModelData(modelData);

        item.setItemMeta(meta);
        return item;
    }

    /**
     * Item names and lore are italic by default in the client; turn that off unless the
     * config text asks for italic explicitly (&o / <i>).
     */
    private static Component noItalic(String text) {
        return StringUtils.c(text).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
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
