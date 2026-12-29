package com.khushi.lending.listing;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Body of POST and PUT: the full editable state. */
public record ListingRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 1000) String description,
        @NotEmpty List<@NotBlank @Size(max = 255) String> tags,
        @NotNull Long ownerId) {
}
