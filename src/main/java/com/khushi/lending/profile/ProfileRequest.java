package com.khushi.lending.profile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Body of POST and PUT: the full editable state. */
public record ProfileRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 1000) String description,
        @NotEmpty List<@NotBlank @Size(max = 255) String> tags) {
}
