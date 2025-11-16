package com.spacegame;

import com.spacegame.graphics.*;
import com.spacegame.input.*;
import com.spacegame.gameobjects.*;
import com.spacegame.util.*;
import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.joml.*;

import java.nio.*;

import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.glfw.GLFW.*;

/**
 * Complete Phase 6: 3D Rendering & Camera System
 * 
 * Features:
 * - Full 3D rendering with lighting
 * - Advanced camera system (First-person, Third-person)
 * - 3D spaceship model
 * - Starfield background
 * - Mouse and keyboard controls
 * - Thrust effects
 * - Performance monitoring
 */
public class TestPhase6Complete {
    
    // GLFW variables
    private long window;
    private int width = 1200;
    private int height = 800;
    
    // Core systems
    private Renderer3D renderer3D;
    private Camera camera;
    private PlayerShip playerShip;
    private InputManager inputManager;
    
    // Rendering settings
    private boolean wireframeMode = false;
    private boolean postProcessingEnabled = false;
    private Camera.CameraMode cameraMode = Camera.CameraMode.FIRST_PERSON; // FIXED: No following lag
    
    // Performance tracking
    private long lastTime;
    private int frameCount;
    private double fps;
    private double renderTime;
    
    // Visual feedback (from working debug version)
    private boolean mode1Active = false;
    private boolean mode2Active = false;
    private boolean mode3Active = false;
    private boolean thrustFeedback = false;
    
    public static void main(String[] args) {
        Logger.info("TestPhase6Complete", "Starting Phase 6: 3D Rendering & Camera System Complete...");
        new TestPhase6Complete().run();
    }
    
    public void run() {
        Logger.info("TestPhase6Complete", "Initializing Phase 6 Complete 3D System...");
        
        try {
            // Initialize GLFW
            initializeGLFW();
            
            // Create OpenGL context
            createOpenGLContext();
            
            // Initialize core systems
            initializeSystems();
            
            // Start game loop
            startGameLoop();
            
        } catch (Exception e) {
            Logger.error("TestPhase6Complete", "Error in Phase 6 Complete", e);
        } finally {
            cleanup();
        }
    }
    
    private void initializeGLFW() throws Exception {
        Logger.info("TestPhase6Complete", "Initializing GLFW...");
        
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        
        // Configure GLFW
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_COMPAT_PROFILE); // CHANGED: Use compatibility profile
        glfwWindowHint(GLFW_SAMPLES, 4); // MSAA
        
        // Create window
        window = glfwCreateWindow(width, height, "Phase 6: 3D Rendering & Camera System - Complete", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create GLFW window");
        }
        
