package com.spacegame.state;

import com.spacegame.util.Logger;

/**
 * Game over state
 */
public class GameOverState extends GameState {
    
    public GameOverState(GameStateManager stateManager) {
        super(stateManager);
    }
    
    @Override
    protected void onInitialize() {
        Logger.info("GameOverState", "Initializing game over screen");
        // Initialize game over screen
    }
    
    @Override
    protected void onUpdate(float deltaTime) {
        // Handle game over input
    }
    
    @Override
    protected void onRender() {
        // Render game over UI
    }
    
    @Override
    protected void onCleanup() {
        Logger.info("GameOverState", "Cleaning up game over screen");
        // Cleanup game over resources
    }

}
