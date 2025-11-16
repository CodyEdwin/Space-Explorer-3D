package com.spacegame;

import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.joml.*;
import java.nio.*;

import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.glfw.GLFW.*;

/**
 * Simple 2D test to verify basic drawing works
 */
public class TestPhase6Simple2D {
    private long window;
    private int width = 1200;
    private int height = 800;
    
    public static void main(String[] args) {
        System.out.println("🚀 Testing Simple 2D Drawing...");
        new TestPhase6Simple2D().run();
    }
    
    public void run() {
        System.out.println("Initializing GLFW...");
        if (!glfwInit()) {
            throw new RuntimeException("Failed to initialize GLFW");
        }
        
        // Create window
        glfwWindowHint(GLFW_SAMPLES, 4);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_COMPAT_PROFILE);
        
        window = glfwCreateWindow(width, height, "Simple 2D Test", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create GLFW window");
        }
        
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        
        createCapabilities();
        System.out.println("OpenGL Version: " + glGetString(GL_VERSION));
        
        System.out.println("Starting render loop with SIMPLE 2D objects...");
        
        long lastTime = System.currentTimeMillis();
        int frameCount = 0;
        
        while (!glfwWindowShouldClose(window)) {
            float time = (float) (System.currentTimeMillis() * 0.001);
            
            // Clear with BRIGHT RED to see if it works
            System.out.println("DEBUG: Clearing to bright RED");
            glClearColor(1.0f, 0.0f, 0.0f, 1.0f); // Bright red background
            glClear(GL_COLOR_BUFFER_BIT);
            System.out.println("DEBUG: Cleared to red");
            
            // Setup 2D orthographic projection (simple 2D)
            glMatrixMode(GL_PROJECTION);
            glLoadIdentity();
            glOrtho(-width/2, width/2, -height/2, height/2, -1, 1);
            
            glMatrixMode(GL_MODELVIEW);
            glLoadIdentity();
            
            System.out.println("DEBUG: About to render simple objects");
            
            // Render a simple green square in the center
            glBegin(GL_QUADS);
            glColor3f(0.0f, 1.0f, 0.0f); // Bright green
            
            // Center square (200x200 pixels)
            glVertex2f(-100, -100);
            glVertex2f(100, -100);
            glVertex2f(100, 100);
            glVertex2f(-100, 100);
            
            glEnd();
            
            System.out.println("DEBUG: Rendered green square");
            
            // Render a yellow triangle on the right
            glBegin(GL_TRIANGLES);
            glColor3f(1.0f, 1.0f, 0.0f); // Bright yellow
            
            // Right side triangle
            glVertex2f(300, -50);
            glVertex2f(400, 50);
            glVertex2f(300, 150);
            
            glEnd();
            
            System.out.println("DEBUG: Rendered yellow triangle");
            
            glfwSwapBuffers(window);
            glfwPollEvents();
            
            frameCount++;
            if (frameCount % 60 == 0) {
                long currentTime = System.currentTimeMillis();
                double fps = 1000.0 * frameCount / (currentTime - lastTime);
                System.out.println("FPS: " + fps);
                frameCount = 0;
                lastTime = currentTime;
            }
            
            // Test ESC key
            if (glfwGetKey(window, GLFW_KEY_ESCAPE) == GLFW_PRESS) {
                System.out.println("ESC pressed - exiting");
                break;
            }
        }
        
        glfwTerminate();
        System.out.println("Test completed!");
    }
}