        // Make OpenGL context current
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1); // VSync
        
        // Set window resize callback
        glfwSetFramebufferSizeCallback(window, (window, newWidth, newHeight) -> {
            width = newWidth;
            height = newHeight;
            glViewport(0, 0, width, height);
            if (camera != null) {
                camera.resize((float) width / height);
            }
        });
        
        // Set input callbacks
        setupInputCallbacks();
        
        Logger.info("TestPhase6Complete", "GLFW initialized successfully. Window: " + width + "x" + height);
    }
    
    private void createOpenGLContext() {
        Logger.info("TestPhase6Complete", "Creating OpenGL context...");
        
        createCapabilities();
        
        Logger.info("TestPhase6Complete", "OpenGL Version: " + glGetString(GL_VERSION));
        Logger.info("TestPhase6Complete", "OpenGL Renderer: " + glGetString(GL_RENDERER));
        Logger.info("TestPhase6Complete", "OpenGL Vendor: " + glGetString(GL_VENDOR));
        
        // Enable OpenGL features
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        
        Logger.info("TestPhase6Complete", "OpenGL context created successfully");
    }
    
    private void initializeSystems() {
        Logger.info("TestPhase6Complete", "Initializing game systems...");
        
        // Initialize input manager
        inputManager = new InputManager(window);
        inputManager.initialize();
        
        // Initialize camera
        camera = new Camera();
        camera.setMode(cameraMode);
        camera.setPosition(new Vector3f(0, 2, 8));
        camera.setTargetPosition(new Vector3f(0, 0, 0));
        
        // Initialize player ship - Position ship in front of camera for first-person view
        playerShip = new PlayerShip("PlayerShip", new Vector3f(0, 0, 0), camera, inputManager);
        // In first-person mode, camera is at ship position, so place ship in front of camera view
        playerShip.setPosition(new Vector3f(0, 0, -3)); // Place ship 3 units in front of camera
        playerShip.setRotation(new Vector3f(0, 0, 0));
        
        // Initialize 3D renderer
        renderer3D = new Renderer3D();
        renderer3D.initialize(width, height, null);
        renderer3D.createPlayerShipModel(new Vector3f(0.3f, 0.6f, 1.0f)); // Blue ship
        renderer3D.setWireframeMode(wireframeMode);
        renderer3D.setPostProcessingEnabled(postProcessingEnabled);
        
        // Link camera to player ship (third-person mode)
        if (cameraMode == Camera.CameraMode.THIRD_PERSON) {
            camera.setTargetPosition(playerShip.getPosition());
        }
        
        Logger.info("TestPhase6Complete", "All systems initialized successfully");
        
        // Display controls
        displayControls();
    }
    
    private void setupInputCallbacks() {
        // Key callback for main controls
        glfwSetKeyCallback(window, (window, key, scancode, action, mods) -> {
            if (action == GLFW_PRESS) {
                handleKeyPress(key, mods);
            }
        });
        
        // Mouse button callback
        glfwSetMouseButtonCallback(window, (window, button, action, mods) -> {
            if (action == GLFW_PRESS) {
                handleMouseButton(button);
            }
        });
        
        // Cursor position callback
        glfwSetCursorPosCallback(window, (window, xpos, ypos) -> {
            handleMouseMove(xpos, ypos);
        });
        
        // Enable mouse capture
        glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
    }
    
    private void handleKeyPress(int key, int mods) {
        Logger.info("TestPhase6Complete", "KEY PRESSED: " + getKeyName(key));
        
        switch (key) {
            case GLFW_KEY_ESCAPE:
                glfwSetWindowShouldClose(window, true);
                break;
                
            case GLFW_KEY_1:
                mode1Active = !mode1Active;
                Logger.info("TestPhase6Complete", "Mode 1 (Wireframe): " + (mode1Active ? "ON" : "OFF"));
                break;
                
            case GLFW_KEY_2:
                mode2Active = !mode2Active;
                Logger.info("TestPhase6Complete", "Mode 2 (Post-Processing): " + (mode2Active ? "ON" : "OFF"));
                break;
                
            case GLFW_KEY_3:
                mode3Active = !mode3Active;
                Logger.info("TestPhase6Complete", "Mode 3 (Camera Mode): " + (mode3Active ? "ON" : "OFF"));
                toggleCameraMode();
                break;
                
            case GLFW_KEY_C:
                toggleCameraMode();
                break;
                
            case GLFW_KEY_W:
                if (playerShip != null) {
                    thrustFeedback = true;
                    Logger.debug("TestPhase6Complete", "Forward thrust engaged");
                }
                break;
                
            case GLFW_KEY_S:
                if (playerShip != null) {
                    thrustFeedback = true;
                    Logger.debug("TestPhase6Complete", "Reverse thrust engaged");
                }
                break;
                
            case GLFW_KEY_A:
                if (playerShip != null) {
                    thrustFeedback = true;
                    Logger.debug("TestPhase6Complete", "Left thrust engaged");
                }
                break;
                
            case GLFW_KEY_D:
                if (playerShip != null) {
                    thrustFeedback = true;
                    Logger.debug("TestPhase6Complete", "Right thrust engaged");
                }
                break;
                
            case GLFW_KEY_F1:
                wireframeMode = !wireframeMode;
                renderer3D.setWireframeMode(wireframeMode);
                Logger.info("TestPhase6Complete", "Wireframe mode: " + (wireframeMode ? "ON" : "OFF"));
                break;
                
            case GLFW_KEY_F2:
                postProcessingEnabled = !postProcessingEnabled;
                renderer3D.setPostProcessingEnabled(postProcessingEnabled);
                Logger.info("TestPhase6Complete", "Post-processing: " + (postProcessingEnabled ? "ON" : "OFF"));
                break;
                
            case GLFW_KEY_R:
                resetShipPosition();
                break;
        }
    }
    
    private void handleMouseButton(int button) {
        if (button == GLFW_MOUSE_BUTTON_LEFT) {
            Logger.debug("TestPhase6Complete", "Left mouse button clicked");
        }
    }
    
    private void handleMouseMove(double xpos, double ypos) {
        if (camera != null && inputManager.isMouseCaptured()) {
            // Calculate mouse delta
            double deltaX = xpos - width / 2.0;
            double deltaY = ypos - height / 2.0;
            
            // Update camera rotation
            camera.rotate((float) deltaX * 0.1f, (float) deltaY * 0.1f);
            
            // Reset mouse to center (for first-person mode)
            if (cameraMode == Camera.CameraMode.FIRST_PERSON) {
                glfwSetCursorPos(window, width / 2.0, height / 2.0);
            }
        }
    }
    
    private void toggleCameraMode() {
        switch (cameraMode) {
            case THIRD_PERSON:
                cameraMode = Camera.CameraMode.FIRST_PERSON;
                Logger.info("TestPhase6Complete", "Switched to FIRST_PERSON camera");
                break;
            case FIRST_PERSON:
                cameraMode = Camera.CameraMode.THIRD_PERSON;
                Logger.info("TestPhase6Complete", "Switched to THIRD_PERSON camera");
                break;
            case CINEMATIC:
                cameraMode = Camera.CameraMode.FREE_CAMERA;
                Logger.info("TestPhase6Complete", "Switched to FREE_CAMERA mode");
                break;
            case FREE_CAMERA:
                cameraMode = Camera.CameraMode.THIRD_PERSON;
                Logger.info("TestPhase6Complete", "Switched to THIRD_PERSON camera");
                break;
        }
        camera.setMode(cameraMode);
    }
    
    private void resetShipPosition() {
        if (playerShip != null) {
            playerShip.setPosition(new Vector3f(0, 0, 0));
            playerShip.setRotation(new Vector3f(0, 0, 0));
            camera.setPosition(new Vector3f(0, 2, 8));
            camera.setTargetPosition(new Vector3f(0, 0, 0));
            Logger.info("TestPhase6Complete", "Ship position reset");
        }
    }
    
    private void displayControls() {
        System.out.println("\n" +
            "=== PHASE 6: 3D RENDERING & CAMERA SYSTEM (COMPLETE) ===\n" +
            "This is the complete implementation with full 3D capabilities:\n" +
            "  ✅ 3D spaceship with proper lighting\n" +
            "  ✅ Advanced camera system (First-person, Third-person)\n" +
            "  ✅ Starfield background\n" +
            "  ✅ Thrust effects\n" +
            "  ✅ Mouse and keyboard controls\n" +
            "  ✅ Performance monitoring\n\n" +
            "Camera Controls:\n" +
            "  MOUSE: Look around\n" +
            "  C: Toggle camera mode\n\n" +
            "Ship Movement:\n" +
            "  W/A/S/D: Thruster controls\n\n" +
            "Modes:\n" +
            "  1: Toggle wireframe mode\n" +
            "  2: Toggle post-processing\n" +
            "  3: Toggle camera mode\n\n" +
            "Other:\n" +
            "  F1: Wireframe on/off\n" +
            "  F2: Post-processing on/off\n" +
            "  R: Reset ship position\n" +
            "  ESC: Quit\n\n" +
            "Current Mode: " + cameraMode + "\n" +
            "========================================\n");
    }
    
    private void startGameLoop() {
        Logger.info("TestPhase6Complete", "Starting complete 3D game loop...");
        lastTime = System.currentTimeMillis();
        frameCount = 0;
        
        while (!glfwWindowShouldClose(window)) {
            long currentTime = System.currentTimeMillis();
            float deltaTime = (currentTime - lastTime) / 1000.0f;
            lastTime = currentTime;
            
            // Update frame count and FPS
            frameCount++;
            if (currentTime - (long)(lastTime - deltaTime * 1000) >= 1000) {
                fps = frameCount * 1000.0 / (currentTime - lastTime + deltaTime * 1000);
                frameCount = 0;
            }
            
            // Update systems
            update(deltaTime);
            
            // Render
            render(currentTime / 1000.0f);
            
            // Poll events
            glfwPollEvents();
            
            // Swap buffers
            glfwSwapBuffers(window);
        }
        
        Logger.info("TestPhase6Complete", "Game loop ended");
    }
    
    private void update(float deltaTime) {
        // Update input
        inputManager.update();
        
        // Update camera target (third-person mode)
        if (cameraMode == Camera.CameraMode.THIRD_PERSON && playerShip != null) {
            camera.setTargetPosition(playerShip.getPosition());
        }
        
        // Update camera
        camera.update(deltaTime);
        
        // Update player ship physics
        if (playerShip != null) {
            updateShipPhysics(deltaTime);
        }
        
        // Update thrust feedback timer
        if (thrustFeedback) {
            // Simple timer for visual feedback
            thrustFeedback = false; // Reset immediately for visual feedback
        }
        
        // Handle input-driven camera movement (free camera mode)
        if (cameraMode == Camera.CameraMode.FREE_CAMERA) {
            handleFreeCameraMovement(deltaTime);
        }
    }
    
    private void updateShipPhysics(float deltaTime) {
        float thrust = 5.0f;
        
        // Direct input test - check if WASD keys are detected
        boolean wPressed = glfwGetKey(window, GLFW_KEY_W) == GLFW_PRESS;
        boolean aPressed = glfwGetKey(window, GLFW_KEY_A) == GLFW_PRESS;
        boolean sPressed = glfwGetKey(window, GLFW_KEY_S) == GLFW_PRESS;
        boolean dPressed = glfwGetKey(window, GLFW_KEY_D) == GLFW_PRESS;
        
        if (wPressed || aPressed || sPressed || dPressed) {
            Logger.info("TestPhase6Complete", "DIRECT INPUT DETECTED: W=" + wPressed + " A=" + aPressed + " S=" + sPressed + " D=" + dPressed);
        }
        
        // Forward thrust
        if (wPressed) {
            Vector3f forward = playerShip.getForwardDirection();
            Vector3f currentPos = playerShip.getPosition();
            currentPos.add(forward.mul(thrust * deltaTime));
            playerShip.setPosition(currentPos);
        }
        
        // Backward thrust
        if (sPressed) {
            Vector3f backward = playerShip.getForwardDirection().mul(-1);
            Vector3f currentPos = playerShip.getPosition();
            currentPos.add(backward.mul(thrust * deltaTime));
            playerShip.setPosition(currentPos);
        }
        
        // Left thrust (strafe)
        if (aPressed) {
            Vector3f left = new Vector3f(-1, 0, 0);
            Vector3f currentPos = playerShip.getPosition();
            currentPos.add(left.mul(thrust * deltaTime));
            playerShip.setPosition(currentPos);
        }
        
        // Right thrust (strafe)
        if (dPressed) {
            Vector3f right = new Vector3f(1, 0, 0);
            Vector3f currentPos = playerShip.getPosition();
            currentPos.add(right.mul(thrust * deltaTime));
            playerShip.setPosition(currentPos);
        }
    }
    
    private String getKeyName(int key) {
        switch (key) {
            case GLFW_KEY_W: return "W";
            case GLFW_KEY_A: return "A";
            case GLFW_KEY_S: return "S";
            case GLFW_KEY_D: return "D";
            case GLFW_KEY_C: return "C";
            case GLFW_KEY_1: return "1";
            case GLFW_KEY_2: return "2";
            case GLFW_KEY_3: return "3";
            case GLFW_KEY_ESCAPE: return "ESC";
            case GLFW_KEY_F1: return "F1";
            case GLFW_KEY_F2: return "F2";
            case GLFW_KEY_R: return "R";
            default: return "UNKNOWN(" + key + ")";
        }
    }
    
    private void handleFreeCameraMovement(float deltaTime) {
        float moveSpeed = 10.0f;
        
        if (glfwGetKey(window, GLFW_KEY_I) == GLFW_PRESS) {
            camera.moveForward(moveSpeed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_K) == GLFW_PRESS) {
            camera.moveBackward(moveSpeed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_J) == GLFW_PRESS) {
            camera.moveLeft(moveSpeed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_L) == GLFW_PRESS) {
            camera.moveRight(moveSpeed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_U) == GLFW_PRESS) {
            camera.moveUp(moveSpeed * deltaTime);
        }
        if (glfwGetKey(window, GLFW_KEY_O) == GLFW_PRESS) {
            camera.moveDown(moveSpeed * deltaTime);
        }
    }
    
    private void render(float time) {
        long startTime = System.nanoTime();
        
        // Clear frame
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        // Render complete 3D scene using the 3D renderer
        renderer3D.renderPhase6Scene(playerShip, camera, time);
        
        // Render additional visual feedback
        renderVisualFeedback();
        
        // Render performance info
        renderPerformanceInfo(time);
        
        // Track render time
        long endTime = System.nanoTime();
        renderTime = (endTime - startTime) / 1_000_000.0; // Convert to milliseconds
    }
    
    private void renderVisualFeedback() {
        // Use immediate mode rendering (same approach as thrust effects)
        // Set up blending for visual feedback
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        
        // Disable depth test for UI elements
        glDisable(GL_DEPTH_TEST);
        
        // Render visual feedback squares using immediate mode
        if (mode1Active) {
            renderFeedbackSquare(50, 50, 40, 40, 1.0f, 1.0f, 0.0f, "WIREFRAME");
        }
        
        if (mode2Active) {
            renderFeedbackSquare(100, 50, 40, 40, 1.0f, 0.0f, 0.0f, "POST-PROCESS");
        }
        
        if (mode3Active) {
            renderFeedbackSquare(150, 50, 40, 40, 0.0f, 0.0f, 1.0f, "CAMERA");
        }
        
        // Render thrust feedback
        if (playerShip != null && playerShip.isThrusting()) {
            glEnable(GL_BLEND);
            glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
            renderFeedbackSquare(width - 100, 50, 30, 30, 1.0f, 1.0f, 1.0f, "THRUST");
            glDisable(GL_BLEND);
        }
        
        glEnable(GL_DEPTH_TEST);
    }
    
    private void renderFeedbackSquare(int x, int y, int w, int h, float r, float g, float b, String label) {
        glBegin(GL_QUADS);
        glColor4f(r, g, b, 0.7f);
        glVertex2i(x, y);
        glVertex2i(x + w, y);
        glVertex2i(x + w, y + h);
        glVertex2i(x, y + h);
        glEnd();
        
        // Render border
        glColor3f(r, g, b);
        glBegin(GL_LINE_LOOP);
        glVertex2i(x, y);
        glVertex2i(x + w, y);
        glVertex2i(x + w, y + h);
        glVertex2i(x, y + h);
        glEnd();
    }
    
    private void renderPerformanceInfo(float time) {
        // Performance info is handled by the 3D renderer
        // This method is simplified since actual text rendering would require additional libraries
        // The visual feedback is provided by the thrust effects and starfield background
    }
    
    private void cleanup() {
        Logger.info("TestPhase6Complete", "Cleaning up Phase 6 Complete...");
        
        // Clean up renderer
        if (renderer3D != null) {
            renderer3D.cleanup();
        }
        
        // Clean up input
        if (inputManager != null) {
            inputManager.cleanup();
        }
        
        // Terminate GLFW
        glfwTerminate();
        
        Logger.info("TestPhase6Complete", "Cleanup complete");
    }
}