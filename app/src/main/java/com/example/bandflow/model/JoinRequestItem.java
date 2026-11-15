package com.example.bandflow.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class JoinRequestItem {
    private JoinRequest joinRequest;
    private User user;
    private List<UserInstrument> instruments;
}
