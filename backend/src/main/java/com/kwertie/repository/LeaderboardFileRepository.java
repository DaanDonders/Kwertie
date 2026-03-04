package com.kwertie.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardFileRepository implements LeaderboardRepository {

    private final Path filePath;
    private final ObjectMapper mapper = new ObjectMapper();

    public LeaderboardFileRepository(String fileLocation) {
        this.filePath = Paths.get(fileLocation);
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            if (Files.notExists(filePath)) {
                Path parent = filePath.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Files.writeString(filePath, "[]", StandardOpenOption.CREATE);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize leaderboard storage file.", e);
        }
    }

    @Override
    public synchronized List<StoredLeaderboardEntry> loadAll() {
        try {
            String json = Files.readString(filePath);
            return mapper.readValue(json, new TypeReference<List<StoredLeaderboardEntry>>() {});
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    @Override
    public synchronized void saveAll(List<StoredLeaderboardEntry> entries) {
        try {
            String json = mapper.writeValueAsString(entries);
            Files.writeString(filePath, json, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Could not save leaderboard.", e);
        }
    }
}
