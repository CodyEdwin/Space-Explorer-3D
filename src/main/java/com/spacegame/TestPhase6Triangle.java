package com.spacegame;

import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;

/**
 * Minimal diagnostic - draw a full-screen triangle to test basic rendering.
 * If this doesn't work, there's a fundamental OpenGL issue.
 */
public class TestPhase6Triangle {
    
    private long window;
    private int width = 1200;
    private int height = 800;
    
    private GLFWKeyCallback keyCallback;
    
    public static void main(String[] args) {
        new TestPhase6Triangle().run();
    }
    
    public void run() {
        System.out.println("=== MINIMAL TRIANGLE DIAGNOSTIC ===");
        System.out.println("Testing if basic OpenGL drawing works...\n");
        
        init();
        loop();
        cleanup();
    }
    
    private void init() {
        System.out.println("1. Initializing GLFW...");
        
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        
        // Minimal configuration
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_COMPAT_PROFILE);
        
        // Create window
        window = glfwCreateWindow(width, height, "Triangle Test", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create GLFW window");
        }
        
        System.out.println("2. Window created");
        
        // Make context current
        glfwMakeContextCurrent(window);
        GL.createCapabilities();
        
        System.out.println("3. OpenGL initialized");
        System.out.println("   Version: " + glGetString(GL_VERSION));
        
        // Basic OpenGL setup
        glViewport(0, 0, width, height);
        glDisable(GL_DEPTH_TEST); // Disable depth test to ensure visibility
        glDisable(GL_CULL_FACE); // Disable face culling
        
        // Set clear color to GRAY
        glClearColor(0.5f, 0.5f, 0.5f, 1.0f);
        
        System.out.println("4. OpenGL configured");
        System.out.println("   Clear color: GRAY");
        System.out.println("   Depth test: DISABLED");
        System.out.println("   Face culling: DISABLED");
        
        // Set up input
        keyCallback = new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (action == GLFW_PRESS && key == GLFW_KEY_ESCAPE) {
                    glfwSetWindowShouldClose(window, true);
                } else if (action == GLFW_PRESS) {
                    System.out.println("Key pressed: " + key);
                }
            }
        };
        
        glfwSetKeyCallback(window, keyCallback);
        
        System.out.println("\n=== INITIALIZATION COMPLETE ===");
        System.out.println("\nEXPECTED RESULT:");
        System.out.println("- You should see a GRAY screen");
        System.out.println("- A LARGE BRIGHT YELLOW triangle filling most of the screen");
        System.out.println("- Triangle should rotate slowly");
        System.out.println("- ESC to quit");
        System.out.println("\nIf you see NO triangle, the problem is in basic OpenGL drawing.");
        System.out.println("========================================\n");
    }
    
    private void loop() {
        System.out.println("Starting main loop...\n");
        
        long lastTime = System.currentTimeMillis();
        int frameCount = 0;
        
        while (!glfwWindowShouldClose(window)) {
            long currentTime = System.currentTimeMillis();
            frameCount++;
            
            // Print FPS every 2 seconds
            if (currentTime - lastTime >= 2000) {
                System.out.println("FPS: " + (frameCount * 1000 / (currentTime - lastTime)));
                frameCount = 0;
                lastTime = currentTime;
            }
            
            glfwPollEvents();
            render();
            glfwSwapBuffers(window);
        }
        
        System.out.println("\nMain loop ended.");
    }
    
    private void render() {
        // Clear to GRAY
        glClear(GL_COLOR_BUFFER_BIT);
        
        // Reset matrices
        glLoadIdentity();
        
        // Set up simple 2D orthographic projection (no perspective)
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        // 2D coordinates: left, right, bottom, top, near, far
        glOrtho(-1, 1, -1, 1, -1, 1);
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Rotate based on time
        float rotation = (float) (System.currentTimeMillis() % 10000) / 10000.0f * 360.0f;
        glRotatef(rotation * 0.5f, 0, 0, 1);
        
        // Draw a LARGE, BRIGHT triangle
        glBegin(GL_TRIANGLES);
        
        // Very large triangle coordinates to ensure visibility
        glColor3f(1.0f, 1.0f, 0.0f); // Bright yellow
        
        glVertex2f(-0.8f, -0.8f);  // Bottom left
        glVertex2f(0.8f, -0.8f);   // Bottom right  
        glVertex2f(0.0f, 0.8f);    // Top center
        
        glEnd();
        
        // Draw additional simple shapes for debugging
        
        // Draw a small red square in corner
        glPushMatrix();
        glTranslatef(-0.9f, 0.9f, 0.0f);
        glScalef(0.1f, 0.1f, 1.0f);
        glColor3f(1.0f, 0.0f, 0.0f); // Red
        glBegin(GL_QUADS);
        glVertex2f(-1.0f, -1.0f);
        glVertex2f(1.0f, -1.0f);
        glVertex2f(1.0f, 1.0f);
        glVertex2f(-1.0f, 1.0f);
        glEnd();
        glPopMatrix();
        
        // Draw a blue circle-like shape
        glPushMatrix();
        glTranslatef(0.9f, -0.9f, 0.0f);
        glColor3f(0.0f, 0.0f, 1.0f); // Blue
        glBegin(GL_TRIANGLE_FAN);
        glVertex2f(0.0f, 0.0f);
        int segments = 20;
        for (int i = 0; i <= segments; i++) {
            float angle = (float) (i * Math.PI * 2 / segments);
            glVertex2f((float) Math.cos(angle) * 0.15f, (float) Math.sin(angle) * 0.15f);
        }
        glEnd();
        glPopMatrix();
    }
    
    private void cleanup() {
        System.out.println("\nCleaning up...");
        
        glfwFreeCallbacks(window);
        glfwDestroyWindow(window);
        glfwTerminate();
        if (keyCallback != null) keyCallback.free();
    }
}