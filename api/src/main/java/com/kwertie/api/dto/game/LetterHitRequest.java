package com.kwertie.api.dto.game;

public record LetterHitRequest(
                String sessionId,
                String letter) {
}