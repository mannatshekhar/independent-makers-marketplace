package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.exception.BadRequestException;

import java.util.LinkedHashSet;
import java.util.Set;

final class TagUtils {

    private TagUtils() {
    }

    /** Trims every tag, drops blanks, removes duplicates, keeps order. */
    static Set<String> clean(Set<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        if (tags != null) {
            for (String tag : tags) {
                if (tag != null && !tag.isBlank()) {
                    result.add(tag.trim());
                }
            }
        }
        return result;
    }

    /** A search tag must be present and not blank. */
    static String requireTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new BadRequestException("Search tag must not be blank");
        }
        return tag.trim();
    }
}