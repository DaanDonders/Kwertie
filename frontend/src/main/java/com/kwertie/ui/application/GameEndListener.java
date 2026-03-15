package com.kwertie.ui.application;

import com.kwertie.api.dto.score.ScoreCalculationResponse;

/**
 * GameEndListener
 *
 * Functionele interface voor game-einde events:
 * - Wordt aangeroepen wanneer een spel eindigt
 * - Ontvangt score data van BackendService
 * - UI-controllers implementeren dit om resultaat te tonen
 */
@FunctionalInterface
public interface GameEndListener {
    void onGameEnd(ScoreCalculationResponse response);
}