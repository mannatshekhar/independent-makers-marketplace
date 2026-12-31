package edu.sst.independentmakersmarketplace.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.validation.TrimmedSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class SellerProfilePatchRequest {

    @TrimmedSize(min = 2, max = 100)
    private String shopName;

    @TrimmedSize(min = 1, max = 254)
    @Email
    @Size(max = 254)
    private String email;

    @TrimmedSize(min = 5, max = 1000)
    private String description;

    @Size(max = 10)
    private Set<@NotBlank @TrimmedSize(min = 1, max = 40) String> categories;

    public String shopName() { return shopName; }
    public String email() { return email; }
    public String description() { return description; }
    public Set<String> categories() { return categories; }

    // A field that is missing never calls its setter (unchanged).
    // A field sent as explicit null is rejected with 400.
    @JsonSetter(nulls = Nulls.FAIL)
    public void setShopName(String shopName) { this.shopName = notNull(shopName, "shopName"); }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEmail(String email) { this.email = notNull(email, "email"); }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDescription(String description) { this.description = notNull(description, "description"); }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setCategories(Set<String> categories) { this.categories = notNull(categories, "categories"); }

    private static <T> T notNull(T value, String field) {
        if (value == null) {
            throw new InvalidRequestException(field + " must not be null");
        }
        return value;
    }
}