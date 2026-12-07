package com.bandflow.bandflowbackend.repository;

import com.bandflow.bandflowbackend.model.Instrument;
import com.bandflow.bandflowbackend.model.UserInstrument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserInstrumentRepository extends JpaRepository<UserInstrument, Integer> {
    List<UserInstrument> findByUserId(int userId);
    List<UserInstrument> findByUserIdIn(Collection<Integer> userIds);
    Optional<UserInstrument> findFirstByUserIdAndInstrument(int userId, Instrument instrument);
    void deleteByUserId(int userId);
}
