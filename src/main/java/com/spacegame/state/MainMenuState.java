package com.spacegame.state;

import com.spacegame.util.Logger;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_1;

/**
 * Main menu state for the game
 */
public class MainMenuState extends GameState {
    
    public MainMenuState(GameStateManager stateManager) {
        super(stateManager);
    }
    
    @Override
    protected void onInitialize() {
        Logger.info("MainMenuState", "Initializing main menu");
        // Initialize menu resources
    }
    
    @Override
    protected void onUpdate(float deltaTime) {
        // Update menu animations, handle input, etc.
    }
    
    @Override
    protected void onRender() {
        // Render menu background, buttons, etc.
    }
    
    @Override
    public boolean onKeyPress(int keyCode, int scancode, int mods) {
        // Handle menu navigation
        switch (keyCode) {
            case GLFW_KEY_ENTER:
            case GLFW_KEY_SPACE:
            case GLFW_KEY_1:
                Logger.info("MainMenuState", "Starting game - transitioning to PlayState");
                getStateManager().switchToState(GameStateManager.StateType.PLAY);
                return true;
            default:
                return false;
        }
    }
    
    @Override
    protected void onCleanup() {
        Logger.info("MainMenuState", "Cleaning up main menu");
        // Cleanup menu resources
    }

}
