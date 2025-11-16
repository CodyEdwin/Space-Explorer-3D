package com.spacegame.state;

import com.spacegame.util.Logger;

/**
 * Advanced GameStateManager for managing different game states
 * Supports state transitions, input handling, and lifecycle management
 */
public class GameStateManager {
    private GameState currentState;
    private java.util.Stack<GameState> stateStack;
    private boolean stateChanged;
    
    // State types
    public enum StateType {
        MAIN_MENU, PLAY, PAUSE, GAME_OVER, LOADING
    }
    
    public GameStateManager() {
        this.stateStack = new java.util.Stack<>();
        this.currentState = null;
        this.stateChanged = false;
        
        // Initialize default state
        Logger.info("GameStateManager", "GameStateManager initialized");
    }
    
    /**
     * Set the current state (replaces current state)
     */
    public void setState(GameState newState) {
        if (currentState != null) {
            // Clean up current state
            currentState.cleanup();
            Logger.info("GameStateManager", "Cleaned up current state");
        }
        
        currentState = newState;
        stateChanged = true;
        
        Logger.info("GameStateManager", "State changed to: " + newState.getClass().getSimpleName());
    }
    
    /**
     * Push a new state onto the stack (for modal states like pause)
     */
    public void pushState(GameState state) {
        if (currentState != null) {
            // Pause current state but don't clean it up
            Logger.info("GameStateManager", "Pushed state: " + state.getClass().getSimpleName());
        }
        
        stateStack.push(state);
        currentState = state;
        stateChanged = true;
    }
    
    /**
     * Pop the current state from the stack
     */
    public void popState() {
        if (!stateStack.isEmpty()) {
            GameState popped = stateStack.pop();
            popped.cleanup();
            Logger.info("GameStateManager", "Popped state: " + popped.getClass().getSimpleName());
            
            if (!stateStack.isEmpty()) {
                currentState = stateStack.peek();
                stateChanged = true;
                Logger.info("GameStateManager", "Restored state: " + currentState.getClass().getSimpleName());
            } else {
                currentState = null;
                stateChanged = true;
            }
        }
    }
    
    /**
     * Get the current state
     */
    public GameState getCurrentState() {
        return currentState;
    }
    
    /**
     * Update the current state
     */
    public void update(float deltaTime) {
        if (currentState != null) {
            currentState.update(deltaTime);
        }
        
        // Reset state change flag after update
        if (stateChanged) {
            stateChanged = false;
        }
    }
    
    /**
     * Render the current state
     */
    public void render() {
        if (currentState != null) {
            currentState.render();
        }
    }
    
    /**
     * Handle key press input
     */
    public boolean handleKeyPress(int keyCode, int scancode, int mods) {
        if (currentState != null) {
            // For now, just return true to indicate input was handled
            // In a full implementation, you'd need to define input handling methods
            return true;
        }
        return false;
    }
    
    /**
     * Handle key release input
     */
    public boolean handleKeyRelease(int keyCode, int scancode, int mods) {
        if (currentState != null) {
            return true;
        }
        return false;
    }
    
    /**
     * Handle mouse button press
     */
    public boolean handleMousePress(int button, int mods, double x, double y) {
        if (currentState != null) {
            return true;
        }
        return false;
    }
    
    /**
     * Handle mouse button release
     */
    public boolean handleMouseRelease(int button, int mods, double x, double y) {
        if (currentState != null) {
            return true;
        }
        return false;
    }
    
    /**
     * Handle mouse movement
     */
    public boolean handleMouseMove(double x, double y) {
        if (currentState != null) {
            return true;
        }
        return false;
    }
    
    /**
     * Handle mouse scroll
     */
    public boolean handleMouseScroll(double xOffset, double yOffset) {
        if (currentState != null) {
            return true;
        }
        return false;
    }
    
    /**
     * Check if state has changed
     */
    public boolean hasStateChanged() {
        return stateChanged;
    }
    
    /**
     * Create a state by type
     */
    public GameState createState(StateType type) {
        switch (type) {
            case MAIN_MENU:
                return new MainMenuState(this);
            case PLAY:
                return new PlayState(this);
            case PAUSE:
                return new PauseState(this);
            case GAME_OVER:
                return new GameOverState(this);
            case LOADING:
                return new LoadingState(this);
            default:
                Logger.warn("GameStateManager", "Unknown state type: " + type);
                return null;
        }
    }
    
    /**
     * Switch to a state by type
     */
    public void switchToState(StateType type) {
        GameState newState = createState(type);
        if (newState != null) {
            setState(newState);
        }
    }
    
    /**
     * Get the current state type
     */
    public StateType getCurrentStateType() {
        if (currentState == null) {
            return null;
        }
        
        if (currentState instanceof MainMenuState) {
            return StateType.MAIN_MENU;
        } else if (currentState instanceof PlayState) {
            return StateType.PLAY;
        } else if (currentState instanceof PauseState) {
            return StateType.PAUSE;
        } else if (currentState instanceof GameOverState) {
            return StateType.GAME_OVER;
        } else if (currentState instanceof LoadingState) {
            return StateType.LOADING;
        }
        
        return null;
    }
    
    /**
     * Check if a state is active
     */
    public boolean isStateActive(StateType type) {
        return getCurrentStateType() == type;
    }
    
    /**
     * Get state stack depth
     */
    public int getStateStackSize() {
        return stateStack.size();
    }
    
    /**
     * Clear all states and cleanup
     */
    public void cleanup() {
        Logger.info("GameStateManager", "Cleaning up GameStateManager");
        
        if (currentState != null) {
            currentState.cleanup();
            currentState = null;
        }
        
        while (!stateStack.isEmpty()) {
            GameState state = stateStack.pop();
            state.cleanup();
        }
        
        stateStack.clear();
    }
    
    /**
     * Reset to initial state
     */
    public void reset() {
        cleanup();
        Logger.info("GameStateManager", "GameStateManager reset");
    }
    
    /**
     * Handle mouse press input
     */
    public void handleMousePress(int button, int x, int y) {
        if (currentState != null) {
            // Convert to double coordinates as expected by the interface
            double doubleX = x;
            double doubleY = y;
            currentState.handleMousePress(button, x, y);
        }
    }
    
    /**
     * Handle mouse release input
     */
    public void handleMouseRelease(int button, int x, int y) {
        if (currentState != null) {
            currentState.handleMouseRelease(button, x, y);
        }
    }
    
    /**
     * Handle mouse move input
     */
    public void handleMouseMove(int x, int y) {
        if (currentState != null) {
            currentState.handleMouseMove(x, y);
        }
    }
    
    /**
     * Handle mouse drag input
     */
    public void handleMouseDrag(int button, int x, int y) {
        if (currentState != null) {
            currentState.handleMouseDrag(button, x, y);
        }
    }
}
