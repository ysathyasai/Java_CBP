package yieldgrid.util;

import java.util.Locale;
import java.util.function.Predicate;
import yieldgrid.model.Crop;

/** Case-insensitive search over the fields displayed in the marketplace. */
public final class CropSearch {
    private CropSearch() {
    }

    /** Normalize the query once for all rows in this filter pass. */
    public static Predicate<Crop> matching(String searchText) {
        String query = searchText.trim().toLowerCase(Locale.ROOT);
        return crop -> query.isEmpty()
                || contains(crop.getCropName(), query)
                || contains(crop.getDescription(), query)
                || contains(crop.getFarmerName(), query);
    }

    private static boolean contains(String text, String query) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(query);
    }
}
