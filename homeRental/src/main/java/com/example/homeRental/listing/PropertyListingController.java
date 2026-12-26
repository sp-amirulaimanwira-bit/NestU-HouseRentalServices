package com.example.homeRental.listing;

import java.security.Principal;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping(ListingSecurity.OWNER_URL)
class PropertyListingController {

    private static final String REDIRECT_TO_LIST = "redirect:" + ListingSecurity.OWNER_URL;

    private final PropertyListingService service;
    private final String sharedOwnerKey;

    PropertyListingController(PropertyListingService service,
                              @Value("${nestu.listings.owner-key:owner}") String sharedOwnerKey) {
        this.service = service;
        this.sharedOwnerKey = sharedOwnerKey;
    }

    @GetMapping
    String list(Principal owner, Model model) {
        model.addAttribute("listings", service.findOwnListings(ownerKey(owner)));
        return "listing/index";
    }

    @GetMapping("/new")
    String createForm(Model model) {
        model.addAttribute("listingForm", ListingForm.blank());
        return showForm(model, null, 0);
    }

    @PostMapping
    String create(@Valid @ModelAttribute ListingForm listingForm, BindingResult errors,
                  @RequestParam(name = "photos", required = false) List<MultipartFile> uploads,
                  Principal owner, Model model, RedirectAttributes redirect) {
        var photos = validatePhotos(uploads, errors);
        if (!errors.hasErrors()) {
            try {
                service.create(ownerKey(owner), listingForm, photos);
                redirect.addFlashAttribute("notice", "Listing saved and submitted for review.");
                return REDIRECT_TO_LIST;
            } catch (PropertyListingService.DuplicateListingException ex) {
                errors.reject("duplicate", ex.getMessage());
            } catch (DataIntegrityViolationException ex) {
                rejectDuplicateConstraint(ex, errors);
            }
        }
        return showForm(model, null, 0);
    }

    @GetMapping("/{id}/edit")
    String editForm(@PathVariable long id, Principal owner, Model model) {
        model.addAttribute("listingForm", service.findOwnListing(ownerKey(owner), id).toForm());
        return showForm(model, id, service.countPhotos(ownerKey(owner), id));
    }

    @PostMapping("/{id}/edit")
    String edit(@PathVariable long id, @Valid @ModelAttribute ListingForm listingForm, BindingResult errors,
                @RequestParam(name = "photos", required = false) List<MultipartFile> uploads,
                @RequestParam(defaultValue = "false") boolean clearPhotos,
                Principal owner, Model model, RedirectAttributes redirect) {
        int photoCount = service.countPhotos(ownerKey(owner), id);
        var photos = validatePhotos(uploads, errors);
        if (!errors.hasErrors()) {
            try {
                service.edit(ownerKey(owner), id, listingForm, photos, clearPhotos);
                redirect.addFlashAttribute("notice", "Listing changes saved.");
                return REDIRECT_TO_LIST;
            } catch (PropertyListingService.DuplicateListingException ex) {
                errors.reject("duplicate", ex.getMessage());
            } catch (DataIntegrityViolationException ex) {
                rejectDuplicateConstraint(ex, errors);
            }
        }
        return showForm(model, id, photoCount);
    }

    @GetMapping("/{id}/availability")
    String availabilityForm(@PathVariable long id, Principal owner, Model model) {
        var listing = service.findOwnListing(ownerKey(owner), id);
        model.addAttribute("availabilityForm", new AvailabilityForm(
                listing.getUnitsAvailable(), listing.getAvailableFrom(), listing.getVersion()));
        return showAvailability(model, listing);
    }

    @PostMapping("/{id}/availability")
    String updateAvailability(@PathVariable long id, @Valid @ModelAttribute AvailabilityForm availabilityForm,
                              BindingResult errors, Principal owner, Model model, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return showAvailability(model, service.findOwnListing(ownerKey(owner), id));
        }
        service.updateAvailability(ownerKey(owner), id, availabilityForm);
        redirect.addFlashAttribute("notice", "Availability updated.");
        return REDIRECT_TO_LIST;
    }

    @PostMapping("/{id}/deactivate")
    String deactivate(@PathVariable long id, @RequestParam long version, Principal owner,
                      RedirectAttributes redirect) {
        service.changeActiveState(ownerKey(owner), id, version, false);
        redirect.addFlashAttribute("notice", "Listing deactivated.");
        return REDIRECT_TO_LIST;
    }

    @PostMapping("/{id}/reactivate")
    String reactivate(@PathVariable long id, @RequestParam long version, Principal owner,
                      RedirectAttributes redirect) {
        service.changeActiveState(ownerKey(owner), id, version, true);
        redirect.addFlashAttribute("notice", "Listing reactivated and submitted for review.");
        return REDIRECT_TO_LIST;
    }

    @GetMapping("/{id}/photos/{index}")
    ResponseEntity<byte[]> photo(@PathVariable long id, @PathVariable int index, Principal owner) {
        var photo = service.findPhoto(ownerKey(owner), id, index);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(photo.contentType())).body(photo.data());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    String listingChanged(RedirectAttributes redirect) {
        redirect.addFlashAttribute("notice", "The listing changed since you opened it. Open it again to retry.");
        return REDIRECT_TO_LIST;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<String> uploadTooLarge() {
        return ResponseEntity.status(413).contentType(MediaType.TEXT_PLAIN)
                .body("Upload up to five photos, with a 2 MB limit per photo.");
    }

    private String ownerKey(Principal owner) {
        return owner == null ? sharedOwnerKey : owner.getName();
    }

    private List<ListingPhoto> validatePhotos(List<MultipartFile> uploads, BindingResult errors) {
        try {
            return ListingPhotos.read(uploads == null ? Collections.emptyList() : uploads);
        } catch (IllegalArgumentException ex) {
            errors.reject("photos", ex.getMessage());
            return List.of();
        }
    }

    private void rejectDuplicateConstraint(DataIntegrityViolationException ex, BindingResult errors) {
        String detail = String.valueOf(ex.getMostSpecificCause().getMessage()).toLowerCase(Locale.ROOT);
        if (!detail.contains("uk_listing_owner_title_address")) {
            throw ex;
        }
        errors.reject("duplicate", PropertyListingService.DUPLICATE_MESSAGE);
    }

    private String showForm(Model model, Long id, int photoCount) {
        model.addAttribute("listingId", id);
        model.addAttribute("photoCount", photoCount);
        model.addAttribute("roomTypes", RoomType.values());
        return "listing/form";
    }

    private String showAvailability(Model model, PropertyListing listing) {
        model.addAttribute("listing", listing);
        return "listing/availability";
    }
}
