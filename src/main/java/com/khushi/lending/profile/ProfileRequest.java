package com.khushi.lending.profile;

import com.khushi.lending.common.Text;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Body of POST and PUT: the full editable state. */
public record ProfileRequest(
        @NotNull @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotNull @Size(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tags) {

    public ProfileRequest {
        name = Text.strip(name);
        email = Text.strip(email);
        description = Text.strip(description);
        tags = Text.strip(tags);
    }
}
