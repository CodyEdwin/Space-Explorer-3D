package com.spacegame;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.*;

public class TestPhase6Simple {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    
    private long window;
    private boolean running = true;
    
    // Debug tracking
    private int keyPressCount = 0;
    private int visualMode = 0;
    
    public static void main(String[] args) {
        System.out.println("=== SIMPLE VISUAL TEST ===");
        new TestPhase6Simple().run();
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
        System.out.println("🚀 Initializing GLFW...");
        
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
        window = glfwCreateWindow(WIDTH, HEIGHT, "Visual Test - Simple", NULL, NULL);
        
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
        System.out.println("=== VISUAL TEST READY ===");
        System.out.println("This version will show:");
        System.out.println("- Always visible: White triangle");
        System.out.println("- Key 1: Yellow square appears");
        System.out.println("- Key 2: Red square appears");  
        System.out.println("- Key 3: Green square appears");
        System.out.println("- ESC: Quit");
        System.out.println();
        System.out.println("If you see NO shapes, there's a rendering issue.");
        System.out.println("If you see shapes, the graphics system works!");
        System.out.println("=========================");
    }
    
    private void setupInputCallbacks() {
        System.out.println("🎯 Setting up input callbacks...");
        
        glfwSetKeyCallback(window, (window, key, scancode, action, mods) -> {
            if (action == GLFW_PRESS) {
                keyPressCount++;
                System.out.println("🔑 Key pressed: " + key + " (count: " + keyPressCount + ")");
                
                switch (key) {
                    case GLFW_KEY_ESCAPE:
                        System.out.println("ESC - Closing");
                        running = false;
                        break;
                    case GLFW_KEY_1:
                        visualMode = (visualMode == 1) ? 0 : 1;
                        System.out.println("Key 1 - Yellow square: " + (visualMode == 1 ? "ON" : "OFF"));
                        break;
                    case GLFW_KEY_2:
                        visualMode = (visualMode == 2) ? 0 : 2;
                        System.out.println("Key 2 - Red square: " + (visualMode == 2 ? "ON" : "OFF"));
                        break;
                    case GLFW_KEY_3:
                        visualMode = (visualMode == 3) ? 0 : 3;
                        System.out.println("Key 3 - Green square: " + (visualMode == 3 ? "ON" : "OFF"));
                        break;
                }
            }
        });
        
        System.out.println("✓ Input callbacks configured");
    }
    
    private void loop() {
        System.out.println("🎮 Starting render loop...");
        
        int frameCount = 0;
        
        while (running && !glfwWindowShouldClose(window)) {
            frameCount++;
            
            // Poll events
            glfwPollEvents();
            
            // Make context current and clear
            glfwMakeContextCurrent(window);
            glClearColor(0.2f, 0.2f, 0.4f, 1.0f); // Blue background
            glClear(GL_COLOR_BUFFER_BIT);
            
            // Always draw these basic shapes
            drawBasicShapes();
            
            // Draw visual feedback based on key presses
            drawVisualFeedback();
            
            // Status update every 60 frames
            if (frameCount % 60 == 0) {
                System.out.println("Frame " + frameCount + " - Visual mode: " + visualMode);
            }
            
            // Swap buffers
            glfwSwapBuffers(window);
            
            // Small delay
            try {
                Thread.sleep(16); // ~60 FPS
            } catch (InterruptedException e) {
                break;
            }
        }
        
        System.out.println("🔴 Render loop ended after " + frameCount + " frames");
    }
    
    private void drawBasicShapes() {
        // Setup 2D rendering
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(0, WIDTH, HEIGHT, 0, -1, 1);
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Always draw a white triangle (confirm rendering works)
        glColor3f(1.0f, 1.0f, 1.0f); // White
        glBegin(GL_TRIANGLES);
        glVertex2f(400, 100);
        glVertex2f(450, 150);
        glVertex2f(350, 150);
        glEnd();
        
        // Draw text-like labels
        glColor3f(1.0f, 1.0f, 1.0f); // White
        glBegin(GL_LINES);
        // Draw "A" for Always visible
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
    }
    
    private void drawVisualFeedback() {
        // Draw feedback squares based on which keys were pressed
        
        if (visualMode == 1) {
            // Yellow square - Key 1
            glColor3f(1.0f, 1.0f, 0.0f); // Yellow
            glBegin(GL_QUADS);
            glVertex2f(600, 100);
            glVertex2f(700, 100);
            glVertex2f(700, 200);
            glVertex2f(600, 200);
            glEnd();
        }
        
        if (visualMode == 2) {
            // Red square - Key 2  
            glColor3f(1.0f, 0.0f, 0.0f); // Red
            glBegin(GL_QUADS);
            glVertex2f(600, 250);
            glVertex2f(700, 250);
            glVertex2f(700, 350);
            glVertex2f(600, 350);
            glEnd();
        }
        
        if (visualMode == 3) {
            // Green square - Key 3
            glColor3f(0.0f, 1.0f, 0.0f); // Green
            glBegin(GL_QUADS);
            glVertex2f(600, 400);
            glVertex2f(700, 400);
            glVertex2f(700, 500);
            glVertex2f(600, 500);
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