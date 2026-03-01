package com.kwertie.ui.infrastructure;

import java.util.List;

import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameMode;

public interface WordProvider {
    List<String> getWords(GameMode gameMode, Difficulty difficulty);
}