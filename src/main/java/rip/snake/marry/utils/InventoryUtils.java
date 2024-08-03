package rip.snake.marry.utils;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;
import rip.snake.marry.Marry;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static rip.snake.marry.utils.StringUtils.cf;

public class InventoryUtils {

    private final static Marry plugin = Marry.getInstance();

    public static Inventory stringToInventory(String data) {
        String inventoryTitle = plugin.getConfig().getString("inventory.title", "Inventory");
        int inventorySize = plugin.getConfig().getInt("inventory.size", 54);

        Inventory inventory = Bukkit.getServer().createInventory(null, Math.min(54, Math.max(9, inventorySize)), cf(inventoryTitle));
        ItemStack[] items = itemStackArrayFromBase64(data);

        if (items != null) {
            for (int i = 0; i < Math.min(inventory.getSize(), items.length); i++) {
                inventory.setItem(i, items[i]);
            }
        }

        return inventory;
    }

    /**
     * Converts the player inventory to a Base64 encoded string.
     *
     * @param inventory to turn into an array of strings.
     * @return string with serialized Inventory
     */
    public static String inventoryToString(Inventory inventory) {
        if (inventory == null) return "";
        return itemStackArrayToBase64(inventory.getContents());
    }

    /**
     * A method to serialize an {@link ItemStack} array to Base64 String.
     *
     * @param items to turn into a Base64 String.
     * @return Base64 string of the items.
     */
    public static String itemStackArrayToBase64(ItemStack[] items) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);

            dataOutput.writeInt(items.length);

            for (ItemStack item : items) {
                if (item != null) {
                    dataOutput.writeObject(item.serializeAsBytes());
                } else {
                    dataOutput.writeObject(null);
                }
            }

            dataOutput.close();
            return Base64Coder.encodeLines(outputStream.toByteArray());
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Gets an array of ItemStacks from Base64 string.
     *
     * @param data Base64 string to convert to ItemStack array.
     * @return ItemStack array created from the Base64 string.
     */
    public static ItemStack[] itemStackArrayFromBase64(String data) {
        if (data == null || data.isEmpty()) return new ItemStack[0];
        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64Coder.decodeLines(data));
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);
            ItemStack[] items = new ItemStack[dataInput.readInt()];

            for (int Index = 0; Index < items.length; Index++) {
                byte[] stack = (byte[]) dataInput.readObject();

                if (stack != null) {
                    items[Index] = ItemStack.deserializeBytes(stack);
                } else {
                    items[Index] = null;
                }
            }

            dataInput.close();
            return items;
        } catch (Exception ignored) {
            return null;
        }
    }

}
