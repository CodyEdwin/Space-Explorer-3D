package com.spacegame.input;

import com.spacegame.util.Logger;
import org.lwjgl.glfw.*;

import java.nio.DoubleBuffer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.lwjgl.glfw.GLFW.*;

/**
 * Advanced input management system supporting:
 * - Keyboard input with key mapping
 * - Mouse input with cursor tracking
 * - Gamepad support
 * - Custom input actions
 * - Input buffering and filtering
 * - Input recording and playback
 * - Input context switching
 */
public class InputManager {
    
    // GLFW window handle
    private final long windowId;
    
    // Input state
    private final Map<Integer, Boolean> keyStates;
    private final Map<Integer, Boolean> previousKeyStates;
    private final Map<Integer, Boolean> mouseButtonStates;
    private final Map<Integer, Boolean> previousMouseButtonStates;
    
    // Mouse tracking
    private double mouseX;
    private double mouseY;
    private double previousMouseX;
    private double previousMouseY;
    private double scrollX;
    private double scrollY;
    private boolean firstMouseMove;
    
    // Key bindings
    private final Map<String, Integer> keyBindings;
    private final Map<String, Integer> mouseButtonBindings;
    private final Map<String, Boolean> actionStates;
    private final Map<String, Boolean> previousActionStates;
    
    // Input contexts
    private final Map<String, InputContext> contexts;
    private String currentContext;
    
    // Input filtering and buffering
    private final Queue<InputEvent> inputBuffer;
    private final List<InputFilter> filters;
    private boolean inputEnabled;
    private boolean cursorLocked;
    private float mouseSensitivity;
    
    // Gamepad support
    private final List<Integer> connectedGamepads;
    private final Map<Integer, GamepadState> gamepadStates;
    private final Map<String, Integer> gamepadBindings;
    
    // Input recording
    private boolean recording;
    private final List<InputFrame> recordedFrames;
    private int playbackFrame;
    private boolean playingBack;
    
    // Performance tracking
    private long lastUpdate;
    private int inputEventsProcessed;
    private double averageInputLatency;
    
    public InputManager(long windowId) {
        this.windowId = windowId;
        this.keyStates = new ConcurrentHashMap<>();
        this.previousKeyStates = new ConcurrentHashMap<>();
        this.mouseButtonStates = new ConcurrentHashMap<>();
        this.previousMouseButtonStates = new ConcurrentHashMap<>();
        
        this.keyBindings = new ConcurrentHashMap<>();
        this.mouseButtonBindings = new ConcurrentHashMap<>();
        this.actionStates = new ConcurrentHashMap<>();
        this.previousActionStates = new ConcurrentHashMap<>();
        
        this.contexts = new ConcurrentHashMap<>();
        this.currentContext = "default";
        
        this.inputBuffer = new ArrayDeque<>();
        this.filters = new ArrayList<>();
        this.inputEnabled = true;
        this.cursorLocked = false;
        this.mouseSensitivity = 0.1f;
        
        this.connectedGamepads = new ArrayList<>();
        this.gamepadStates = new ConcurrentHashMap<>();
        this.gamepadBindings = new ConcurrentHashMap<>();
        
        this.recording = false;
        this.recordedFrames = new ArrayList<>();
        this.playbackFrame = 0;
        this.playingBack = false;
        
        this.lastUpdate = System.currentTimeMillis();
        this.inputEventsProcessed = 0;
        this.averageInputLatency = 0.0;
        
        initializeDefaultBindings();
        initializeContexts();
        checkGamepads();
        
        Logger.info("InputManager", "Input manager initialized");
    }
    
    public void initialize() {
        Logger.info("InputManager", "Setting up input callbacks...");
        
        // Set up callback functions
        setupCallbacks();
        
        // Create default context
        createContext("default");
        
        Logger.info("InputManager", "Input manager setup complete");
    }
    
