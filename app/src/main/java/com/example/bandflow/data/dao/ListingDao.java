package com.example.bandflow.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.bandflow.model.Listing;
import com.example.bandflow.model.ListingType;

import java.util.List;

@Dao
public interface ListingDao {
    @Insert
    long insert(Listing listing);
    @Query("SELECT * FROM listings")
    List<Listing> getAllListings();
    @Query("SELECT * FROM listings WHERE id = :id")
    Listing getListingById(int id);
    @Query("SELECT * FROM listings WHERE createdByUserId = :userId")
    List<Listing> getListingsByUserId(int userId);
    @Query("SELECT * FROM listings WHERE bandId = :bandId")
    List<Listing> getListingsByBandId(int bandId);
    @Query("SELECT * FROM listings WHERE listingType = :type")
    List<Listing> getListingsByType(ListingType type);

    @Query("DELETE FROM listings WHERE bandId = :bandId")
    void deleteListingsByBandId(int bandId);
}
