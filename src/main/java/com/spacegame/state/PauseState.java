package com.spacegame.state;

import com.spacegame.util.Logger;

/**
 * Pause menu state
 */
public class PauseState extends GameState {
    
    public PauseState(GameStateManager stateManager) {
        super(stateManager);
    }
    
    @Override
    protected void onInitialize() {
        Logger.info("PauseState", "Initializing pause menu");
        // Initialize pause menu
    }
    
    @Override
    protected void onUpdate(float deltaTime) {
        // Handle pause menu input
    }
    
    @Override
    protected void onRender() {
        // Render pause overlay
    }
    
    @Override
    protected void onCleanup() {
        Logger.info("PauseState", "Cleaning up pause menu");
        // Cleanup pause resources
    }

}
