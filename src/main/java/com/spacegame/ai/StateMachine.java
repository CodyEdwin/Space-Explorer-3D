package com.spacegame.ai;

/**
 * State machine implementation for AI state management
 */
public class StateMachine {
    
    public interface State {
        void enter();
        void update(float deltaTime);
        void exit();
    }
    
    private State currentState;
    private String currentStateName;
    
    public StateMachine() {
        this.currentState = null;
        this.currentStateName = "none";
    }
    
    public void changeState(State newState) {
        if (currentState != null) {
            currentState.exit();
        }
        
        currentState = newState;
        currentStateName = newState.getClass().getSimpleName();
        
        if (currentState != null) {
            currentState.enter();
        }
    }
    
    public void update(float deltaTime) {
        if (currentState != null) {
            currentState.update(deltaTime);
        }
    }
    
    public State getCurrentState() {
        return currentState;
    }
    
    public String getCurrentStateName() {
        return currentStateName;
    }
    
    public boolean isInState(Class<? extends State> stateClass) {
        return currentState != null && stateClass.isInstance(currentState);
    }
}
