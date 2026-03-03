package com.kwertie.service;

import com.kwertie.score.LeaderboardEntry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Service voor leaderboard beheer
 */
public class LeaderboardService {

    private final List<LeaderboardEntry> entries = new ArrayList<>();

    /**
     * Voeg een entry toe
     */
    public void addEntry(LeaderboardEntry entry) {
        entries.add(entry);
    }

    /**
     * Haal het leaderboard op, gesorteerd van hoog naar laag
     */
    public List<LeaderboardEntry> getLeaderboard() {
        return entries.stream()
                .sorted(Comparator.comparingInt(LeaderboardEntry::getPoints).reversed())
                .toList();
    }

    /**
     * Optioneel: reset het leaderboard
     */
    public void clearLeaderboard() {
        entries.clear();
    }
}

