package com.khushi.lending.profile;

import java.util.List;

public record ProfileResponse(Long id, String name, String email, String description, List<String> tags) {

    static ProfileResponse from(Profile profile) {
        return new ProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getDescription(), profile.getTags().stream().sorted().toList());
    }
}
