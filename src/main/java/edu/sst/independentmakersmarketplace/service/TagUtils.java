package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;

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

    /** A search tag must be present, nonblank and 1 to 40 characters after trimming. */
    static String requireTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new InvalidRequestException("Search tag must not be blank");
        }
        String trimmed = tag.trim();
        if (trimmed.length() > 40) {
            throw new InvalidRequestException("Search tag must be at most 40 characters");
        }
        return trimmed;
    }
}