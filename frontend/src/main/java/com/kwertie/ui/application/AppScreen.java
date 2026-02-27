package com.kwertie.ui.application;

public enum AppScreen {

    MAIN("/screens/main/MainView.fxml"),
    SETTINGS("/screens/settings/SettingsView.fxml");

    private final String viewPath;

    AppScreen(String viewPath) {
        this.viewPath = viewPath;
    }

    public String getViewPath() {
        return viewPath;
    }
}