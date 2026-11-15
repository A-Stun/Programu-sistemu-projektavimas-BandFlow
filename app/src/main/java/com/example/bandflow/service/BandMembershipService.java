package com.example.bandflow.service;

import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.BandMember;
import com.example.bandflow.model.BandRole;
import com.example.bandflow.model.JoinRequest;

import java.util.ArrayList;
import java.util.List;

public class BandMembershipService {
    private final BandFlowDatabase database;

    public BandMembershipService(BandFlowDatabase database) {
        this.database = database;
    }

    public boolean removeMember(int currentUserId, int bandId, int memberUserId){
        Band band = database.bandDao().getBandById(bandId);
        if(band == null){
            return false;
        }
        boolean isAdmin = band.getCreatedByUserId() == currentUserId;
        if(!isAdmin){
            BandMember currentMembership = database.bandMemberDao().getMembership(currentUserId,bandId);
            isAdmin = currentMembership != null && currentMembership.getRole() == BandRole.ADMIN;
        }
        if(!isAdmin){
            return false;
        }

        if(band.getCreatedByUserId() == memberUserId){
            return false;
        }

        BandMember member = database.bandMemberDao().getMembership(memberUserId,bandId);
        if(member == null){
            return false;
        }

        if(member.getRole() == BandRole.ADMIN){
            return false;
        }

        return database.bandMemberDao().deleteMembership(memberUserId,bandId) > 0;
    }


    public boolean leaveBand(int currentUserId, int bandId){
        Band band = database.bandDao().getBandById(bandId);
        if (band == null) {
            return false;
        }
        if (band.getCreatedByUserId() == currentUserId) {
            return false;
        }
        BandMember membership = database.bandMemberDao().getMembership(currentUserId, bandId);
        if (membership == null) {
            return false;
        }
        return database.bandMemberDao().deleteMembership(currentUserId, bandId) > 0;
    }

    public boolean deleteBand(int currentUserId, int bandId) {
        Band band = database.bandDao().getBandById(bandId);
        if (band == null) {
            return false;
        }

        if (band.getCreatedByUserId() != currentUserId) {
            return false;
        }
        database.joinRequestDao().deleteRequestsByBandId(bandId);
        database.listingDao().deleteListingsByBandId(bandId);
        database.bandMemberDao().deleteMembersByBandId(bandId);
        return database.bandDao().deleteBandById(bandId) > 0;
    }

    public List<JoinRequest> getJoinRequestsForBand(int currentUserId, int bandId) {
        Band band = database.bandDao().getBandById(bandId);
        if (band == null) {
            return new ArrayList<>();
        }
        boolean isCreator = band.getCreatedByUserId() == currentUserId;
        BandMember membership = database.bandMemberDao().getMembership(currentUserId, bandId);
        boolean isAdmin = membership != null && membership.getRole() == BandRole.ADMIN;
        if (!isCreator && !isAdmin) {
            throw new SecurityException("User cannot read this band's join requests");
        }
        return database.joinRequestDao().getRequestsByBandId(bandId);
    }
}
