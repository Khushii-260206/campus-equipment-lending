package com.khushi.lending.listing;

import com.khushi.lending.common.Errors;
import com.khushi.lending.common.PageResponse;
import com.khushi.lending.common.Paging;
import com.khushi.lending.common.Tags;
import com.khushi.lending.profile.Profile;
import com.khushi.lending.profile.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ListingService {

    private final ListingRepository listings;
    private final ProfileRepository profiles;

    public ListingService(ListingRepository listings, ProfileRepository profiles) {
        this.listings = listings;
        this.profiles = profiles;
    }

    public ListingResponse create(ListingRequest request) {
        return apply(new Listing(), request);
    }

    public ListingResponse replace(Long id, ListingRequest request) {
        return apply(find(id), request);
    }

    public ListingResponse patch(Long id, ListingPatchRequest request) {
        Listing listing = find(id);
        if (request.getName() != null) {
            listing.setName(request.getName());
        }
        if (request.getDescription() != null) {
            listing.setDescription(request.getDescription());
        }
        if (request.getTags() != null) {
            listing.setTags(Tags.normalize(request.getTags()));
        }
        if (request.getOwnerId() != null) {
            listing.setOwner(findOwner(request.getOwnerId()));
        }
        return ListingResponse.from(listing);
    }

    @Transactional(readOnly = true)
    public ListingResponse get(Long id) {
        return ListingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> list(int page, int size) {
        return PageResponse.from(listings.findAll(Paging.byId(page, size)), ListingResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> search(String tag, int page, int size) {
        return PageResponse.from(listings.findByTagsContaining(Tags.searchTerm(tag), Paging.byId(page, size)),
                ListingResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> byOwner(Long ownerId, int page, int size) {
        findOwner(ownerId);
        return PageResponse.from(listings.findByOwnerId(ownerId, Paging.byId(page, size)), ListingResponse::from);
    }

    private ListingResponse apply(Listing listing, ListingRequest request) {
        listing.setOwner(findOwner(request.ownerId()));
        listing.setName(request.name());
        listing.setDescription(request.description());
        listing.setTags(Tags.normalize(request.tags()));
        return ListingResponse.from(listings.save(listing));
    }

    private Listing find(Long id) {
        return listings.findById(id).orElseThrow(() -> Errors.notFound("Listing", id));
    }

    private Profile findOwner(Long id) {
        return profiles.findById(id).orElseThrow(() -> Errors.notFound("Profile", id));
    }
}
