package com.kwertie.ui.application;

import com.kwertie.api.dto.ScoreCalculationResponse;

@FunctionalInterface
public interface GameEndListener {
    void onGameEnd(ScoreCalculationResponse response);
}