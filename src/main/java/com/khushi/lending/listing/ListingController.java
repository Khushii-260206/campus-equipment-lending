package com.khushi.lending.listing;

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
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService service;

    public ListingController(ListingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListingResponse create(@Valid @RequestBody ListingRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ListingResponse> list() {
        return service.list();
    }

    @GetMapping("/search")
    public List<ListingResponse> search(@RequestParam String tag) {
        return service.search(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<ListingResponse> byOwner(@PathVariable Long ownerId) {
        return service.byOwner(ownerId);
    }

    @GetMapping("/{id}")
    public ListingResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public ListingResponse replace(@PathVariable Long id, @Valid @RequestBody ListingRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public ListingResponse patch(@PathVariable Long id, @Valid @RequestBody ListingPatchRequest request) {
        return service.patch(id, request);
    }
}
