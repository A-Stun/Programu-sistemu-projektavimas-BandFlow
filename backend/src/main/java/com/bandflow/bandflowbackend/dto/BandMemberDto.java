package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.BandRole;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class BandMemberDto {
    private int userId;
    private String username;
    private String name;
    private BandRole role;
    private boolean creator;
    private boolean canRemove;
    private List<UserInstrumentDto> instruments;
}