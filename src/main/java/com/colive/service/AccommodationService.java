package com.colive.service;
import com.colive.entities.*;
import com.colive.form.AccommodationForm;
import com.colive.repository.AccommodationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor
public class AccommodationService {
    private final AccommodationRepository listings;
    public Accommodation owned(Long id, User owner) {
        Accommodation listing = listings.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Listing not found"));
        if (!listing.getOwner().getId().equals(owner.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the owner can change this listing");
        return listing;
    }
    public AccommodationForm form(Accommodation listing) {
        AccommodationForm form = new AccommodationForm();
        form.setTitle(listing.getTitle()); form.setLocation(listing.getLocation());
        form.setDescription(listing.getDescription()); form.setMonthlyRent(listing.getMonthlyRent());
        form.setTotalRooms(listing.getTotalRooms()); form.setAvailableRooms(listing.getAvailableRooms()); return form;
    }
    @Transactional
    public void save(Long id, User owner, AccommodationForm form) {
        if (!form.isVacancyValid()) throw new IllegalArgumentException("Available rooms cannot exceed total rooms");
        Accommodation listing = id==null ? new Accommodation() : owned(id,owner);
        listing.setOwner(owner); listing.setTitle(form.getTitle().trim()); listing.setLocation(form.getLocation().trim());
        listing.setDescription(form.getDescription().trim()); listing.setMonthlyRent(form.getMonthlyRent());
        listing.setTotalRooms(form.getTotalRooms()); listing.setAvailableRooms(form.getAvailableRooms());
        listings.save(listing);
    }
    @Transactional
    public void delete(Long id,User owner) { listings.delete(owned(id,owner)); }
}
