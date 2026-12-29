package com.khushi.lending.listing;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    List<Listing> findByTagsContainingOrderById(String tag);

    List<Listing> findByOwnerIdOrderById(Long ownerId);
}
