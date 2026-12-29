package com.khushi.lending.profile;

import com.khushi.lending.common.Errors;
import com.khushi.lending.common.Tags;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProfileService {

    private final ProfileRepository profiles;

    public ProfileService(ProfileRepository profiles) {
        this.profiles = profiles;
    }

    public ProfileResponse create(ProfileRequest request) {
        return apply(new Profile(), request);
    }

    public ProfileResponse replace(Long id, ProfileRequest request) {
        return apply(find(id), request);
    }

    public ProfileResponse patch(Long id, ProfilePatchRequest request) {
        Profile profile = find(id);
        if (request.name() != null) {
            profile.setName(request.name().strip());
        }
        if (request.email() != null) {
            profile.setEmail(normalizeEmail(request.email()));
        }
        if (request.description() != null) {
            profile.setDescription(request.description().strip());
        }
        if (request.tags() != null) {
            profile.setTags(Tags.normalize(request.tags()));
        }
        return save(profile);
    }

    @Transactional(readOnly = true)
    public ProfileResponse get(Long id) {
        return ProfileResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> list() {
        return profiles.findAll(Sort.by("id")).stream().map(ProfileResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> search(String tag) {
        return profiles.findByTagsContainingOrderById(Tags.searchTerm(tag)).stream()
                .map(ProfileResponse::from)
                .toList();
    }

    private ProfileResponse apply(Profile profile, ProfileRequest request) {
        profile.setName(request.name().strip());
        profile.setEmail(normalizeEmail(request.email()));
        profile.setDescription(request.description().strip());
        profile.setTags(Tags.normalize(request.tags()));
        return save(profile);
    }

    // The unique constraint decides duplicates, so concurrent requests cannot both succeed.
    private ProfileResponse save(Profile profile) {
        try {
            return ProfileResponse.from(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException e) {
            throw Errors.conflict("email is already in use");
        }
    }

    private Profile find(Long id) {
        return profiles.findById(id).orElseThrow(() -> Errors.notFound("Profile", id));
    }

    // Stored in lowercase so the unique constraint ignores case.
    private static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
