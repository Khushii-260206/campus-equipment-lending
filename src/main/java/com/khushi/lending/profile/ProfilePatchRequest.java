package com.khushi.lending.profile;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.khushi.lending.common.Text;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Body of PATCH: a missing field is left unchanged, an explicit null is rejected. */
public class ProfilePatchRequest {

    @Size(min = 2, max = 100)
    private String name;

    @Email @Size(min = 1, max = 254)
    private String email;

    @Size(min = 5, max = 1000)
    private String description;

    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getTags() {
        return tags;
    }

    // Jackson calls a setter only for a field that is in the body, so FAIL means an explicit null.
    @JsonSetter(nulls = Nulls.FAIL)
    public void setName(String name) {
        this.name = Text.strip(name);
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEmail(String email) {
        this.email = Text.strip(email);
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDescription(String description) {
        this.description = Text.strip(description);
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTags(List<String> tags) {
        this.tags = Text.strip(tags);
    }
}
