package com.example.bandflow.api.dto;

import com.example.bandflow.model.BandRole;
import lombok.Getter;
import java.util.List;

@Getter
public class BandMemberDto {
    private int userId;
    private String username;
    private String name;
    private BandRole role;
    private boolean creator;
    private boolean canRemove;
    private List<UserInstrumentDto> instruments;
}