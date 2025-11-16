package com.spacegame;

import com.spacegame.gameobjects.PlayerShip;
import com.spacegame.graphics.Camera;
import com.spacegame.input.InputManager;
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

/**
 * Test Phase 6: 3D Rendering & Camera System - STABLE VERSION
 * This is a minimal, stable baseline that will work reliably on Windows.
 * Demonstrates:
 * - Basic window creation and OpenGL setup
 * - Simple triangle rendering (visible test)
 * - Input handling (WASD controls)
 * - Proper cleanup
 */
public class TestPhase6Stable {
    
    // Window properties - Simple and reliable
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final String WINDOW_TITLE = "Space Explorer 3D - Phase 6: 3D Rendering & Camera (STABLE)";
    
    // GLFW variables
    private long window;
    private InputManager inputManager;
    
    // Game objects - Basic for now
    private PlayerShip playerShip;
    private Camera camera;
    
    // Timing
    private float lastTime;
    private float deltaTime;
    private boolean running;
    
    // Test mode - what to show on screen
    private enum TestMode {
        TRIANGLE,    // Simple colored triangle
        SQUARES,     // Rotating squares
        PATTERN      // Geometric pattern
    }
    private TestMode testMode = TestMode.TRIANGLE;
    
    public static void main(String[] args) {
        System.out.println("=== Phase 6: 3D Rendering & Camera System (STABLE) ===");
        System.out.println("Starting stable baseline version...");
        
        TestPhase6Stable test = new TestPhase6Stable();
        test.run();
    }
    
