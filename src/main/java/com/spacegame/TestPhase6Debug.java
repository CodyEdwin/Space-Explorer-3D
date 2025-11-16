package com.spacegame;

import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

/**
 * DEBUG VERSION - Tests input handling specifically
 * This version will help identify why keys aren't working
 */
public class TestPhase6Debug {
    
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final String WINDOW_TITLE = "INPUT DEBUG - Press any key to test!";
    
    private long window;
    private boolean running = true;
    
    // Track what we've tested
    private boolean keyPressed = false;
    private int lastKeyPressed = -1;
    private int keyPressCount = 0;
    
    public static void main(String[] args) {
        System.out.println("=== INPUT DEBUG VERSION ===");
        System.out.println("Testing input handling to identify the problem...");
        System.out.println();
        
        TestPhase6Debug debug = new TestPhase6Debug();
        debug.run();
    }
    
    public void run() {
        try {
            initialize();
            gameLoop();
            cleanup();
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initialize() throws Exception {
        System.out.println("Step 1: Initializing GLFW...");
        
        // Initialize GLFW
        if (!glfwInit()) {
            throw new RuntimeException("Unable to initialize GLFW");
        }
        
        System.out.println("✓ GLFW initialized successfully");
        
        // Get GLFW version
        String glfwVersion = glfwGetVersionString();
        System.out.println("✓ GLFW Version: " + glfwVersion);
        
        // Create window
        System.out.println("Step 2: Creating window...");
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);
        
        window = glfwCreateWindow(WIDTH, HEIGHT, WINDOW_TITLE, MemoryUtil.NULL, MemoryUtil.NULL);
        if (window == MemoryUtil.NULL) {
            throw new RuntimeException("Failed to create window");
        }
        
        System.out.println("✓ Window created successfully");
        
        // CRITICAL: Make sure window is visible and focused
        System.out.println("Step 3: Making window visible and focused...");
        glfwShowWindow(window);
        glfwFocusWindow(window); // Explicitly focus the window
        
        // Make context current
        System.out.println("Step 4: Making OpenGL context current...");
        glfwMakeContextCurrent(window);
        
        // Disable vsync to see immediate results
        glfwSwapInterval(0);
        
        // Create OpenGL capabilities
        System.out.println("Step 5: Creating OpenGL capabilities...");
        GL.createCapabilities();
        
        // Test OpenGL
        System.out.println("✓ OpenGL Version: " + glGetString(GL_VERSION));
        System.out.println("✓ OpenGL Vendor: " + glGetString(GL_VENDOR));
        System.out.println("✓ OpenGL Renderer: " + glGetString(GL_RENDERER));
        
        // Set up input callbacks
        System.out.println("Step 6: Setting up input callbacks...");
        setupInputCallbacks();
        
        // Basic OpenGL setup
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glClearColor(0.0f, 0.0f, 0.8f, 1.0f); // Blue background
        
        System.out.println("✓ Initialization complete!");
        System.out.println();
        System.out.println("=== INSTRUCTIONS ===");
        System.out.println("Look at the window - you should see a blue background");
        System.out.println("Press ANY key (1, 2, 3, W, A, S, D, SPACE, etc.)");
        System.out.println("If the key works, you should see changes in the window");
        System.out.println("Also watch the console for debug messages");
        System.out.println("ESC should close the window immediately");
        System.out.println();
    }
    
    private void setupInputCallbacks() {
        System.out.println("  Setting up window close callback...");
        glfwSetWindowCloseCallback(window, new GLFWWindowCloseCallback() {
            @Override
            public void invoke(long window) {
                System.out.println("🔴 WINDOW CLOSE: User pressed window close button");
                running = false;
            }
        });
        
        System.out.println("  Setting up key callback...");
        glfwSetKeyCallback(window, new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                System.out.println("🔑 KEY EVENT: key=" + key + " action=" + action + " scancode=" + scancode);
                
                if (action == GLFW_PRESS) {
                    keyPressed = true;
                    lastKeyPressed = key;
                    keyPressCount++;
                    
                    System.out.println("✅ KEY PRESSED: " + getKeyName(key) + " (count: " + keyPressCount + ")");
                    
                    if (key == GLFW_KEY_ESCAPE) {
                        System.out.println("🟡 ESC key detected - closing window");
                        running = false;
                    }
                } else if (action == GLFW_RELEASE) {
                    System.out.println("🟡 KEY RELEASED: " + getKeyName(key));
                } else if (action == GLFW_REPEAT) {
                    System.out.println("🟡 KEY REPEATED: " + getKeyName(key));
                }
            }
        });
        
