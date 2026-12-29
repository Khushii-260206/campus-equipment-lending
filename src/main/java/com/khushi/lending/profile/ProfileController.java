package com.khushi.lending.profile;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileService service;

    public ProfileController(ProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse create(@Valid @RequestBody ProfileRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ProfileResponse> list() {
        return service.list();
    }

    @GetMapping("/search")
    public List<ProfileResponse> search(@RequestParam String tag) {
        return service.search(tag);
    }

    @GetMapping("/{id}")
    public ProfileResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public ProfileResponse replace(@PathVariable Long id, @Valid @RequestBody ProfileRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public ProfileResponse patch(@PathVariable Long id, @Valid @RequestBody ProfilePatchRequest request) {
        return service.patch(id, request);
    }
}