    public void run() {
        try {
            initialize();
            gameLoop();
            cleanup();
        } catch (Exception e) {
            Logger.error("TestPhase6Stable", "Error running test", e);
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initialize() throws Exception {
        Logger.info("TestPhase6Stable", "Initializing stable Phase 6 test...");
        
        // Initialize GLFW
        if (!glfwInit()) {
            throw new RuntimeException("Unable to initialize GLFW");
        }
        
        // Log GLFW version
        String glfwVersion = String.format("GLFW Version: %s", glfwGetVersionString());
        Logger.info("TestPhase6Stable", glfwVersion);
        
        // MINIMAL, STABLE WINDOW SETUP
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        
        // Create window with guaranteed dimensions
        window = glfwCreateWindow(WIDTH, HEIGHT, WINDOW_TITLE, MemoryUtil.NULL, MemoryUtil.NULL);
        if (window == MemoryUtil.NULL) {
            throw new RuntimeException("Failed to create basic window");
        }
        
        Logger.info("TestPhase6Stable", String.format("Window created successfully: %dx%d", WIDTH, HEIGHT));
        
        // Set up callbacks
        setupCallbacks();
        
        // Create and make OpenGL context current
        glfwMakeContextCurrent(window);
        
        // Show the window
        glfwShowWindow(window);
        
        // Set vsync to 0 for faster updates
        glfwSwapInterval(0);
        
        // Create OpenGL capabilities
        GL.createCapabilities();
        if (GL.getCapabilities() == null) {
            throw new RuntimeException("Failed to create OpenGL capabilities");
        }
        
        Logger.info("TestPhase6Stable", "OpenGL capabilities created successfully");
        
        // MINIMAL OpenGL settings
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        
        // Set clear color to blue (this will be visible on blue screen)
        glClearColor(0.0f, 0.0f, 0.8f, 1.0f);
        
        // Initialize input manager
        inputManager = new InputManager(window);
        inputManager.initialize();
        
        // Basic key bindings
        inputManager.bindKey("move_forward", GLFW_KEY_W);
        inputManager.bindKey("move_backward", GLFW_KEY_S);
        inputManager.bindKey("move_left", GLFW_KEY_A);
        inputManager.bindKey("move_right", GLFW_KEY_D);
        
        // Camera initialization
        camera = new Camera();
        camera.setAspectRatio((float) WIDTH / HEIGHT);
        camera.setMode(Camera.CameraMode.FIRST_PERSON);
        
        // Initialize player ship
        Vector3f startPosition = new Vector3f(0, 0, 0);
        playerShip = new PlayerShip("PlayerShip", startPosition, camera, inputManager);
        
        // Initialize timing
        lastTime = (float) (glfwGetTime());
        deltaTime = 0.0f;
        running = true;
        
        Logger.info("TestPhase6Stable", "Initialization complete!");
        printControls();
    }
    
    private void setupCallbacks() {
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
                
                // Change test mode
                if (action == GLFW_PRESS) {
                    switch (key) {
                        case GLFW_KEY_1:
                            testMode = TestMode.TRIANGLE;
                            Logger.info("TestPhase6Stable", "Switched to Triangle mode");
                            break;
                        case GLFW_KEY_2:
                            testMode = TestMode.SQUARES;
                            Logger.info("TestPhase6Stable", "Switched to Squares mode");
                            break;
                        case GLFW_KEY_3:
                            testMode = TestMode.PATTERN;
                            Logger.info("TestPhase6Stable", "Switched to Pattern mode");
                            break;
                    }
                }
            }
        });
    }
    
    private void gameLoop() {
        Logger.info("TestPhase6Stable", "Starting stable game loop...");
        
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
                Logger.debug("FPS", String.format("FPS: %.1f", fps));
                fpsTimer = 0.0f;
                frameCount = 0;
                frameTime = 0.0f;
            }
        }
        
        Logger.info("TestPhase6Stable", "Game loop ended");
    }
    
    private void update(float deltaTime) {
        // Update player ship
        if (playerShip != null) {
            playerShip.update(deltaTime);
        }
        
        // Update window title with ship info
        updateWindowTitle();
    }
    
    private void updateWindowTitle() {
        // Update title with current position and test mode
        if (playerShip != null) {
            Vector3f pos = playerShip.getPosition();
            float speed = playerShip.getSpeed();
            
            String title = String.format("%s | Pos: (%.1f, %.1f, %.1f) | Speed: %.1f m/s | Mode: %s", 
                WINDOW_TITLE, pos.x, pos.y, pos.z, speed, testMode.name());
            
            glfwSetWindowTitle(window, title);
        }
    }
    
    private void render() {
        // Ensure OpenGL context is current
        glfwMakeContextCurrent(window);
        
        // Clear to blue
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        // Render based on test mode
        switch (testMode) {
            case TRIANGLE:
                renderTriangle();
                break;
            case SQUARES:
                renderSquares();
                break;
            case PATTERN:
                renderPattern();
                break;
        }
        
        // Swap buffers
        glfwSwapBuffers(window);
    }
    
    private void renderTriangle() {
        // Simple, reliable triangle rendering
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(0, WIDTH, HEIGHT, 0, -1, 1);
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Render colorful triangle
        glBegin(GL_TRIANGLES);
        glColor3f(1.0f, 0.0f, 0.0f);  // Red
        glVertex2f(WIDTH/2 - 50, HEIGHT/2 - 50);
        
        glColor3f(0.0f, 1.0f, 0.0f);  // Green  
        glVertex2f(WIDTH/2 + 50, HEIGHT/2 - 50);
        
        glColor3f(0.0f, 0.0f, 1.0f);  // Blue
        glVertex2f(WIDTH/2, HEIGHT/2 + 50);
        glEnd();
    }
    
    private void renderSquares() {
        // Render multiple squares in different positions
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(0, WIDTH, HEIGHT, 0, -1, 1);
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Render multiple squares
        float[] squareColors = {
            1.0f, 0.0f, 0.0f,  // Red
            0.0f, 1.0f, 0.0f,  // Green
            0.0f, 0.0f, 1.0f,  // Blue
            1.0f, 1.0f, 0.0f,  // Yellow
            1.0f, 0.0f, 1.0f,  // Magenta
            0.0f, 1.0f, 1.0f   // Cyan
        };
        
        float[] positions = {
            100, 100, 150, 100, 150, 150, 100, 150,  // Square 1
            300, 100, 350, 100, 350, 150, 300, 150,  // Square 2
            500, 100, 550, 100, 550, 150, 500, 150,  // Square 3
            100, 300, 150, 300, 150, 350, 100, 350,  // Square 4
            300, 300, 350, 300, 350, 350, 300, 350,  // Square 5
            500, 300, 550, 300, 550, 350, 500, 350   // Square 6
        };
        
        for (int i = 0; i < 6; i++) {
            int colorIndex = i * 3;
            glColor3f(
                squareColors[colorIndex],
                squareColors[colorIndex + 1],
                squareColors[colorIndex + 2]
            );
            
            int posIndex = i * 8;
            glBegin(GL_QUADS);
            glVertex2f(positions[posIndex], positions[posIndex + 1]);
            glVertex2f(positions[posIndex + 2], positions[posIndex + 3]);
            glVertex2f(positions[posIndex + 4], positions[posIndex + 5]);
            glVertex2f(positions[posIndex + 6], positions[posIndex + 7]);
            glEnd();
        }
    }
    
    private void renderPattern() {
        // Render geometric pattern
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(0, WIDTH, HEIGHT, 0, -1, 1);
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Render circle approximation
        glColor3f(1.0f, 0.0f, 0.0f);
        glBegin(GL_LINE_LOOP);
        
        float radius = 100.0f;
        float centerX = WIDTH / 2;
        float centerY = HEIGHT / 2;
        
        for (int i = 0; i < 32; i++) {
            float angle = (float) (i * 2 * Math.PI / 32);
            float x = centerX + (float) Math.cos(angle) * radius;
            float y = centerY + (float) Math.sin(angle) * radius;
            glVertex2f(x, y);
        }
        glEnd();
        
        // Render additional geometric shapes
        glColor3f(0.0f, 1.0f, 0.0f);
        glBegin(GL_LINES);
        glVertex2f(centerX - 150, centerY);
        glVertex2f(centerX + 150, centerY);
        glVertex2f(centerX, centerY - 150);
        glVertex2f(centerX, centerY + 150);
        glEnd();
    }
    
    private void cleanup() {
        Logger.info("TestPhase6Stable", "Cleaning up...");
        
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
        
        Logger.info("TestPhase6Stable", "Cleanup complete!");
    }
    
    private void printControls() {
        System.out.println("\n=== PHASE 6: 3D RENDERING & CAMERA SYSTEM (STABLE) ===");
        System.out.println("This is a stable baseline version with:");
        System.out.println("  ✅ Working window and OpenGL context");
        System.out.println("  ✅ Multiple rendering modes to test graphics");
        System.out.println("  ✅ Basic WASD movement");
        System.out.println("  ✅ Proper input handling");
        System.out.println();
        System.out.println("Test Modes (press number keys to change):");
        System.out.println("  1: Triangle - Simple colored triangle");
        System.out.println("  2: Squares - Multiple colored squares");
        System.out.println("  3: Pattern - Geometric pattern");
        System.out.println();
        System.out.println("Controls:");
        System.out.println("  W/A/S/D: Movement controls");
        System.out.println("  ESC: Quit");
        System.out.println();
        System.out.println("IMPORTANT: If you can see any geometric shapes on the screen,");
        System.out.println("           your graphics system is working correctly!");
        System.out.println();
        System.out.println("If you see a BLUE SCREEN with NO SHAPES, there's a graphics issue.");
        System.out.println("If you see COLORED SHAPES, the system is working!");
        System.out.println("========================\n");
    }
}