package com.spacegame;

import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;

import java.nio.*;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.system.MemoryUtil.*;

/**
 * Diagnostic version to test basic rendering and input
 */
public class TestPhase6Diagnostic {
    
    private long window;
    private int width = 1200;
    private int height = 800;
    
    // Input state tracking
    private boolean wPressed = false;
    private boolean aPressed = false;
    private boolean sPressed = false;
    private boolean dPressed = false;
    private boolean cPressed = false;
    
    // Visual feedback
    private float shipX = 0.0f;
    private float shipZ = -5.0f;
    private int frameCount = 0;
    private long lastTime = System.currentTimeMillis();
    
    public static void main(String[] args) {
        new TestPhase6Diagnostic().run();
    }
    
    public void run() {
        System.out.println("=== PHASE 6 DIAGNOSTIC TEST ===");
        System.out.println("Testing basic rendering and input...\n");
        
        init();
        loop();
        
        cleanup();
    }
    
    private void init() {
        System.out.println("1. Initializing GLFW...");
        
        // Initialize GLFW
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        
        // Configure GLFW
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        
        // Create window
        window = glfwCreateWindow(width, height, "Phase 6 Diagnostic", NULL, NULL);
        if (window == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }
        
        System.out.println("2. Window created successfully: " + width + "x" + height);
        
        // Make the OpenGL context current
        glfwMakeContextCurrent(window);
        
        // Enable v-sync
        glfwSwapInterval(1);
        
        // Make the window visible
        glfwShowWindow(window);
        
        System.out.println("3. Creating OpenGL context...");
        
        // This line is critical for LWJGL's interop with OpenGL
        // More info: http://lazyfoo.net/tutorials/OpenGL/01_hello_opengl/glfw03.php
        GL.createCapabilities();
        
        // Set the clear color to BLACK (not blue)
        glClearColor(0.0f, 0.0f, 0.0f, 0.0f); // Black background
        
        // Enable depth testing
        glEnable(GL_DEPTH_TEST);
        
        // Set up key callback
        glfwSetKeyCallback(window, new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (action == GLFW_PRESS) {
                    handleKeyPress(key);
                } else if (action == GLFW_RELEASE) {
                    handleKeyRelease(key);
                }
            }
        });
        
        System.out.println("4. OpenGL Version: " + glGetString(GL_VERSION));
        System.out.println("5. OpenGL Vendor: " + glGetString(GL_VENDOR));
        System.out.println("6. OpenGL Renderer: " + glGetString(GL_RENDERER));
        System.out.println("\n=== INITIALIZATION COMPLETE ===");
        System.out.println("\nControls:");
        System.out.println("  W/A/S/D: Move ship");
        System.out.println("  C: Toggle camera mode");
        System.out.println("  1/2/3: Toggle visual modes");
        System.out.println("  ESC: Quit");
        System.out.println("  UP/DOWN arrows: Change ship X position");
        System.out.println("  LEFT/RIGHT arrows: Change ship Z position");
        System.out.println("\nExpected: You should see a black screen with a white rotating cube");
        System.out.println("========================================\n");
    }
    
    private void handleKeyPress(int key) {
        System.out.println("KEY PRESSED: " + getKeyName(key));
        
        switch (key) {
            case GLFW_KEY_W:
                wPressed = true;
                break;
            case GLFW_KEY_A:
                aPressed = true;
                break;
            case GLFW_KEY_S:
                sPressed = true;
                break;
            case GLFW_KEY_D:
                dPressed = true;
                break;
            case GLFW_KEY_C:
                cPressed = true;
                break;
            case GLFW_KEY_ESCAPE:
                glfwSetWindowShouldClose(window, true);
                break;
            case GLFW_KEY_1:
                System.out.println("*** MODE 1 TOGGLED ***");
                break;
            case GLFW_KEY_2:
                System.out.println("*** MODE 2 TOGGLED ***");
                break;
            case GLFW_KEY_3:
                System.out.println("*** MODE 3 TOGGLED ***");
                break;
            case GLFW_KEY_UP:
                shipX += 0.5f;
                System.out.println("Ship moved RIGHT. Position: X=" + shipX + ", Z=" + shipZ);
                break;
            case GLFW_KEY_DOWN:
                shipX -= 0.5f;
                System.out.println("Ship moved LEFT. Position: X=" + shipX + ", Z=" + shipZ);
                break;
            case GLFW_KEY_RIGHT:
                shipZ += 0.5f;
                System.out.println("Ship moved FORWARD. Position: X=" + shipX + ", Z=" + shipZ);
                break;
            case GLFW_KEY_LEFT:
                shipZ -= 0.5f;
                System.out.println("Ship moved BACKWARD. Position: X=" + shipX + ", Z=" + shipZ);
                break;
        }
    }
    
    private void handleKeyRelease(int key) {
        switch (key) {
            case GLFW_KEY_W:
                wPressed = false;
                break;
            case GLFW_KEY_A:
                aPressed = false;
                break;
            case GLFW_KEY_S:
                sPressed = false;
                break;
            case GLFW_KEY_D:
                dPressed = false;
                break;
            case GLFW_KEY_C:
                cPressed = false;
                break;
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
            case GLFW_KEY_UP: return "UP";
            case GLFW_KEY_DOWN: return "DOWN";
            case GLFW_KEY_LEFT: return "LEFT";
            case GLFW_KEY_RIGHT: return "RIGHT";
            default: return "UNKNOWN(" + key + ")";
        }
    }
    
    private void loop() {
        System.out.println("Starting main loop...\n");
        
        while (!glfwWindowShouldClose(window)) {
            // Check frame timing
            long currentTime = System.currentTimeMillis();
            frameCount++;
            if (currentTime - lastTime >= 1000) {
                System.out.println("FPS: " + frameCount + " | Ship Position: X=" + shipX + ", Z=" + shipZ);
                frameCount = 0;
                lastTime = currentTime;
            }
            
            // Poll for window events
            glfwPollEvents();
            
            // Update ship position based on input
            update();
            
            // Render
            render();
            
            // Swap the buffers
            glfwSwapBuffers(window);
        }
        
        System.out.println("\nMain loop ended.");
    }
    
    private void update() {
        float moveSpeed = 0.1f;
        
        if (wPressed) {
            shipZ += moveSpeed;
            System.out.println("W pressed - moving forward. Position: X=" + shipX + ", Z=" + shipZ);
        }
        if (sPressed) {
            shipZ -= moveSpeed;
            System.out.println("S pressed - moving backward. Position: X=" + shipX + ", Z=" + shipZ);
        }
        if (aPressed) {
            shipX -= moveSpeed;
            System.out.println("A pressed - moving left. Position: X=" + shipX + ", Z=" + shipZ);
        }
        if (dPressed) {
            shipX += moveSpeed;
            System.out.println("D pressed - moving right. Position: X=" + shipX + ", Z=" + shipZ);
        }
    }
    
    private void render() {
        // Clear the framebuffer
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        // Set up projection matrix
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        float aspectRatio = (float) width / (float) height;
        float fov = 45.0f;
        float near = 0.1f;
        float far = 100.0f;
        float f = 1.0f / (float) Math.tan((fov * Math.PI / 180.0f) / 2.0f);
        float[] perspective = new float[] {
            f / aspectRatio, 0, 0, 0,
            0, f, 0, 0,
            0, 0, (far + near) / (near - far), (2 * far * near) / (near - far),
            0, 0, -1, 0
        };
        glLoadMatrixf(perspective);
        
        // Set up modelview matrix
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Move camera back
        glTranslatef(0.0f, 0.0f, -10.0f);
        
        // Rotate based on time
        float rotation = (float) (System.currentTimeMillis() % 10000) / 10000.0f * 360.0f;
        glRotatef(rotation, 1.0f, 1.0f, 0.0f);
        
        // Render a simple rotating cube
        renderSimpleCube();
    }
    
    private void renderSimpleCube() {
        // Set color to WHITE
        glColor3f(1.0f, 1.0f, 1.0f);
        
        // Draw cube using immediate mode
        glBegin(GL_QUADS);
        
        // Front face
        glVertex3f(-1.0f, -1.0f, 1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f);
        
        // Back face
        glVertex3f(-1.0f, -1.0f, -1.0f);
        glVertex3f(-1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, -1.0f);
        
        // Top face
        glVertex3f(-1.0f, 1.0f, -1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f);
        
        // Bottom face
        glVertex3f(-1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f);
        glVertex3f(-1.0f, -1.0f, 1.0f);
        
        // Right face
        glVertex3f(1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f);
        
        // Left face
        glVertex3f(-1.0f, -1.0f, -1.0f);
        glVertex3f(-1.0f, -1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, -1.0f);
        
        glEnd();
    }
    
    private void cleanup() {
        System.out.println("\nCleaning up...");
        
        // Free the window callbacks and destroy the window
        glfwFreeCallbacks(window);
        glfwDestroyWindow(window);
        
        // Terminate GLFW and free the error callback
        glfwTerminate();
        glfwSetErrorCallback(null).free();
        
        System.out.println("Cleanup complete.");
    }
}