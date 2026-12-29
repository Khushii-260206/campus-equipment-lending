package com.khushi.lending.profile;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {

    List<Profile> findByTagsContainingOrderById(String tag);
}
