package yieldgrid.util;

import java.util.ArrayList;
import java.util.List;
import java.util.RandomAccess;
import yieldgrid.model.Crop;

/**
 * UNIT-I Academic Demonstration:
 * Demonstrates Recursion and Method Overloading in Java.
 */
public class InventoryAnalytics {

    private InventoryAnalytics() {
    }

    /**
     * Recursively calculates total inventory units across a crop list.
     * Balanced subranges bound call depth to O(log n) while visiting each crop once.
     * A sequential list is copied once to avoid repeated traversal by index.
     */
    public static int calculateRecursiveStockUnits(List<Crop> crops, int index) {
        if (crops == null || index < 0 || index >= crops.size()) {
            return 0;
        }
        if (crops instanceof RandomAccess) {
            return sumRange(crops, index, crops.size());
        }
        List<Crop> indexed = new ArrayList<>(crops.subList(index, crops.size()));
        return sumRange(indexed, 0, indexed.size());
    }

    private static int sumRange(List<Crop> crops, int start, int end) {
        if (end - start == 1) {
            Crop crop = crops.get(start);
            return crop == null ? 0 : crop.getQuantity();
        }
        int middle = start + (end - start) / 2;
        return sumRange(crops, start, middle) + sumRange(crops, middle, end);
    }

    /**
     * Overloaded entry method starting recursive calculation from index 0.
     */
    public static int calculateRecursiveStockUnits(List<Crop> crops) {
        return calculateRecursiveStockUnits(crops, 0);
    }
}
