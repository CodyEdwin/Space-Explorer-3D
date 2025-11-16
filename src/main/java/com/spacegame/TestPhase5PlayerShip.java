package com.spacegame;

import com.spacegame.gameobjects.PlayerShip;
import com.spacegame.graphics.Camera;
import com.spacegame.graphics.Renderer3D;
import com.spacegame.input.InputManager;
import com.spacegame.math.Camera3D;
import com.spacegame.util.Logger;
import org.joml.Vector3f;
import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.nio.IntBuffer;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.*;

/**
 * Test Phase 5: Player Ship Physics and Controls
 * Demonstrates:
 * - PlayerShip class with 3D physics
 * - WASD + mouse controls
 * - Camera integration
 * - Boost mechanics
 * - Debug information
 */
public class TestPhase5PlayerShip {
    
    // Window properties
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final String WINDOW_TITLE = "Space Explorer 3D - Phase 6: 3D Rendering & Camera";
    
    // GLFW variables
    private long window;
    private InputManager inputManager;
    private int actualWidth = WIDTH;  // Initialize with default values
    private int actualHeight = HEIGHT;
    
    // Game objects
    private PlayerShip playerShip;
    private Camera camera;
    
    // Phase 6: 3D Rendering & Camera System
    private Renderer3D renderer3D;
    
    // Timing
    private float lastTime;
    private float deltaTime;
    private boolean running;
    
    public static void main(String[] args) {
        System.out.println("=== Phase 6: 3D Rendering & Camera System ===");
        System.out.println("Starting Space Explorer 3D - Phase 6");
        
        TestPhase5PlayerShip test = new TestPhase5PlayerShip();
        test.run();
    }
    
    public void run() {
        try {
            initialize();
            gameLoop();
            cleanup();
        } catch (Exception e) {
            Logger.error("TestPhase5PlayerShip", "Error running test", e);
        }
    }
    
    private void initialize() throws Exception {
        Logger.info("TestPhase5PlayerShip", "Initializing Phase 5 test...");
        
        // Initialize GLFW
        if (!glfwInit()) {
            throw new RuntimeException("Unable to initialize GLFW");
        }
        
        // Log GLFW version and capabilities
        String glfwVersion = String.format("GLFW Version: %s", glfwGetVersionString());
        Logger.info("TestPhase5PlayerShip", glfwVersion);
        
        // Use maximum compatibility OpenGL setup for Windows
        glfwDefaultWindowHints();
        
        // Start with very basic settings - let Windows decide what's supported
        // Don't specify OpenGL version initially - let GLFW use defaults
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_COMPAT_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_FALSE);
        
