package com.kwertie.repository;

import java.util.List;

public interface LeaderboardRepository {
    List<StoredLeaderboardEntry> loadAll();
    void saveAll(List<StoredLeaderboardEntry> entries);
}
