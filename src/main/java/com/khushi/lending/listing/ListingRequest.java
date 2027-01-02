package com.khushi.lending.listing;

import com.khushi.lending.common.Text;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Body of POST and PUT: the full editable state. */
public record ListingRequest(
        @NotNull @Size(min = 2, max = 100) String name,
        @NotNull @Size(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tags,
        @NotNull @Positive Long ownerId) {

    public ListingRequest {
        name = Text.strip(name);
        description = Text.strip(description);
        tags = Text.strip(tags);
    }
}
