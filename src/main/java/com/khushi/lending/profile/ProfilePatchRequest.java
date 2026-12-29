package com.khushi.lending.profile;

import com.khushi.lending.common.Patterns;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Body of PATCH: a null or missing field is left unchanged. */
public record ProfilePatchRequest(
        @Pattern(regexp = Patterns.NOT_BLANK) @Size(max = 255) String name,
        @Pattern(regexp = Patterns.NOT_BLANK) @Email @Size(max = 255) String email,
        @Pattern(regexp = Patterns.NOT_BLANK) @Size(max = 1000) String description,
        @Size(min = 1) List<@NotBlank @Size(max = 255) String> tags) {
}