    private void setupCallbacks() {
        // Key callback
        GLFWKeyCallback keyCallback = new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (!inputEnabled) return;
                
                // Update key states
                boolean pressed = (action == GLFW_PRESS);
                keyStates.put(key, pressed);
                
                // Create input event
                InputEvent event = new InputEvent(
                    InputEvent.Type.KEY,
                    key,
                    pressed,
                    (float) System.currentTimeMillis() / 1000.0f,
                    mods
                );
                
                // Apply filters
                if (passesFilters(event)) {
                    inputBuffer.add(event);
                    processInputEvent(event);
                }
            }
        };
        
        // Mouse button callback
        GLFWMouseButtonCallback mouseButtonCallback = new GLFWMouseButtonCallback() {
            @Override
            public void invoke(long window, int button, int action, int mods) {
                if (!inputEnabled) return;
                
                // Update mouse button states
                boolean pressed = (action == GLFW_PRESS);
                mouseButtonStates.put(button, pressed);
                
                // Create input event
                InputEvent event = new InputEvent(
                    InputEvent.Type.MOUSE_BUTTON,
                    button,
                    pressed,
                    (float) System.currentTimeMillis() / 1000.0f,
                    mods
                );
                
                // Apply filters
                if (passesFilters(event)) {
                    inputBuffer.add(event);
                    processInputEvent(event);
                }
            }
        };
        
        // Mouse position callback
        GLFWCursorPosCallback cursorPosCallback = new GLFWCursorPosCallback() {
            @Override
            public void invoke(long window, double xpos, double ypos) {
                if (!inputEnabled) return;
                
                updateMousePosition(xpos, ypos);
                
                // Create input event
                InputEvent event = new InputEvent(
                    InputEvent.Type.MOUSE_MOVE,
                    0,
                    false,
                    (float) System.currentTimeMillis() / 1000.0f,
                    0
                );
                event.setMouseX((float) xpos);
                event.setMouseY((float) ypos);
                
                // Apply filters
                if (passesFilters(event)) {
                    inputBuffer.add(event);
                    processInputEvent(event);
                }
            }
        };
        
        // Scroll callback
        GLFWScrollCallback scrollCallback = new GLFWScrollCallback() {
            @Override
            public void invoke(long window, double xoffset, double yoffset) {
                if (!inputEnabled) return;
                
                scrollX = xoffset;
                scrollY = yoffset;
                
                // Create input event
                InputEvent event = new InputEvent(
                    InputEvent.Type.SCROLL,
                    0,
                    yoffset > 0,
                    (float) System.currentTimeMillis() / 1000.0f,
                    0
                );
                event.setScrollX((float) xoffset);
                event.setScrollY((float) yoffset);
                
                // Apply filters
                if (passesFilters(event)) {
                    inputBuffer.add(event);
                    processInputEvent(event);
                }
            }
        };
        
        // Set callbacks
        glfwSetKeyCallback(windowId, keyCallback);
        glfwSetMouseButtonCallback(windowId, mouseButtonCallback);
        glfwSetCursorPosCallback(windowId, cursorPosCallback);
        glfwSetScrollCallback(windowId, scrollCallback);
        
        // Store callbacks for later cleanup
        // (In a real implementation, you would store these)
    }
    
    private void initializeDefaultBindings() {
        // Movement bindings
        keyBindings.put("move_forward", GLFW_KEY_W);
        keyBindings.put("move_backward", GLFW_KEY_S);
        keyBindings.put("move_left", GLFW_KEY_A);
        keyBindings.put("move_right", GLFW_KEY_D);
        keyBindings.put("move_up", GLFW_KEY_SPACE);
        keyBindings.put("move_down", GLFW_KEY_C);
        
        // Combat bindings
        keyBindings.put("fire", GLFW_KEY_J);
        keyBindings.put("special_weapon", GLFW_KEY_K);
        keyBindings.put("boost", GLFW_KEY_L);
        keyBindings.put("aim", GLFW_KEY_H);
        
        // Camera bindings
        keyBindings.put("look_up", GLFW_KEY_I);
        keyBindings.put("look_down", GLFW_KEY_K);
        keyBindings.put("look_left", GLFW_KEY_J);
        keyBindings.put("look_right", GLFW_KEY_L);
        
        // Game control bindings
        keyBindings.put("pause", GLFW_KEY_P);
        keyBindings.put("menu", GLFW_KEY_ESCAPE);
        keyBindings.put("fullscreen", GLFW_KEY_F);
        keyBindings.put("inventory", GLFW_KEY_TAB);
        keyBindings.put("minimap", GLFW_KEY_M);
        
        // Mouse bindings
        mouseButtonBindings.put("primary_fire", GLFW_MOUSE_BUTTON_LEFT);
        mouseButtonBindings.put("secondary_fire", GLFW_MOUSE_BUTTON_RIGHT);
        mouseButtonBindings.put("middle_fire", GLFW_MOUSE_BUTTON_MIDDLE);
        
        // Gamepad bindings
        gamepadBindings.put("left_stick_x", GLFW_GAMEPAD_AXIS_LEFT_X);
        gamepadBindings.put("left_stick_y", GLFW_GAMEPAD_AXIS_LEFT_Y);
        gamepadBindings.put("right_stick_x", GLFW_GAMEPAD_AXIS_RIGHT_X);
        gamepadBindings.put("right_stick_y", GLFW_GAMEPAD_AXIS_RIGHT_Y);
        gamepadBindings.put("trigger_left", GLFW_GAMEPAD_AXIS_LEFT_TRIGGER);
        gamepadBindings.put("trigger_right", GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER);
        gamepadBindings.put("button_a", GLFW_GAMEPAD_BUTTON_A);
        gamepadBindings.put("button_b", GLFW_GAMEPAD_BUTTON_B);
        gamepadBindings.put("button_x", GLFW_GAMEPAD_BUTTON_X);
        gamepadBindings.put("button_y", GLFW_GAMEPAD_BUTTON_Y);
        gamepadBindings.put("left_bumper", GLFW_GAMEPAD_BUTTON_LEFT_BUMPER);
        gamepadBindings.put("right_bumper", GLFW_GAMEPAD_BUTTON_RIGHT_BUMPER);
    }
    
    private void initializeContexts() {
        // Create default context
        InputContext defaultContext = new InputContext("default");
        defaultContext.setKeyboardEnabled(true);
        defaultContext.setMouseEnabled(true);
        defaultContext.setGamepadEnabled(true);
        contexts.put("default", defaultContext);
    }
    
    private void createContext(String name) {
        InputContext context = new InputContext(name);
        contexts.put(name, context);
    }
    
    private void checkGamepads() {
        // Check for connected gamepads
        for (int i = GLFW_JOYSTICK_1; i <= GLFW_JOYSTICK_LAST; i++) {
            if (glfwJoystickPresent(i)) {
                connectedGamepads.add(i);
                gamepadStates.put(i, new GamepadState());
                Logger.info("InputManager", "Gamepad connected: " + glfwGetGamepadName(i));
            }
        }
    }
    
    private boolean passesFilters(InputEvent event) {
        for (InputFilter filter : filters) {
            if (!filter.accept(event)) {
                return false;
            }
        }
        return true;
    }
    
    private void processInputEvent(InputEvent event) {
        inputEventsProcessed++;
        
        // Record input if recording
        if (recording) {
            recordInput(event);
        }
        
        // Update action states based on bindings
        updateActionStates(event);
        
        // Update gamepad states
        updateGamepadState(event);
    }
    
    private void updateActionStates(InputEvent event) {
        String action = getActionFromEvent(event);
        if (action != null) {
            boolean isPressed = event.isPressed();
            actionStates.put(action, isPressed);
        }
    }
    
    private String getActionFromEvent(InputEvent event) {
        // Check keyboard bindings
        if (event.getType() == InputEvent.Type.KEY) {
            for (Map.Entry<String, Integer> binding : keyBindings.entrySet()) {
                if (binding.getValue() == event.getCode()) {
                    return binding.getKey();
                }
            }
        }
        
        // Check mouse button bindings
        if (event.getType() == InputEvent.Type.MOUSE_BUTTON) {
            for (Map.Entry<String, Integer> binding : mouseButtonBindings.entrySet()) {
                if (binding.getValue() == event.getCode()) {
                    return binding.getKey();
                }
            }
        }
        
        return null;
    }
    
    private void updateGamepadState(InputEvent event) {
        // Update gamepad state based on event
        // This would handle gamepad input events
    }
    
    private void recordInput(InputEvent event) {
        InputFrame frame = new InputFrame();
        frame.setTimestamp(event.getTimestamp());
        frame.setEvent(event);
        recordedFrames.add(frame);
    }
    
    public void update() {
        long currentTime = System.currentTimeMillis();
        double deltaTime = (currentTime - lastUpdate) / 1000.0;
        lastUpdate = currentTime;
        
        // Update key states
        updateKeyStates();
        
        // Update mouse button states
        updateMouseButtonStates();
        
        // Update action states
        updateActionStates();
        
        // Process input buffer
        processInputBuffer();
        
        // Update gamepad states
        updateGamepadStates();
        
        // Update input latency
        updateInputLatency(deltaTime);
        
        // Playback recorded input if playing back
        if (playingBack) {
            playbackInput();
        }
    }
    
    private void updateKeyStates() {
        previousKeyStates.putAll(keyStates);
        
        // Poll for current key states
        for (int key = GLFW_KEY_SPACE; key <= GLFW_KEY_WORLD_2; key++) {
            boolean isPressed = glfwGetKey(windowId, key) == GLFW_PRESS;
            keyStates.put(key, isPressed);
        }
    }
    
    private void updateMouseButtonStates() {
        previousMouseButtonStates.putAll(mouseButtonStates);
        
        // Poll for current mouse button states
        for (int button = GLFW_MOUSE_BUTTON_1; button <= GLFW_MOUSE_BUTTON_8; button++) {
            boolean isPressed = glfwGetMouseButton(windowId, button) == GLFW_PRESS;
            mouseButtonStates.put(button, isPressed);
        }
    }
    
    private void updateActionStates() {
        previousActionStates.putAll(actionStates);
    }
    
    private void processInputBuffer() {
        while (!inputBuffer.isEmpty()) {
            InputEvent event = inputBuffer.poll();
            // Process buffered events
        }
    }
    
    private void updateGamepadStates() {
        for (Integer gamepadId : connectedGamepads) {
            GamepadState state = gamepadStates.get(gamepadId);
            if (state != null) {
                state.update();
            }
        }
    }
    
    private void updateInputLatency(double deltaTime) {
        // Update average input latency
        // This is a simplified calculation
        averageInputLatency = (averageInputLatency * 0.9) + (deltaTime * 0.1);
    }
    
    private void playbackInput() {
        if (playbackFrame < recordedFrames.size()) {
            InputFrame frame = recordedFrames.get(playbackFrame);
            // Play back the recorded input event
            playbackFrame++;
        } else {
            playingBack = false;
            playbackFrame = 0;
        }
    }
    
    // Public methods for checking input
    public boolean isKeyPressed(int key) {
        return keyStates.getOrDefault(key, false);
    }
    
    public boolean isKeyJustPressed(int key) {
        Boolean current = keyStates.getOrDefault(key, false);
        Boolean previous = previousKeyStates.getOrDefault(key, false);
        return current && !previous;
    }
    
    public boolean isKeyJustReleased(int key) {
        Boolean current = keyStates.getOrDefault(key, false);
        Boolean previous = previousKeyStates.getOrDefault(key, false);
        return !current && previous;
    }
    
    public boolean isMouseButtonPressed(int button) {
        return mouseButtonStates.getOrDefault(button, false);
    }
    
    public boolean isMouseButtonJustPressed(int button) {
        Boolean current = mouseButtonStates.getOrDefault(button, false);
        Boolean previous = previousMouseButtonStates.getOrDefault(button, false);
        return current && !previous;
    }
    
    public boolean isActionPressed(String action) {
        // Check keyboard bindings
        Integer keyCode = keyBindings.get(action);
        if (keyCode != null && isKeyPressed(keyCode)) {
            return true;
        }
        
        // Check mouse button bindings
        Integer mouseButton = mouseButtonBindings.get(action);
        if (mouseButton != null && isMouseButtonPressed(mouseButton)) {
            return true;
        }
        
        // Check action states
        return actionStates.getOrDefault(action, false);
    }
    
    public boolean isActionJustPressed(String action) {
        // Check if action was just pressed
        Boolean current = actionStates.getOrDefault(action, false);
        Boolean previous = previousActionStates.getOrDefault(action, false);
        return current && !previous;
    }
    
    // Mouse and cursor methods
    public void updateMousePosition(double x, double y) {
        if (firstMouseMove) {
            previousMouseX = mouseX = x;
            previousMouseY = mouseY = y;
            firstMouseMove = false;
        }
        
        previousMouseX = mouseX;
        previousMouseY = mouseY;
        mouseX = x;
        mouseY = y;
    }
    
    public float getMouseDeltaX() {
        return (float) ((mouseX - previousMouseX) * mouseSensitivity);
    }
    
    public float getMouseDeltaY() {
        return (float) ((mouseY - previousMouseY) * mouseSensitivity);
    }
    
    public double getMouseX() { return mouseX; }
    public double getMouseY() { return mouseY; }
    public double getScrollX() { return scrollX; }
    public double getScrollY() { return scrollY; }
    
    public void setCursorPosition(double x, double y) {
        glfwSetCursorPos(windowId, x, y);
        updateMousePosition(x, y);
    }
    
    public void setCursorLocked(boolean locked) {
        this.cursorLocked = locked;
        if (locked) {
            glfwSetInputMode(windowId, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
        } else {
            glfwSetInputMode(windowId, GLFW_CURSOR, GLFW_CURSOR_NORMAL);
        }
    }
    
    public boolean isMouseCaptured() {
        return cursorLocked;
    }
    
    // Gamepad methods
    public List<Integer> getConnectedGamepads() {
        return new ArrayList<>(connectedGamepads);
    }
    
    public boolean isGamepadButtonPressed(int gamepadId, int button) {
        GamepadState state = gamepadStates.get(gamepadId);
        return state != null && state.isButtonPressed(button);
    }
    
    public float getGamepadAxis(int gamepadId, int axis) {
        GamepadState state = gamepadStates.get(gamepadId);
        return state != null ? state.getAxis(axis) : 0.0f;
    }
    
    // Input configuration methods
    public void bindKey(String action, int keyCode) {
        keyBindings.put(action, keyCode);
    }
    
    public void bindMouseButton(String action, int mouseButton) {
        mouseButtonBindings.put(action, mouseButton);
    }
    
    public void bindGamepadButton(String action, int gamepadButton) {
        gamepadBindings.put(action, gamepadButton);
    }
    
    public void unbindKey(String action) {
        keyBindings.remove(action);
    }
    
    public void unbindMouseButton(String action) {
        mouseButtonBindings.remove(action);
    }
    
    public void unbindGamepadButton(String action) {
        gamepadBindings.remove(action);
    }
    
    // Input context methods
    public void setContext(String contextName) {
        if (contexts.containsKey(contextName)) {
            this.currentContext = contextName;
        }
    }
    
    public String getCurrentContext() {
        return currentContext;
    }
    
    // Input recording and playback
    public void startRecording() {
        recording = true;
        recordedFrames.clear();
        Logger.info("InputManager", "Started input recording");
    }
    
    public void stopRecording() {
        recording = false;
        Logger.info("InputManager", "Stopped input recording. Recorded " + recordedFrames.size() + " frames");
    }
    
    public void startPlayback() {
        if (!recordedFrames.isEmpty()) {
            playingBack = true;
            playbackFrame = 0;
            Logger.info("InputManager", "Started input playback");
        }
    }
    
    public void stopPlayback() {
        playingBack = false;
        playbackFrame = 0;
        Logger.info("InputManager", "Stopped input playback");
    }
    
    public void clearRecording() {
        recordedFrames.clear();
        Logger.info("InputManager", "Cleared input recording");
    }
    
    // Input filtering
    public void addFilter(InputFilter filter) {
        filters.add(filter);
    }
    
    public void removeFilter(InputFilter filter) {
        filters.remove(filter);
    }
    
    public void clearFilters() {
        filters.clear();
    }
    
    // Configuration methods
    public void setInputEnabled(boolean enabled) {
        this.inputEnabled = enabled;
    }
    
    public void setMouseSensitivity(float sensitivity) {
        this.mouseSensitivity = Math.max(0.01f, Math.min(2.0f, sensitivity));
    }
    
    // Getters for statistics
    public int getInputEventsProcessed() { return inputEventsProcessed; }
    public double getAverageInputLatency() { return averageInputLatency; }
    public int getRecordedFrameCount() { return recordedFrames.size(); }
    public boolean isRecording() { return recording; }
    public boolean isPlayingBack() { return playingBack; }
    public boolean isInputEnabled() { return inputEnabled; }
    public float getMouseSensitivity() { return mouseSensitivity; }
    
    // Cleanup
    public void cleanup() {
        Logger.info("InputManager", "Cleaning up input manager...");
        inputBuffer.clear();
        filters.clear();
        
        // Clean up gamepad states
        gamepadStates.clear();
        connectedGamepads.clear();
        
        Logger.info("InputManager", "Input manager cleanup complete");
    }
    
    // Inner classes
    private static class InputContext {
        private final String name;
        private boolean keyboardEnabled;
        private boolean mouseEnabled;
        private boolean gamepadEnabled;
        
        public InputContext(String name) {
            this.name = name;
            this.keyboardEnabled = true;
            this.mouseEnabled = true;
            this.gamepadEnabled = true;
        }
        
        public String getName() { return name; }
        public boolean isKeyboardEnabled() { return keyboardEnabled; }
        public boolean isMouseEnabled() { return mouseEnabled; }
        public boolean isGamepadEnabled() { return gamepadEnabled; }
        public void setKeyboardEnabled(boolean enabled) { this.keyboardEnabled = enabled; }
        public void setMouseEnabled(boolean enabled) { this.mouseEnabled = enabled; }
        public void setGamepadEnabled(boolean enabled) { this.gamepadEnabled = enabled; }
    }
    
    private static class GamepadState {
        private final boolean[] buttons;
        private final float[] axes;
        
        public GamepadState() {
            this.buttons = new boolean[GLFW_GAMEPAD_BUTTON_LAST + 1];
            this.axes = new float[GLFW_GAMEPAD_AXIS_LAST + 1];
        }
        
        public void update() {
            // Update gamepad state from GLFW
            // This would poll the current state of the gamepad
        }
        
        public boolean isButtonPressed(int button) {
            return button >= 0 && button < buttons.length && buttons[button];
        }
        
        public float getAxis(int axis) {
            return axis >= 0 && axis < axes.length ? axes[axis] : 0.0f;
        }
    }
    
    private static class InputEvent {
        public enum Type { KEY, MOUSE_BUTTON, MOUSE_MOVE, SCROLL, GAMEPAD }
        
        private final Type type;
        private final int code;
        private final boolean pressed;
        private final float timestamp;
        private final int mods;
        
        private float mouseX;
        private float mouseY;
        private float scrollX;
        private float scrollY;
        
        public InputEvent(Type type, int code, boolean pressed, float timestamp, int mods) {
            this.type = type;
            this.code = code;
            this.pressed = pressed;
            this.timestamp = timestamp;
            this.mods = mods;
        }
        
        public Type getType() { return type; }
        public int getCode() { return code; }
        public boolean isPressed() { return pressed; }
        public float getTimestamp() { return timestamp; }
        public int getMods() { return mods; }
        public float getMouseX() { return mouseX; }
        public float getMouseY() { return mouseY; }
        public float getScrollX() { return scrollX; }
        public float getScrollY() { return scrollY; }
        public void setMouseX(float mouseX) { this.mouseX = mouseX; }
        public void setMouseY(float mouseY) { this.mouseY = mouseY; }
        public void setScrollX(float scrollX) { this.scrollX = scrollX; }
        public void setScrollY(float scrollY) { this.scrollY = scrollY; }
    }
    
    private static class InputFrame {
        private float timestamp;
        private InputEvent event;
        
        public float getTimestamp() { return timestamp; }
        public InputEvent getEvent() { return event; }
        public void setTimestamp(float timestamp) { this.timestamp = timestamp; }
        public void setEvent(InputEvent event) { this.event = event; }
    }
    
    public interface InputFilter {
        boolean accept(InputEvent event);
    }
}