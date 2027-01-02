package com.khushi.lending.profile;

import com.khushi.lending.common.Errors;
import com.khushi.lending.common.PageResponse;
import com.khushi.lending.common.Paging;
import com.khushi.lending.common.Tags;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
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
        if (request.getName() != null) {
            profile.setName(request.getName());
        }
        if (request.getEmail() != null) {
            profile.setEmail(normalizeEmail(request.getEmail()));
        }
        if (request.getDescription() != null) {
            profile.setDescription(request.getDescription());
        }
        if (request.getTags() != null) {
            profile.setTags(Tags.normalize(request.getTags()));
        }
        return save(profile);
    }

    @Transactional(readOnly = true)
    public ProfileResponse get(Long id) {
        return ProfileResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProfileResponse> list(int page, int size) {
        return PageResponse.from(profiles.findAll(Paging.byId(page, size)), ProfileResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProfileResponse> search(String tag, int page, int size) {
        return PageResponse.from(profiles.findByTagsContaining(Tags.searchTerm(tag), Paging.byId(page, size)),
                ProfileResponse::from);
    }

    private ProfileResponse apply(Profile profile, ProfileRequest request) {
        profile.setName(request.name());
        profile.setEmail(normalizeEmail(request.email()));
        profile.setDescription(request.description());
        profile.setTags(Tags.normalize(request.tags()));
        return save(profile);
    }

    // The unique constraint decides duplicates, so concurrent requests cannot both succeed.
    private ProfileResponse save(Profile profile) {
        try {
            return ProfileResponse.from(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException e) {
            throw Errors.conflict("email", "is already in use");
        }
    }

    private Profile find(Long id) {
        return profiles.findById(id).orElseThrow(() -> Errors.notFound("Profile", id));
    }

    // Stored in lowercase so the unique constraint ignores case.
    private static String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
