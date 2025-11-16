package com.spacegame;

import com.spacegame.graphics.StarfieldRenderer2D;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;

import static org.lwjgl.opengl.GL11.*;

public class StarfieldTest {
    private long window;
    private StarfieldRenderer2D starfield;
    private GLFWKeyCallback keyCallback;
    private int frameCount = 0;
    
    public void run() {
        System.out.println("=== STARFIELD TEST ===");
        System.out.println("This test should display a starfield with different colored stars");
        System.out.println("Press ESC to exit");
        System.out.println("");
        
        init();
        loop();
        cleanup();
    }

    private void init() {
        System.out.println("Initializing starfield test...");
        
        // Initialize GLFW
        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        // Configure GLFW
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
        
        String currentOS = getCurrentOS();
        if (currentOS.equals("macosx")) {
            GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE);
        }

        // Create window
        window = GLFW.glfwCreateWindow(800, 600, "Starfield Test - 2D Graphics", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create window");
        }

        // Make the window's context current
        GLFW.glfwMakeContextCurrent(window);
        
        // Set key callback
        keyCallback = new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_RELEASE) {
                    GLFW.glfwSetWindowShouldClose(window, true);
                }
                if (action == GLFW.GLFW_RELEASE) {
                    System.out.println("Key pressed: " + key);
                }
            }
        };
        GLFW.glfwSetKeyCallback(window, keyCallback);

        // Create OpenGL context
        GL.createCapabilities();
        
        // Check OpenGL version
        GLCapabilities caps = GL.getCapabilities();
        System.out.println("OpenGL version: " + glGetString(GL_VERSION));
        System.out.println("OpenGL vendor: " + glGetString(GL_VENDOR));
        System.out.println("OpenGL renderer: " + glGetString(GL_RENDERER));
        
        // Initialize starfield
        starfield = new StarfieldRenderer2D(500); // 500 stars
        starfield.initialize();
        
        System.out.println("Starfield initialized successfully");
    }

    private void loop() {
        System.out.println("Starting starfield render loop");
        
        while (!GLFW.glfwWindowShouldClose(window)) {
            frameCount++;
            
            // Process events
            GLFW.glfwPollEvents();

            // Render starfield
            starfield.render(0.0f, 0.0f, 0.05f, 1.0f); // Deep space blue background

            // Swap front and back buffers
            GLFW.glfwSwapBuffers(window);
            
            // Print progress every 60 frames (once per second)
            if (frameCount % 60 == 0) {
                System.out.println("Rendering starfield... Frame: " + frameCount);
            }
        }
        
        System.out.println("Render loop ended after " + frameCount + " frames");
    }

    private void cleanup() {
        System.out.println("Cleaning up resources...");
        
        // Delete starfield resources
        if (starfield != null) {
            starfield.cleanup();
        }

        // Delete callbacks
        if (keyCallback != null) {
            keyCallback.free();
        }

        // Terminate GLFW
        GLFW.glfwTerminate();
        System.out.println("Cleanup complete");
    }

    private String getCurrentOS() {
        String osName = System.getProperty("os.name").toLowerCase();
        if (osName.contains("mac") || osName.contains("darwin")) {
            return "macosx";
        } else if (osName.contains("win")) {
            return "windows";
        } else {
            return "linux";
        }
    }

    public static void main(String[] args) {
        try {
            new StarfieldTest().run();
        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}