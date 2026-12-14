package vn.pawmart.util;

import java.text.Normalizer;
import java.util.Locale;

public final class Slugify {

    private Slugify() {}

    public static String slugify(String input) {
        if (input == null || input.isBlank()) return "san-pham";
        String s = input.replace('đ', 'd').replace('Đ', 'D');
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        s = s.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return s.isBlank() ? "san-pham" : s;
    }

    public static String uniqueSlug(String base, java.util.function.Predicate<String> exists) {
        String slug = slugify(base);
        if (!exists.test(slug)) return slug;
        int i = 2;
        while (exists.test(slug + "-" + i)) i++;
        return slug + "-" + i;
    }
}
