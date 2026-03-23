package com.kwertie.ui.audio;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.util.HashMap;
import java.util.Map;

public class SoundManager {

    private static final SoundManager INSTANCE = new SoundManager();

    private static final double UI_VOLUME = 0.4;
    private static final double GAMEPLAY_VOLUME = 0.7;
    private static final double MUSIC_VOLUME = 0.3;

    private final Map<String, Media> sounds = new HashMap<>();
    private MediaPlayer backgroundMusic;

    private SoundManager() {
        loadSounds();
    }

    public static SoundManager getInstance() {
        return INSTANCE;
    }

    // --------------------------
    // Load all sounds from resources
    // --------------------------
    private void loadSounds() {
        // UI sounds
        sounds.put("click", loadMedia("/sounds/ui/ui_click_v1.wav"));
        sounds.put("hover", loadMedia("/sounds/ui/ui_hover_v3.wav"));
        sounds.put("open", loadMedia("/sounds/ui/ui_open_menu_v1.wav"));
        sounds.put("click_menu", loadMedia("/sounds/ui/ui_click_menu_v1.wav"));
        sounds.put("success", loadMedia("/sounds/ui/ui_correct_v2.wav"));
        sounds.put("error", loadMedia("/sounds/ui/ui_incorrect_v1.wav"));
        sounds.put("advance", loadMedia("/sounds/ui/ui_correct_v1.wav"));
        sounds.put("show", loadMedia("/sounds/ui/ui_show_v1.wav"));

        // Gameplay sounds
        sounds.put("hit_correct", loadMedia("/sounds/gameplay/game_correct_letter_v1.wav"));
        sounds.put("hit_incorrect", loadMedia("/sounds/gameplay/game_incorrect_v1.wav"));
        sounds.put("missed", loadMedia("/sounds/gameplay/game_missed_letter_v1.wav"));
        sounds.put("game_over", loadMedia("/sounds/gameplay/game_game_over_v1.wav"));

        // Background music
        sounds.put("typing_background", loadMedia("/music/typing_background.mp3"));
        sounds.put("typinghero_background", loadMedia("/music/typinghero_background.mp3"));
        sounds.put("main_background", loadMedia("/music/main_background.mp3"));
    }

    private Media loadMedia(String path) {
        try {
            return new Media(getClass().getResource(path).toExternalForm());
        } catch (NullPointerException e) {
            System.err.println("Sound file not found: " + path);
            return null;
        }
    }

    // --------------------------
    // UI Sounds
    // --------------------------
    public static void playClick() {
        INSTANCE.playSound("click", UI_VOLUME);
    }

    public static void playHover() {
        INSTANCE.playSound("hover", UI_VOLUME);
    }

    public static void playOpen() {
        INSTANCE.playSound("open", UI_VOLUME);
    }

    public static void playClickMenu() {
        INSTANCE.playSound("click_menu", UI_VOLUME);
    }

    public static void playSuccess() {
        INSTANCE.playSound("success", UI_VOLUME);
    }

    public static void playError() {
        INSTANCE.playSound("error", UI_VOLUME);
    }

    public static void playAdvance() {
        INSTANCE.playSound("advance", UI_VOLUME);
    }

    public static void playShow() {
        INSTANCE.playSound("show", UI_VOLUME);
    }

    // --------------------------
    // Gameplay Sounds
    // --------------------------
    public static void playGameplayHit(boolean correct) {
        if (correct) {
            INSTANCE.playSound("hit_correct", GAMEPLAY_VOLUME);
        } else {
            INSTANCE.playSound("hit_incorrect", GAMEPLAY_VOLUME);
        }
    }

    public static void playMissedLetter() {
        INSTANCE.playSound("missed", GAMEPLAY_VOLUME);
    }

    public static void playGameOver() {
        INSTANCE.playSound("game_over", GAMEPLAY_VOLUME);
    }

    // --------------------------
    // Background Music
    // --------------------------
    public static void playBackgroundMusic(String trackKey) {
        Media track = INSTANCE.sounds.get(trackKey);
        if (track == null)
            return;

        // If same track already playing → do nothing
        if (INSTANCE.backgroundMusic != null &&
                INSTANCE.backgroundMusic.getMedia() == track) {
            return;
        }

        // Stop current music if exists
        if (INSTANCE.backgroundMusic != null) {
            INSTANCE.backgroundMusic.stop();
        }

        INSTANCE.backgroundMusic = new MediaPlayer(track);
        INSTANCE.backgroundMusic.setCycleCount(MediaPlayer.INDEFINITE);
        INSTANCE.backgroundMusic.setVolume(MUSIC_VOLUME);
        INSTANCE.backgroundMusic.play();
    }

    public void stopBackgroundMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
        }
    }

    // --------------------------
    // Helper for playing short FX
    // --------------------------
    private void playSound(String key, double volume) {
        Media media = sounds.get(key);
        if (media != null) {
            MediaPlayer player = new MediaPlayer(media);
            player.setVolume(volume);
            player.play();

            // Auto-release resources
            player.setOnEndOfMedia(() -> {
                player.dispose();
            });
        }
    }
}