        System.out.println("✓ Input callbacks configured");
    }
    
    private String getKeyName(int key) {
        if (key == GLFW_KEY_ESCAPE) return "ESC";
        if (key == GLFW_KEY_1) return "1";
        if (key == GLFW_KEY_2) return "2";
        if (key == GLFW_KEY_3) return "3";
        if (key == GLFW_KEY_W) return "W";
        if (key == GLFW_KEY_A) return "A";
        if (key == GLFW_KEY_S) return "S";
        if (key == GLFW_KEY_D) return "D";
        if (key == GLFW_KEY_SPACE) return "SPACE";
        return "UNKNOWN(" + key + ")";
    }
    
    private void gameLoop() {
        System.out.println("=== Starting game loop ===");
        System.out.println("This will run until you close the window");
        System.out.println();
        
        int frameCount = 0;
        
        while (running && !glfwWindowShouldClose(window)) {
            frameCount++;
            
            // Poll events - THIS IS CRITICAL
            glfwPollEvents();
            
            // Clear the screen
            glfwMakeContextCurrent(window);
            glClear(GL_COLOR_BUFFER_BIT);
            
            // Draw what we know
            drawTestScreen();
            
            // Show current status
            if (frameCount % 60 == 0) { // Every second
                System.out.println("Frame " + frameCount + " - Last key: " + getKeyName(lastKeyPressed) + 
                                 " - Total keys: " + keyPressCount);
            }
            
            glfwSwapBuffers(window);
            
            // Small delay to prevent overwhelming the system
            try {
                Thread.sleep(16); // ~60 FPS
            } catch (InterruptedException e) {
                break;
            }
        }
        
        System.out.println("🔴 Game loop ended");
    }
    
    private void drawTestScreen() {
        // Draw different things based on what keys were pressed
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(0, WIDTH, HEIGHT, 0, -1, 1);
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Background is already blue from glClearColor
        
        if (keyPressed) {
            // Show we received key input
            glColor3f(1.0f, 1.0f, 1.0f); // White
            
            // Draw a square to indicate key input was received
            glBegin(GL_QUADS);
            glVertex2f(100, 100);
            glVertex2f(200, 100);
            glVertex2f(200, 200);
            glVertex2f(100, 200);
            glEnd();
            
            // Draw text-like indicators
            if (lastKeyPressed == GLFW_KEY_1) {
                // Show triangle
                glBegin(GL_TRIANGLES);
                glColor3f(1.0f, 0.0f, 0.0f);
                glVertex2f(WIDTH/2 - 50, HEIGHT/2 + 50);
                glVertex2f(WIDTH/2 + 50, HEIGHT/2 + 50);
                glVertex2f(WIDTH/2, HEIGHT/2 - 50);
                glEnd();
            } else if (lastKeyPressed == GLFW_KEY_2) {
                // Show squares
                glColor3f(0.0f, 1.0f, 0.0f);
                glBegin(GL_QUADS);
                glVertex2f(300, 200);
                glVertex2f(400, 200);
                glVertex2f(400, 300);
                glVertex2f(300, 300);
                glEnd();
            } else if (lastKeyPressed == GLFW_KEY_3) {
                // Show pattern
                glColor3f(0.0f, 0.0f, 1.0f);
                glBegin(GL_LINE_LOOP);
                float radius = 50.0f;
                for (int i = 0; i < 16; i++) {
                    float angle = (float) (i * 2 * Math.PI / 16);
                    float x = WIDTH/2 + (float) Math.cos(angle) * radius;
                    float y = HEIGHT/2 + (float) Math.sin(angle) * radius;
                    glVertex2f(x, y);
                }
                glEnd();
            }
        }
    }
    
    private void cleanup() {
        System.out.println("Cleaning up...");
        
        if (window != MemoryUtil.NULL) {
            glfwDestroyWindow(window);
        }
        
        glfwTerminate();
        System.out.println("Cleanup complete!");
    }
}