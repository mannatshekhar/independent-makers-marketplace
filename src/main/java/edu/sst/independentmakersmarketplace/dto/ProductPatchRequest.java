package edu.sst.independentmakersmarketplace.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.validation.TrimmedSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class ProductPatchRequest {

    @TrimmedSize(min = 2, max = 100)
    private String name;

    @TrimmedSize(min = 5, max = 1000)
    private String description;

    @Size(max = 10)
    private Set<@NotBlank @TrimmedSize(min = 1, max = 40) String> tags;

    @Positive
    private Long ownerId;

    public String name() { return name; }
    public String description() { return description; }
    public Set<String> tags() { return tags; }
    public Long ownerId() { return ownerId; }

    // A field that is missing never calls its setter (unchanged).
    // A field sent as explicit null is rejected with 400.
    @JsonSetter(nulls = Nulls.FAIL)
    public void setName(String name) { this.name = notNull(name, "name"); }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDescription(String description) { this.description = notNull(description, "description"); }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTags(Set<String> tags) { this.tags = notNull(tags, "tags"); }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setOwnerId(Long ownerId) { this.ownerId = notNull(ownerId, "ownerId"); }

    private static <T> T notNull(T value, String field) {
        if (value == null) {
            throw new InvalidRequestException(field + " must not be null");
        }
        return value;
    }
}