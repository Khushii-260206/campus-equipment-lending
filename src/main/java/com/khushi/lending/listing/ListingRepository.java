package com.khushi.lending.listing;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    Page<Listing> findByTagsContaining(String tag, Pageable pageable);

    Page<Listing> findByOwnerId(Long ownerId, Pageable pageable);
}
