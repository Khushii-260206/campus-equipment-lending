package com.khushi.lending.listing;

import com.khushi.lending.common.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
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
    public PageResponse<ListingResponse> list(@RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.list(page, size);
    }

    @GetMapping("/search")
    public PageResponse<ListingResponse> search(@RequestParam String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.search(tag, page, size);
    }

    @GetMapping("/by-owner/{ownerId}")
    public PageResponse<ListingResponse> byOwner(@PathVariable @Positive Long ownerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.byOwner(ownerId, page, size);
    }

    @GetMapping("/{id}")
    public ListingResponse get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public ListingResponse replace(@PathVariable @Positive Long id, @Valid @RequestBody ListingRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public ListingResponse patch(@PathVariable @Positive Long id, @Valid @RequestBody ListingPatchRequest request) {
        return service.patch(id, request);
    }
}
