package com.spacegame.state;

import com.spacegame.util.Logger;

/**
 * Advanced GameState base class
 * Provides common functionality for all game states
 */
public abstract class GameState {
    protected GameStateManager stateManager;
    protected String stateName;
    protected boolean initialized;
    protected boolean paused;
    
    public GameState(GameStateManager stateManager) {
        this.stateManager = stateManager;
        this.stateName = this.getClass().getSimpleName();
        this.initialized = false;
        this.paused = false;
    }
    
    /**
     * Initialize the state (called when state becomes active)
     */
    public void initialize() {
        if (!initialized) {
            onInitialize();
            initialized = true;
            Logger.info("GameState", "State initialized: " + stateName);
        }
    }
    
    /**
     * State-specific initialization logic
     */
    protected abstract void onInitialize();
    
    /**
     * Update the state
     */
    public final void update(float deltaTime) {
        if (!paused && initialized) {
            onUpdate(deltaTime);
        }
    }
    
    /**
     * State-specific update logic
     */
    protected abstract void onUpdate(float deltaTime);
    
    /**
     * Render the state
     */
    public final void render() {
        if (initialized) {
            onRender();
        }
    }
    
    /**
     * State-specific rendering logic
     */
    protected abstract void onRender();
    
    /**
     * Handle key press input
     */
    public boolean onKeyPress(int keyCode, int scancode, int mods) {
        return false; // Override in subclasses if needed
    }
    
    /**
     * Handle key release input
     */
    public boolean onKeyRelease(int keyCode, int scancode, int mods) {
        return false; // Override in subclasses if needed
    }
    
    /**
     * Handle mouse press input
     */
    public boolean onMousePress(int button, int mods, double x, double y) {
        return false; // Override in subclasses if needed
    }
    
    /**
     * Handle mouse release input
     */
    public boolean onMouseRelease(int button, int mods, double x, double y) {
        return false; // Override in subclasses if needed
    }
    
    /**
     * Handle mouse movement
     */
    public boolean onMouseMove(double x, double y) {
        return false; // Override in subclasses if needed
    }
    
    /**
     * Handle mouse scroll
     */
    public boolean onMouseScroll(double xOffset, double yOffset) {
        return false; // Override in subclasses if needed
    }
    
    /**
     * Pause the state
     */
    public void pause() {
        this.paused = true;
        onPause();
        Logger.info("GameState", "State paused: " + stateName);
    }
    
    /**
     * State-specific pause logic
     */
    protected void onPause() {
        // Override in subclasses if needed
    }
    
    /**
     * Resume the state
     */
    public void resume() {
        this.paused = false;
        onResume();
        Logger.info("GameState", "State resumed: " + stateName);
    }
    
    /**
     * State-specific resume logic
     */
    protected void onResume() {
        // Override in subclasses if needed
    }
    
    /**
     * Cleanup the state
     */
    public final void cleanup() {
        if (initialized) {
            onCleanup();
            initialized = false;
            Logger.info("GameState", "State cleaned up: " + stateName);
        }
    }
    
    /**
     * State-specific cleanup logic
     */
    protected abstract void onCleanup();
    
    /**
     * Get the state manager
     */
    public GameStateManager getStateManager() {
        return stateManager;
    }
    
    /**
     * Get the state name
     */
    public String getStateName() {
        return stateName;
    }
    
    /**
     * Check if state is initialized
     */
    public boolean isInitialized() {
        return initialized;
    }
    
    /**
     * Check if state is paused
     */
    public boolean isPaused() {
        return paused;
    }
    
    /**
     * Handle mouse press input
     */
    public void handleMousePress(int button, int x, int y) {
        // Default implementation - override in specific states
    }
    
    /**
     * Handle mouse release input
     */
    public void handleMouseRelease(int button, int x, int y) {
        // Default implementation - override in specific states
    }
    
    /**
     * Handle mouse move input
     */
    public void handleMouseMove(int x, int y) {
        // Default implementation - override in specific states
    }
    
    /**
     * Handle mouse drag input
     */
    public void handleMouseDrag(int button, int x, int y) {
        // Default implementation - override in specific states
    }
}
