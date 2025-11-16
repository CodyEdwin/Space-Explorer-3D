package com.spacegame;

import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

/**
 * Minimal OpenGL test to isolate crash issues
 */
public class MinimalGLTest {
    
    public static void main(String[] args) {
        System.out.println("=== Minimal OpenGL Test ===");
        
        try {
            MinimalGLTest test = new MinimalGLTest();
            test.run();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void run() throws Exception {
        System.out.println("1. Initializing GLFW...");
        
        // Initialize GLFW
        if (!glfwInit()) {
            throw new RuntimeException("Failed to initialize GLFW");
        }
        
        System.out.println("2. Creating window...");
        
        // Create window with minimal hints
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE); // Hidden initially
        long window = glfwCreateWindow(800, 600, "Minimal GL Test", MemoryUtil.NULL, MemoryUtil.NULL);
        
        if (window == MemoryUtil.NULL) {
            throw new RuntimeException("Failed to create window");
        }
        
        System.out.println("3. Making context current...");
        
        // Make context current
        glfwMakeContextCurrent(window);
        
        System.out.println("4. Creating OpenGL capabilities...");
        
        // Create OpenGL capabilities
        GL.createCapabilities();
        
        System.out.println("5. OpenGL version: " + glGetString(GL_VERSION));
        
        System.out.println("6. Testing basic OpenGL...");
        
        // Test basic OpenGL
        glClearColor(0.0f, 0.0f, 0.5f, 1.0f); // Blue background
        glClear(GL_COLOR_BUFFER_BIT);
        
        System.out.println("7. Opening window...");
        
        // Show window
        glfwShowWindow(window);
        glfwSwapBuffers(window);
        
        System.out.println("8. Running main loop...");
        
        // Run for 5 seconds
        double startTime = glfwGetTime();
        while (glfwGetTime() - startTime < 5.0) {
            glfwPollEvents();
            glClear(GL_COLOR_BUFFER_BIT);
            glfwSwapBuffers(window);
            
            // Sleep a bit
            Thread.sleep(16);
        }
        
        System.out.println("9. Cleanup...");
        
        // Cleanup
        glfwDestroyWindow(window);
        glfwTerminate();
        
        System.out.println("10. Success!");
    }
}