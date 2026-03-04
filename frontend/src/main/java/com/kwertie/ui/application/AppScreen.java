package com.kwertie.ui.application;

/**
 * AppScreen
 *
 * Enum voor hoofdschermen van de applicatie:
 * - Bevat mapping van schermnaam naar FXML pad
 * - Wordt gebruikt door NavigationManager voor navigatie
 */
public enum AppScreen {

    MAIN("/screens/main/MainView.fxml"),
    SETTINGS("/screens/settings/SettingsView.fxml"),

    RESULT("/screens/typing/TypingResult.fxml"),
    LEADERBOARD("/screens/leaderboard/LeaderboardView.fxml");


    private final String viewPath;

    AppScreen(String viewPath) {
        this.viewPath = viewPath;
    }

    public String getViewPath() {
        return viewPath;
    }
}