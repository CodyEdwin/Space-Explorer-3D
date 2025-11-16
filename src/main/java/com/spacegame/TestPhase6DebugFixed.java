package com.spacegame;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.*;

public class TestPhase6DebugFixed {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    
    private long window;
    private boolean running = true;
    
    // Debug tracking
    private int keyPressCount = 0;
    private int lastKeyPressed = -1;
    
    // Visual feedback modes - Fixed logic
    private boolean key1Mode = false;
    private boolean key2Mode = false;
    private boolean key3Mode = false;
    
    public static void main(String[] args) {
        System.out.println("=== FIXED DEBUG TEST ===");
        new TestPhase6DebugFixed().run();
    }
    
    public void run() {
        try {
            init();
            loop();
            cleanup();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void init() {
        System.out.println("🚀 Initializing fixed debug test...");
        
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        
        System.out.println("✓ GLFW initialized");
        System.out.println("GLFW Version: " + glfwGetVersionString());
        
        // Configure GLFW
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        
        System.out.println("🪟 Creating window...");
        window = glfwCreateWindow(WIDTH, HEIGHT, "Debug Test - FIXED", NULL, NULL);
        
        if (window == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }
        
        System.out.println("✓ Window created: " + WIDTH + "x" + HEIGHT);
        
        // Make the OpenGL context current
        glfwMakeContextCurrent(window);
        createCapabilities();
        
        System.out.println("✓ OpenGL context created");
        System.out.println("OpenGL Version: " + glGetString(GL_VERSION));
        System.out.println("OpenGL Vendor: " + glGetString(GL_VENDOR));
        
        // Setup input callbacks
        setupInputCallbacks();
        
        // Show the window
        glfwShowWindow(window);
        System.out.println("✓ Window shown");
        
        System.out.println();
        System.out.println("=== FIXED VISUAL FEEDBACK TEST ===");
        System.out.println("This version has FIXED visual feedback:");
        System.out.println("- ALWAYS VISIBLE: White triangle (confirms rendering works)");
        System.out.println("- Key 1: Yellow square (TOGGLE - press multiple times)");
        System.out.println("- Key 2: Red square (TOGGLE - press multiple times)");  
        System.out.println("- Key 3: Blue square (TOGGLE - press multiple times)");
        System.out.println("- W/A/S/D: White squares (TEMPORARY feedback)");
        System.out.println("- ESC: Quit");
        System.out.println();
        System.out.println("If you see the white triangle, rendering works!");
        System.out.println("If you see colored squares when pressing keys, input+rendering works!");
        System.out.println("=========================");
    }
    
    private void setupInputCallbacks() {
        System.out.println("🎯 Setting up input callbacks...");
        
        glfwSetKeyCallback(window, (window, key, scancode, action, mods) -> {
            System.out.println("🔑 KEY EVENT: key=" + key + " action=" + action + " scancode=" + scancode);
            
            if (action == GLFW_PRESS) {
                lastKeyPressed = key;
                keyPressCount++;
                
                System.out.println("✅ KEY PRESSED: " + getKeyName(key) + " (count: " + keyPressCount + ")");
                
                // Handle specific keys with toggle behavior
                if (key == GLFW_KEY_1) {
                    key1Mode = !key1Mode;
                    System.out.println("🔴 Key 1 - Yellow square: " + (key1Mode ? "ON" : "OFF"));
                } else if (key == GLFW_KEY_2) {
                    key2Mode = !key2Mode;
                    System.out.println("🟢 Key 2 - Red square: " + (key2Mode ? "ON" : "OFF"));
                } else if (key == GLFW_KEY_3) {
                    key3Mode = !key3Mode;
                    System.out.println("🔵 Key 3 - Blue square: " + (key3Mode ? "ON" : "OFF"));
                } else if (key == GLFW_KEY_ESCAPE) {
                    System.out.println("🟡 ESC key detected - closing window");
                    running = false;
                } else {
                    // For WASD and other keys, just show temporary feedback
                    System.out.println("⚪ Other key pressed - temporary visual feedback");
                }
            } else if (action == GLFW_RELEASE) {
                System.out.println("🟡 KEY RELEASED: " + getKeyName(key));
            } else if (action == GLFW_REPEAT) {
                System.out.println("🟡 KEY REPEATED: " + getKeyName(key));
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
    
    private void loop() {
        System.out.println("🎮 Starting game loop...");
        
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
                System.out.println("  Mode states: 1=" + key1Mode + " 2=" + key2Mode + " 3=" + key3Mode);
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
        // Setup 2D rendering
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(0, WIDTH, HEIGHT, 0, -1, 1);
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // ALWAYS draw a white triangle (confirm rendering works)
        glColor3f(1.0f, 1.0f, 1.0f); // White
        glBegin(GL_TRIANGLES);
        glVertex2f(WIDTH/2 - 50, HEIGHT/2 - 50);
        glVertex2f(WIDTH/2 + 50, HEIGHT/2 - 50);
        glVertex2f(WIDTH/2, HEIGHT/2 + 50);
        glEnd();
        
        // Draw "ALWAYS" text-like indicator
        glBegin(GL_LINES);
        glVertex2f(50, 50);
        glVertex2f(50, 80);
        glVertex2f(50, 80);
        glVertex2f(70, 80);
        glVertex2f(70, 80);
        glVertex2f(70, 50);
        glVertex2f(70, 50);
        glVertex2f(50, 50);
        glVertex2f(50, 65);
        glVertex2f(70, 65);
        glEnd();
        
        // FIXED VISUAL FEEDBACK - based on toggle modes
        if (key1Mode) {
            // Yellow square for Key 1
            glColor3f(1.0f, 1.0f, 0.0f); // Yellow
            glBegin(GL_QUADS);
            glVertex2f(600, 100);
            glVertex2f(700, 100);
            glVertex2f(700, 200);
            glVertex2f(600, 200);
            glEnd();
        }
        
        if (key2Mode) {
            // Red square for Key 2
            glColor3f(1.0f, 0.0f, 0.0f); // Red
            glBegin(GL_QUADS);
            glVertex2f(600, 250);
            glVertex2f(700, 250);
            glVertex2f(700, 350);
            glVertex2f(600, 350);
            glEnd();
        }
        
        if (key3Mode) {
            // Blue square for Key 3
            glColor3f(0.0f, 0.0f, 1.0f); // Blue
            glBegin(GL_QUADS);
            glVertex2f(600, 400);
            glVertex2f(700, 400);
            glVertex2f(700, 500);
            glVertex2f(600, 500);
            glEnd();
        }
        
        // Temporary feedback for WASD keys
        if (lastKeyPressed == GLFW_KEY_W || lastKeyPressed == GLFW_KEY_A || 
            lastKeyPressed == GLFW_KEY_S || lastKeyPressed == GLFW_KEY_D) {
            glColor3f(1.0f, 1.0f, 1.0f); // White
            glBegin(GL_QUADS);
            glVertex2f(100, 100);
            glVertex2f(200, 100);
            glVertex2f(200, 200);
            glVertex2f(100, 200);
            glEnd();
        }
    }
    
    private void cleanup() {
        System.out.println("🧹 Cleaning up...");
        
        if (window != NULL) {
            glfwDestroyWindow(window);
        }
        
        glfwTerminate();
        System.out.println("✓ Cleanup complete");
    }
}