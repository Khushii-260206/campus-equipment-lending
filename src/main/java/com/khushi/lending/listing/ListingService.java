package com.khushi.lending.listing;

import com.khushi.lending.common.Errors;
import com.khushi.lending.common.Tags;
import com.khushi.lending.profile.Profile;
import com.khushi.lending.profile.ProfileRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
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
        if (request.name() != null) {
            listing.setName(request.name().strip());
        }
        if (request.description() != null) {
            listing.setDescription(request.description().strip());
        }
        if (request.tags() != null) {
            listing.setTags(Tags.normalize(request.tags()));
        }
        if (request.ownerId() != null) {
            listing.setOwner(findOwner(request.ownerId()));
        }
        return ListingResponse.from(listing);
    }

    @Transactional(readOnly = true)
    public ListingResponse get(Long id) {
        return ListingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ListingResponse> list() {
        return toResponses(listings.findAll(Sort.by("id")));
    }

    @Transactional(readOnly = true)
    public List<ListingResponse> search(String tag) {
        return toResponses(listings.findByTagsContainingOrderById(Tags.searchTerm(tag)));
    }

    @Transactional(readOnly = true)
    public List<ListingResponse> byOwner(Long ownerId) {
        findOwner(ownerId);
        return toResponses(listings.findByOwnerIdOrderById(ownerId));
    }

    private ListingResponse apply(Listing listing, ListingRequest request) {
        listing.setOwner(findOwner(request.ownerId()));
        listing.setName(request.name().strip());
        listing.setDescription(request.description().strip());
        listing.setTags(Tags.normalize(request.tags()));
        return ListingResponse.from(listings.save(listing));
    }

    private Listing find(Long id) {
        return listings.findById(id).orElseThrow(() -> Errors.notFound("Listing", id));
    }

    private Profile findOwner(Long id) {
        return profiles.findById(id).orElseThrow(() -> Errors.notFound("Profile", id));
    }

    private static List<ListingResponse> toResponses(List<Listing> found) {
        return found.stream().map(ListingResponse::from).toList();
    }
}
