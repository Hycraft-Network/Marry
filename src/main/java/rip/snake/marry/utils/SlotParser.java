package rip.snake.marry.utils;

import java.util.List;
import java.util.TreeSet;
import java.util.function.Consumer;

/**
 * Parses slot lists from the config. Accepts plain numbers ({@code 12}),
 * ranges ({@code "10-16"}) and comma separated values ({@code "1,3,5"}),
 * mixed in any combination. Invalid entries are reported through the
 * warning callback and skipped; the result is sorted and has no duplicates.
 */
public final class SlotParser {

    private SlotParser() {
    }

    /**
     * @param raw     The raw config list (Integer / String entries), may be null
     * @param size    The inventory size; slots outside [0, size) are discarded
     * @param warning Receives a human readable message for each discarded entry
     * @return Sorted unique slots, empty if nothing valid was found
     */
    public static List<Integer> parse(List<?> raw, int size, Consumer<String> warning) {
        TreeSet<Integer> slots = new TreeSet<>();
        if (raw == null) return List.of();

        for (Object entry : raw) {
            for (String token : String.valueOf(entry).split(",")) {
                token = token.trim();
                if (token.isEmpty()) continue;
                try {
                    int dash = token.indexOf('-', 1);
                    int from = Integer.parseInt(dash < 0 ? token : token.substring(0, dash).trim());
                    int to = dash < 0 ? from : Integer.parseInt(token.substring(dash + 1).trim());
                    if (from > to) {
                        int tmp = from;
                        from = to;
                        to = tmp;
                    }
                    for (int slot = from; slot <= to; slot++) {
                        if (slot < 0 || slot >= size) {
                            warning.accept("slot " + slot + " fuera del inventario (0-" + (size - 1) + ")");
                            continue;
                        }
                        slots.add(slot);
                    }
                } catch (NumberFormatException ex) {
                    warning.accept("valor de slot no valido: '" + token + "'");
                }
            }
        }
        return List.copyOf(slots);
    }

}
