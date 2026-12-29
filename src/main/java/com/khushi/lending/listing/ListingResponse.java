package com.khushi.lending.listing;

import java.util.List;

public record ListingResponse(Long id, String name, String description, List<String> tags, Long ownerId) {

    static ListingResponse from(Listing listing) {
        return new ListingResponse(listing.getId(), listing.getName(), listing.getDescription(),
                listing.getTags().stream().sorted().toList(), listing.getOwner().getId());
    }
}
