package com.example.bandflow.api;

import com.example.bandflow.api.dto.BandDto;
import com.example.bandflow.api.dto.BandInvitationDto;
import com.example.bandflow.api.dto.BandMemberDto;
import com.example.bandflow.api.dto.BandRequest;
import com.example.bandflow.api.dto.JoinRequestDto;
import com.example.bandflow.api.dto.ListingRequest;
import com.example.bandflow.api.dto.LoginRequest;
import com.example.bandflow.api.dto.LoginResponse;
import com.example.bandflow.api.dto.MusicianSearchResultDto;
import com.example.bandflow.api.dto.ProfileDto;
import com.example.bandflow.api.dto.ProfileRequest;
import com.example.bandflow.api.dto.RegisterRequest;
import com.example.bandflow.api.dto.SearchResultDto;
import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("api/auth/register")
    Call<Void> register(@Body RegisterRequest request);

    @GET("api/profile")
    Call<ProfileDto> getProfile();

    @PUT("api/profile")
    Call<ProfileDto> updateProfile(@Body ProfileRequest request);

    @GET("api/bands/my")
    Call<List<BandDto>> getMyBands();

    @POST("api/bands")
    Call<BandDto> createBand(@Body BandRequest request);

    @PUT("api/bands/{bandId}")
    Call<BandDto> updateBand(@Path("bandId") int bandId, @Body BandRequest request);

    @GET("api/bands/{bandId}")
    Call<BandDto> getBandDetails(@Path("bandId") int bandId);

    @DELETE("api/bands/{bandId}")
    Call<Void> deleteBand(@Path("bandId") int bandId);

    @DELETE("api/bands/{bandId}/membership")
    Call<Void> leaveBand(@Path("bandId") int bandId);

    @GET("api/bands/{bandId}/members")
    Call<List<BandMemberDto>> getBandMembers(@Path("bandId") int bandId);

    @DELETE("api/bands/{bandId}/members/{memberUserId}")
    Call<Void> removeMember(@Path("bandId") int bandId, @Path("memberUserId") int memberUserId);

    @POST("api/bands/{bandId}/listings")
    Call<Void> createListing(@Path("bandId") int bandId, @Body ListingRequest request);

    @GET("api/search/bands")
    Call<List<SearchResultDto>> searchBands(@Query("instrument") Instrument instrument, @Query("experienceLevel") ExperienceLevel experienceLevel, @Query("genres") List<Genre> genres, @Query("location") String location);

    @POST("api/bands/{bandId}/listings/{listingId}/join-requests")
    Call<Void> sendJoinRequest(@Path("bandId") int bandId, @Path("listingId") int listingId);

    @GET("api/bands/{bandId}/join-requests")
    Call<List<JoinRequestDto>> getJoinRequests(@Path("bandId") int bandId);

    @PATCH("api/bands/{bandId}/join-requests/{requestId}/accept")
    Call<Void> acceptRequest(@Path("bandId") int bandId, @Path("requestId") int requestId);

    @PATCH("api/bands/{bandId}/join-requests/{requestId}/reject")
    Call<Void> rejectRequest(@Path("bandId") int bandId, @Path("requestId") int requestId);

    @GET("api/search/musicians")
    Call<List<MusicianSearchResultDto>> searchMusicians(@Query("instrument") Instrument instrument, @Query("experienceLevel") ExperienceLevel experienceLevel, @Query("genres") List<Genre> genres, @Query("location") String location);

    @POST("api/bands/{bandId}/invitations/{invitedUserId}")
    Call<Void> sendInvitation(@Path("bandId") int bandId, @Path("invitedUserId") int invitedUserId);

    @GET("api/invitations/my")
    Call<List<BandInvitationDto>> getMyInvitations();

    @PATCH("api/bands/{bandId}/invitations/{invitationId}/accept")
    Call<Void> acceptInvitation(@Path("bandId") int bandId, @Path("invitationId") int invitationId);

    @PATCH("api/bands/{bandId}/invitations/{invitationId}/reject")
    Call<Void> rejectInvitation(@Path("bandId") int bandId, @Path("invitationId") int invitationId);
}