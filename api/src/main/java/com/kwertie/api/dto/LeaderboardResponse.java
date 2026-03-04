package com.kwertie.api.dto;

import java.util.List;

public class LeaderboardResponse {

    private List<LeaderboardEntryResponse> entries;

    public LeaderboardResponse() {
    }

    public LeaderboardResponse(List<LeaderboardEntryResponse> entries) {
        this.entries = entries;
    }

    public List<LeaderboardEntryResponse> getEntries() {
        return entries;
    }

    public void setEntries(List<LeaderboardEntryResponse> entries) {
        this.entries = entries;
    }
}