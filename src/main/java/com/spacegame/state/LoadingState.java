package com.spacegame.state;

import com.spacegame.util.Logger;

/**
 * Loading state for async resource loading
 */
public class LoadingState extends GameState {
    
    public LoadingState(GameStateManager stateManager) {
        super(stateManager);
    }
    
    @Override
    protected void onInitialize() {
        Logger.info("LoadingState", "Initializing loading screen");
        // Initialize loading resources
    }
    
    @Override
    protected void onUpdate(float deltaTime) {
        // Update loading progress
    }
    
    @Override
    protected void onRender() {
        // Render loading screen
    }
    
    @Override
    protected void onCleanup() {
        Logger.info("LoadingState", "Cleaning up loading screen");
        // Cleanup loading resources
    }

}
