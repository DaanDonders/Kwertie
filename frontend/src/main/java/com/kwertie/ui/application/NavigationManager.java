package com.kwertie.ui.application;

import java.io.IOException;
import java.util.EnumMap;
import java.util.function.Function;

import com.kwertie.ui.audio.SoundManager;
import com.kwertie.ui.controller.AppShellController;
import com.kwertie.ui.controller.BaseController;
import com.kwertie.ui.controller.FallingWordsController;
import com.kwertie.ui.controller.TypingController;
import com.kwertie.ui.controller.TypingResultController;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameMode;
import com.kwertie.ui.domain.GameModeConfig;
import com.kwertie.ui.infrastructure.BackendService;
import com.kwertie.ui.typinghero.TypingHeroController;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

/**
 * NavigationManager
 *
 * Beheert navigatie tussen schermen en game modes:
 * - Start game modes met automatische dependency-injectie
 * - Laadt FXML views in AppShellController
 * - Houdt huidige controller bij voor referentie
 */
public class NavigationManager {

    private final AppShellController appShellController;
    private final BackendService backendService;
    private Object currentController;

    // Map game mode → controller factory (config → controller)
    private final EnumMap<GameMode, Function<GameModeConfig, BaseController>> controllerFactories = new EnumMap<>(
            GameMode.class);

    public NavigationManager(AppShellController appShellController, BackendService backendService) {
        this.appShellController = appShellController;
        this.backendService = backendService;

        // Registreer factory voor Typing game mode
        controllerFactories.put(GameMode.TYPING, config -> {
            TypingController controller = new TypingController(config);
            controller.setBackendService(backendService);
            controller.setGameEndListener(response -> {
                TypingResultController resultController = (TypingResultController) startGame(
                        GameMode.TYPING_RESULT,
                        config.getDifficulty());
                if (resultController != null)
                    resultController.setResponse(response);
            });
            return controller;
        });

        // Registreer factory voor Falling Words
        controllerFactories.put(GameMode.FALLING_WORDS, config -> {
            FallingWordsController controller = new FallingWordsController();
            controller.setBackendService(backendService);
            return controller;
        });

        // Registreer factory voor Typing Result
        controllerFactories.put(GameMode.TYPING_RESULT, config -> {
            TypingResultController controller = new TypingResultController();
            controller.setBackendService(backendService);
            return controller;
        });

        // Registreer factory voor Typing Hero game mode Result
        controllerFactories.put(GameMode.TYPING_HERO, config -> {
            TypingHeroController controller = new TypingHeroController(config);
            controller.setBackendService(backendService);
            controller.setGameEndListener(response -> {
                TypingResultController resultController = (TypingResultController) startGame(
                        GameMode.TYPING_RESULT,
                        config.getDifficulty());
                if (resultController != null)
                    resultController.setResponse(response);
                SoundManager.playBackgroundMusic("main_background");
            });
            return controller;
        });
    }

    // Navigeer naar een AppScreen (bijv. MAIN of SETTINGS)
    public void goTo(AppScreen screen) {
        if (currentController instanceof TypingController tc) {
            tc.cleanup();
        }
        loadView(screen.getViewPath(), screen != AppScreen.MAIN);
    }

    // Start een game mode met dependency injectie
    public Object startGame(GameMode mode, Difficulty difficulty) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(mode.getPlayingViewPath()));

            // Maak GameModeConfig aan
            GameModeConfig config = new GameModeConfig(mode, difficulty);

            // Maak correcte controller op basis van GameModeConfig via geregistreerde
            // factory
            Function<GameModeConfig, BaseController> factory = controllerFactories.get(mode);
            if (factory != null)
                loader.setController(factory.apply(config));

            Parent view = loader.load();

            // Injecteer navigation
            BaseController controller = loader.getController();
            controller.setNavigation(this);
            controller.setBackendService(backendService);

            // Toon view in AppShell
            appShellController.setContent(view, true);
            if (mode == GameMode.TYPING_HERO)
                SoundManager.playBackgroundMusic("typinghero_background");

            currentController = controller;
            return controller;

        } catch (IOException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    // Laadt een FXML view in AppShell met home-knop visibility boolean
    private void loadView(String fxmlPath, boolean showHome) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            Object controller = loader.getController();
            if (controller instanceof BaseController baseController) {
                baseController.setNavigation(this);
                baseController.setBackendService(backendService);
            }
            currentController = controller;
            appShellController.setContent(view, showHome);

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    // Huidige controller teruggeven
    public BaseController getCurrentController() {
        return (BaseController) currentController;
    }
}