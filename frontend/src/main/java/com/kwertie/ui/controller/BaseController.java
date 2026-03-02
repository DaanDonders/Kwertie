package com.kwertie.ui.controller;

import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.infrastructure.BackendService;

import javafx.application.Platform;

/**
 * BaseController
 *
 * Abstracte basiscontroller voor alle UI-controllers:
 * - Bevat references naar NavigationManager en BackendService
 * - Biedt helper voor uitvoeren op JavaFX thread
 */
public abstract class BaseController {

    protected NavigationManager navigation;
    protected BackendService backendService;

    // Injecteer NavigationManager
    public void setNavigation(NavigationManager navigation) {
        this.navigation = navigation;
    }

    // Injecteer BackendService
    public void setBackendService(BackendService backendService) {
        this.backendService = backendService;
    }

    // Helper: voer code uit op JavaFX thread
    protected void runOnFxThread(Runnable runnable) {
        if (Platform.isFxApplicationThread()) {
            runnable.run();
        } else {
            Platform.runLater(runnable);
        }
    }
}