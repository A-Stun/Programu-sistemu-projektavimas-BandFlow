package com.example.bandflow.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class BandMemberItem {
    private User user;
    private BandRole role;
    private List<UserInstrument> instruments;
}