        // Disable resizing to avoid potential issues with framebuffer resize
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);
        
        // Don't make window visible yet - only show after successful creation
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        
        // Common resolution that works on most Windows systems
        int testWidth = 1024;
        int testHeight = 768;
        
        // Try multiple resolutions with increasing compatibility
        int[] resolutionWidths = {WIDTH, testWidth, 800, 640};
        int[] resolutionHeights = {HEIGHT, testHeight, 600, 480};
        boolean windowCreated = false;
        int finalWidth = WIDTH;
        int finalHeight = HEIGHT;
        
        for (int i = 0; i < resolutionWidths.length && !windowCreated; i++) {
            Logger.info("TestPhase5PlayerShip", String.format("Trying window size: %dx%d", resolutionWidths[i], resolutionHeights[i]));
            
            window = glfwCreateWindow(resolutionWidths[i], resolutionHeights[i], WINDOW_TITLE, MemoryUtil.NULL, MemoryUtil.NULL);
            if (window != MemoryUtil.NULL) {
                windowCreated = true;
                finalWidth = resolutionWidths[i];
                finalHeight = resolutionHeights[i];
                Logger.info("TestPhase5PlayerShip", String.format("Window created successfully with size: %dx%d", finalWidth, finalHeight));
                break;
            } else {
                // Get the error code for this attempt
                long errorCode = 0;
                try (MemoryStack stack = MemoryStack.stackPush()) {
                    PointerBuffer errorBuffer = stack.mallocPointer(1);
                    errorCode = glfwGetError(errorBuffer);
                    Logger.warn("TestPhase5PlayerShip", String.format("Failed to create %dx%d window. Error code: %d", resolutionWidths[i], resolutionHeights[i], errorCode));
                }
            }
        }
        
        if (!windowCreated) {
            // Last attempt - minimal window hints
            Logger.warn("TestPhase5PlayerShip", "Attempting with minimal window hints...");
            glfwDefaultWindowHints();
            glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);
            
            window = glfwCreateWindow(640, 480, WINDOW_TITLE, MemoryUtil.NULL, MemoryUtil.NULL);
            if (window != MemoryUtil.NULL) {
                windowCreated = true;
                finalWidth = 640;
                finalHeight = 480;
                Logger.info("TestPhase5PlayerShip", "Window created with minimal hints (640x480)");
            }
        }
        
        if (!windowCreated) {
            throw new RuntimeException("Failed to create window with any resolution or settings");
        }
        
        // Store actual window dimensions
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer winWidth = stack.mallocInt(1);
            IntBuffer winHeight = stack.mallocInt(1);
            glfwGetWindowSize(window, winWidth, winHeight);
            actualWidth = winWidth.get(0);
            actualHeight = winHeight.get(0);
            Logger.info("TestPhase5PlayerShip", String.format("Final window size: %dx%d", actualWidth, actualHeight));
        }
        
        // Set up callbacks BEFORE making context current
        setupCallbacks();
        
        // Create and make OpenGL context current
        glfwMakeContextCurrent(window);
        
        // Now show the window since it's successfully created
        glfwShowWindow(window);
        
        // Make sure window is focused for input
        glfwFocusWindow(window);
        
        // Set vsync to disable for smoother testing
        glfwSwapInterval(0);
        
        // Create OpenGL capabilities and ensure context is valid
        GL.createCapabilities();
        
        // Verify OpenGL capabilities exist
        if (GL.getCapabilities() == null) {
            throw new RuntimeException("Failed to create OpenGL capabilities");
        }
        
        // OpenGL capabilities created successfully - proceed with configuration
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        
        // Set clear color (space blue)
        glClearColor(0.02f, 0.05f, 0.1f, 1.0f);
        
        // Initialize input manager
        inputManager = new InputManager(window);
        inputManager.initialize();
        
        // Add player-specific key bindings
        inputManager.bindKey("move_forward", GLFW_KEY_W);
        inputManager.bindKey("move_backward", GLFW_KEY_S);
        inputManager.bindKey("move_left", GLFW_KEY_A);
        inputManager.bindKey("move_right", GLFW_KEY_D);
        inputManager.bindKey("move_up", GLFW_KEY_SPACE);
        inputManager.bindKey("move_down", GLFW_KEY_C);
        inputManager.bindKey("boost", GLFW_KEY_LEFT_SHIFT);
        inputManager.bindKey("boost_alt", GLFW_KEY_RIGHT_SHIFT); // Support both shift keys
        
        // Camera initialization - Phase 6: 3D Rendering & Camera System
        camera = new Camera();
        camera.setAspectRatio((float) actualWidth / actualHeight);
        camera.setMode(Camera.CameraMode.FIRST_PERSON);
        
        // Initialize Phase 6 3D Renderer
        renderer3D = new Renderer3D();
        renderer3D.createPlayerShipModel(new Vector3f(0.2f, 0.6f, 1.0f)); // Blue ship
        
        // Initialize player ship with camera integration
        Vector3f startPosition = new Vector3f(0, 0, 0);
        playerShip = new PlayerShip("PlayerShip", startPosition, camera, inputManager);
        playerShip.setCameraFirstPerson(true); // Start in first person mode
        
        // Enable mouse capture for camera controls
        inputManager.setCursorLocked(true);
        
        // Initialize timing
        lastTime = (float) (glfwGetTime());
        deltaTime = 0.0f;
        running = true;
        
        Logger.info("TestPhase5PlayerShip", "Initialization complete!");
        printControls();
    }
    
    private void setupCallbacks() {
        // Window resize callback
        glfwSetFramebufferSizeCallback(window, new GLFWFramebufferSizeCallback() {
            @Override
            public void invoke(long window, int width, int height) {
                glViewport(0, 0, width, height);
                actualWidth = width;
                actualHeight = height;
                
                if (camera != null) {
                    camera.setAspectRatio((float) width / height);
                }
                
                // Update 3D renderer for window resize (Phase 6)
                if (renderer3D != null) {
                    renderer3D.onPhase6WindowResize(width, height);
                }
            }
        });
        
        // Window close callback
        glfwSetWindowCloseCallback(window, new GLFWWindowCloseCallback() {
            @Override
            public void invoke(long window) {
                running = false;
            }
        });
        
        // Key callback for window-specific controls
        glfwSetKeyCallback(window, new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                // Exit on ESC
                if (key == GLFW_KEY_ESCAPE && action == GLFW_PRESS) {
                    running = false;
                }
            }
        });
    }
    
    private void gameLoop() {
        Logger.info("TestPhase5PlayerShip", "Starting game loop...");
        
        float frameTime = 0.0f;
        int frameCount = 0;
        float fpsTimer = 0.0f;
        
        while (running && !glfwWindowShouldClose(window)) {
            // Calculate delta time
            float currentTime = (float) (glfwGetTime());
            deltaTime = currentTime - lastTime;
            lastTime = currentTime;
            
            // Cap delta time to prevent large jumps
            deltaTime = Math.min(deltaTime, 1.0f / 30.0f);
            
            // Poll events
            glfwPollEvents();
            
            // Update input manager
            inputManager.update();
            
            // Update game objects
            update(deltaTime);
            
            // Render
            render();
            
            // FPS calculation
            frameTime += deltaTime;
            frameCount++;
            fpsTimer += deltaTime;
            
            if (fpsTimer >= 1.0f) {
                float fps = frameCount / fpsTimer;
                Logger.debug("FPS", String.format("FPS: %.1f, Frame Time: %.3fms", fps, frameTime * 1000 / frameCount));
                fpsTimer = 0.0f;
                frameCount = 0;
                frameTime = 0.0f;
            }
        }
        
        Logger.info("TestPhase5PlayerShip", "Game loop ended");
    }
    
    private void update(float deltaTime) {
        // Update player ship
        if (playerShip != null) {
            playerShip.update(deltaTime);
        }
        
        // Handle special controls
        handleSpecialControls(deltaTime);
        
        // Update window title with ship info
        updateWindowTitle();
    }
    
    private void handleSpecialControls(float deltaTime) {
        // Print ship info periodically
        if (inputManager.isKeyJustPressed(GLFW_KEY_F1)) {
            if (playerShip != null) {
                playerShip.printShipInfo();
            }
        }
        
        // Reset ship position
        if (inputManager.isKeyJustPressed(GLFW_KEY_R)) {
            if (playerShip != null) {
                playerShip.resetPosition();
                Logger.info("TestPhase5PlayerShip", "Ship reset to origin");
            }
        }
        
        // Toggle debug mode
        if (inputManager.isKeyJustPressed(GLFW_KEY_F3)) {
            if (playerShip != null) {
                playerShip.setDebugMode(!playerShip.isDebugMode());
                Logger.info("TestPhase5PlayerShip", "Debug mode: " + playerShip.isDebugMode());
            }
        }
        
        // Apply random impulse (for testing physics)
        if (inputManager.isKeyJustPressed(GLFW_KEY_F)) {
            if (playerShip != null) {
                Vector3f randomImpulse = new Vector3f(
                    (float) (Math.random() - 0.5) * 50,
                    (float) (Math.random() - 0.5) * 50,
                    (float) (Math.random() - 0.5) * 50
                );
                playerShip.applyImpulse(randomImpulse);
                Logger.info("TestPhase5PlayerShip", "Applied random impulse: " + randomImpulse);
            }
        }
    }
    
    private void updateWindowTitle() {
        // Update title with current position and speed
        if (playerShip != null) {
            Vector3f pos = playerShip.getPosition();
            float speed = playerShip.getSpeed();
            boolean firstPerson = playerShip.isFirstPersonCamera();
            
            String cameraMode = firstPerson ? "First Person" : "Third Person";
            String title = String.format("%s | Pos: (%.1f, %.1f, %.1f) | Speed: %.1f m/s | %s", 
                WINDOW_TITLE, pos.x, pos.y, pos.z, speed, cameraMode);
            
            glfwSetWindowTitle(window, title);
        }
    }
    
    private void render() {
        // Ensure OpenGL context is current
        glfwMakeContextCurrent(window);
        
        // Get current time for animations
        float currentTime = (float) glfwGetTime();
        
        // Phase 6: 3D Rendering & Camera System (with safety check)
        if (renderer3D != null && playerShip != null && camera != null) {
            try {
                // Render complete 3D scene with starfield and ship
                renderer3D.renderPhase6Scene(playerShip, camera, currentTime);
                
                // Update window title to reflect 3D mode
                updateWindowTitle();
            } catch (Exception e) {
                // Emergency fallback to prevent hang
                Logger.error("TestPhase5PlayerShip", "3D rendering failed, falling back to 2D: " + e.getMessage());
                
                glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
                renderTestTriangle();
            }
        } else {
            // Fallback to simple triangle if 3D not available
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            renderTestTriangle();
        }
        
        // Swap buffers
        glfwSwapBuffers(window);
    }
    
    private void renderCoordinateSystem(float[] viewMatrix, float[] projectionMatrix) {
        // Ensure OpenGL context is current
        glfwMakeContextCurrent(window);
        
        // Check OpenGL state before rendering
        int error = GL11.glGetError();
        if (error != GL11.GL_NO_ERROR) {
            Logger.error("OpenGL", "OpenGL error before coordinate render: " + error);
        }
        
        // Set projection matrix (basic immediate mode setup)
        glMatrixMode(GL_PROJECTION);
        glLoadMatrixf(projectionMatrix);
        
        glMatrixMode(GL_MODELVIEW);
        glLoadMatrixf(viewMatrix);
        
        // Draw simple coordinate axes for reference
        glBegin(GL_LINES);
        
        // X-axis (red)
        glColor3f(1.0f, 0.0f, 0.0f);
        glVertex3f(-10.0f, 0.0f, 0.0f);
        glVertex3f(10.0f, 0.0f, 0.0f);
        
        // Y-axis (green)
        glColor3f(0.0f, 1.0f, 0.0f);
        glVertex3f(0.0f, -10.0f, 0.0f);
        glVertex3f(0.0f, 10.0f, 0.0f);
        
        // Z-axis (blue)
        glColor3f(0.0f, 0.0f, 1.0f);
        glVertex3f(0.0f, 0.0f, -10.0f);
        glVertex3f(0.0f, 0.0f, 10.0f);
        
        glEnd();
        
        // Draw ship indicator
        if (playerShip != null) {
            Vector3f pos = playerShip.getPosition();
            
            glPushMatrix();
            glTranslatef(pos.x, pos.y, pos.z);
            
            glBegin(GL_LINES);
            glColor3f(1.0f, 1.0f, 1.0f);
            
            // Simple ship shape
            glVertex3f(0.0f, 0.0f, 0.0f);
            glVertex3f(2.0f, 0.0f, 0.0f); // forward
            
            glVertex3f(0.0f, 0.0f, 0.0f);
            glVertex3f(-1.0f, 0.0f, 1.0f); // left wing
            
            glVertex3f(0.0f, 0.0f, 0.0f);
            glVertex3f(-1.0f, 0.0f, -1.0f); // right wing
            
            glEnd();
            glPopMatrix();
        }
    }
    
    private void renderShipInfo() {
        // Ensure OpenGL context is current
        glfwMakeContextCurrent(window);
        
        // Switch to 2D rendering
        glDisable(GL_DEPTH_TEST);
        glMatrixMode(GL_PROJECTION);
        glPushMatrix();
        glLoadIdentity();
        glOrtho(0, WIDTH, HEIGHT, 0, -1, 1);
        
        glMatrixMode(GL_MODELVIEW);
        glPushMatrix();
        glLoadIdentity();
        
        // Render ship information
        glColor3f(1.0f, 1.0f, 1.0f);
        renderText("=== PLAYER SHIP INFO ===", 10, HEIGHT - 30);
        
        if (playerShip != null) {
            Vector3f pos = playerShip.getPosition();
            float speed = playerShip.getSpeed();
            Vector3f vel = playerShip.getVelocity();
            
            renderText(String.format("Position: (%.1f, %.1f, %.1f)", pos.x, pos.y, pos.z), 10, HEIGHT - 50);
            renderText(String.format("Velocity: (%.1f, %.1f, %.1f)", vel.x, vel.y, vel.z), 10, HEIGHT - 70);
            renderText(String.format("Speed: %.1f m/s", speed), 10, HEIGHT - 90);
            renderText(String.format("Thrusting: %s", playerShip.isThrusting() ? "YES" : "NO"), 10, HEIGHT - 110);
            renderText(String.format("Camera: %s", playerShip.isFirstPersonCamera() ? "First Person" : "Third Person"), 10, HEIGHT - 130);
            
            if (playerShip.isBoostActive()) {
                renderText("BOOST: ACTIVE", 10, HEIGHT - 150);
            }
        }
        
        renderText("=== CONTROLS ===", 10, HEIGHT - 180);
        renderText("WASD: Thrust | Mouse: Rotate | SPACE/C: Up/Down | SHIFT: Boost", 10, HEIGHT - 200);
        renderText("V: Toggle Camera | R: Reset | F3: Debug | F1: Info | F: Impulse", 10, HEIGHT - 220);
        renderText("ESC: Quit", 10, HEIGHT - 240);
        
        // Restore 3D rendering
        glPopMatrix();
        glMatrixMode(GL_PROJECTION);
        glPopMatrix();
        glMatrixMode(GL_MODELVIEW);
        glEnable(GL_DEPTH_TEST);
    }
    
    private void renderText(String text, float x, float y) {
        // Simple text rendering using immediate mode
        // In a real implementation, you'd use proper font rendering
        char[] chars = text.toCharArray();
        float charWidth = 8.0f;
        
        for (int i = 0; i < chars.length; i++) {
            // Draw character at position (simplified)
            glRasterPos2f(x + (i * charWidth), y);
            // Note: This would need proper character rendering in a real implementation
        }
    }
    
    private float[] convertMatrix4fToFloatArray(org.joml.Matrix4f matrix) {
        float[] result = new float[16];
        matrix.get(result);
        return result;
    }
    
    private void renderTestTriangle() {
        // Get actual window framebuffer size for proper rendering
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer fbWidth = stack.mallocInt(1);
            IntBuffer fbHeight = stack.mallocInt(1);
            glfwGetFramebufferSize(window, fbWidth, fbHeight);
            
            int actualWidth = fbWidth.get(0);
            int actualHeight = fbHeight.get(0);
            
            // Ultra-simple triangle in 2D orthographic projection
            // Set up simple 2D orthographic view
            glMatrixMode(GL_PROJECTION);
            glLoadIdentity();
            glOrtho(0, actualWidth, actualHeight, 0, -1, 1);
            
            glMatrixMode(GL_MODELVIEW);
            glLoadIdentity();
            
            // Render a simple triangle in the center of screen
            glBegin(GL_TRIANGLES);
            glColor3f(1.0f, 0.0f, 0.0f);  // Red
            glVertex2f(actualWidth/2 - 50, actualHeight/2 - 50);
            
            glColor3f(0.0f, 1.0f, 0.0f);  // Green  
            glVertex2f(actualWidth/2 + 50, actualHeight/2 - 50);
            
            glColor3f(0.0f, 0.0f, 1.0f);  // Blue
            glVertex2f(actualWidth/2, actualHeight/2 + 50);
            glEnd();
        }
    }
    
    private void cleanup() {
        Logger.info("TestPhase5PlayerShip", "Cleaning up...");
        
        // Clean up 3D renderer (Phase 6)
        if (renderer3D != null) {
            renderer3D.cleanup();
            renderer3D = null;
        }
        
        // Clean up input manager
        if (inputManager != null) {
            inputManager.cleanup();
        }
        
        // Clean up window
        if (window != MemoryUtil.NULL) {
            glfwDestroyWindow(window);
        }
        
        // Terminate GLFW
        glfwTerminate();
        
        Logger.info("TestPhase5PlayerShip", "Cleanup complete!");
    }
    
    private void printControls() {
        System.out.println("\n=== PHASE 6: 3D RENDERING & CAMERA SYSTEM ===");
        System.out.println("Movement:");
        System.out.println("  W/A/S/D: Thrust forward/left/back/right");
        System.out.println("  SPACE: Thrust up");
        System.out.println("  C: Thrust down");
        System.out.println("  Mouse: Rotate view (yaw/pitch)");
        System.out.println("  Q/E: Roll left/right");
        System.out.println("  SHIFT: Boost");
        System.out.println();
        System.out.println("Camera:");
        System.out.println("  V: Toggle First/Third Person");
        System.out.println();
        System.out.println("3D Rendering Features:");
        System.out.println("  ✨ 3D Ship Model with proper lighting");
        System.out.println("  🌟 3D Starfield with parallax effects");
        System.out.println("  💥 Dynamic thrust effects");
        System.out.println("  🎥 Smooth camera following");
        System.out.println();
        System.out.println("Utility:");
        System.out.println("  R: Reset ship to origin");
        System.out.println("  F1: Print ship info to console");
        System.out.println("  F3: Toggle debug mode");
        System.out.println("  F: Apply random impulse (test physics)");
        System.out.println("  ESC: Quit");
        System.out.println();
        System.out.println("🎮 Experience full 3D space exploration!");
        System.out.println("========================\n");
    }
}