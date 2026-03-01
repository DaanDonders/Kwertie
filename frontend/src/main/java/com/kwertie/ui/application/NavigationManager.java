package com.kwertie.ui.application;

import java.io.IOException;
import java.util.EnumMap;
import java.util.function.Function;

import com.kwertie.ui.controller.AppShellController;
import com.kwertie.ui.controller.TypingController;
import com.kwertie.ui.controller.TypingResultController;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameMode;
import com.kwertie.ui.domain.GameModeConfig;
import com.kwertie.ui.infrastructure.WordProvider;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

/**
 * Verantwoordelijk voor navigatie tussen schermen en starten van game modes.
 * Beheert ook het aanmaken van controllers met de juiste dependencies.
 */
public class NavigationManager {

    private final AppShellController appShellController;
    private final WordProvider wordProvider;

    private Object currentController;

    /** Map van game mode naar controller factory (config → controller) */
    private final EnumMap<GameMode, Function<GameModeConfig, Object>> controllerFactories = new EnumMap<>(
            GameMode.class);

    public NavigationManager(AppShellController appShellController, WordProvider wordProvider) {
        this.appShellController = appShellController;
        this.wordProvider = wordProvider;

        // Registreer controller factories voor alle game modes
        controllerFactories.put(GameMode.TYPING, config -> {
            TypingController controller = new TypingController(wordProvider, config);

            controller.setGameEndListener(response -> {

                startGame(GameMode.TYPING_RESULT, config.getDifficulty());

                TypingResultController resultController = getCurrentController(TypingResultController.class);

                if (resultController != null) {
                    resultController.setResponse(response);
                }
            });

            return controller;
        });
        controllerFactories.put(GameMode.FALLING_WORDS,
                config -> new com.kwertie.ui.controller.FallingWordsController());
        controllerFactories.put(GameMode.TYPING_RESULT, config -> new TypingResultController());
        // Meer game modes kunnen hier eenvoudig toegevoegd worden
    }

    /**
     * Navigeer naar een niet-game scherm (bijv. hoofdmenu of instellingen)
     */
    public void goTo(AppScreen screen) {
        loadView(screen.getViewPath(), screen != AppScreen.MAIN); // Home knop zichtbaar tenzij Main
    }

    /**
     * Start een game mode en injecteer automatisch dependencies via de factory
     */
    public void startGame(GameMode mode, Difficulty difficulty) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(mode.getPlayingViewPath()));

            // Maak GameModeConfig aan
            GameModeConfig config = new GameModeConfig(mode, difficulty);

            // Maak controller aan via de geregistreerde factory
            Function<GameModeConfig, Object> factory = controllerFactories.get(mode);
            if (factory != null) {
                loader.setController(factory.apply(config));
            }

            Parent view = loader.load();

            // Indien controller navigable is, geef NavigationManager door
            Object controller = loader.getController();
            if (controller instanceof Navigable navigable) {
                navigable.setNavigation(this);
            }

            // Zet de content in AppShell
            appShellController.setContent(view, true);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Laadt een FXML view in AppShell met optie voor Home zichtbaarheid
     */
    private void loadView(String fxmlPath, boolean showHome) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            Object controller = loader.getController();
            if (controller instanceof Navigable navigable) {
                navigable.setNavigation(this);
            }

            // Keep track of currently displayed controller
            currentController = controller;

            appShellController.setContent(view, showHome);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T getCurrentController(Class<T> clazz) {
        if (clazz.isInstance(currentController)) {
            return (T) currentController;
        }
        return null;
    }
}