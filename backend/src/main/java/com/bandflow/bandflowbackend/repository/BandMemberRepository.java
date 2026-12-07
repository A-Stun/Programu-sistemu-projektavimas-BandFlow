package com.bandflow.bandflowbackend.repository;

import com.bandflow.bandflowbackend.model.BandMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BandMemberRepository extends JpaRepository<BandMember, Integer> {
    List<BandMember> findByBandId(int bandId);
    List<BandMember> findByUserId(int userId);
    Optional<BandMember> findByUserIdAndBandId(int userId, int bandId);
    int deleteByUserIdAndBandId(int userId, int bandId);
    void deleteByBandId(int bandId);
}
