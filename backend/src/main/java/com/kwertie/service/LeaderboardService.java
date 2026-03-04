package com.kwertie.service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.kwertie.repository.LeaderboardRepository;
import com.kwertie.repository.StoredLeaderboardEntry;
import com.kwertie.score.LeaderboardEntry;
import com.kwertie.score.Username;

/**
 * Service voor leaderboard beheer
 */
public class LeaderboardService {

    private final LeaderboardRepository repository;

    public LeaderboardService(LeaderboardRepository repository) {
        this.repository = repository;
    }

    /**
     * Voeg een entry toe
     */
    public void addEntry(String usernameRaw, int points) {
        Username username = new Username(usernameRaw); // exact 3 letters + uppercase
        List<StoredLeaderboardEntry> all = repository.loadAll();
        all.add(new StoredLeaderboardEntry(username.getValue(), points));
        repository.saveAll(all);
    }

    /**
     * Haal het leaderboard op, gesorteerd van hoog naar laag
     */
    public List<LeaderboardEntry> getLeaderboard() {
        return repository.loadAll().stream()
                .map(se -> new LeaderboardEntry(new Username(se.getUsername()), se.getPoints()))
                .sorted(Comparator.comparingInt(LeaderboardEntry::getPoints).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Optioneel: reset het leaderboard
     */
    public void clearLeaderboard() {
        repository.saveAll(List.of());
    }
}

