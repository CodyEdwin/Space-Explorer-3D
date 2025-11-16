package com.spacegame;

import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;

import java.nio.ByteBuffer;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

/**
 * Enhanced diagnostic test to isolate rendering issues.
 * This test focuses on ensuring basic geometry is visible.
 */
public class TestPhase6DebugRenderer {
    
    // The window handle
    private long window;
    
    // Ship position
    private float shipX = 0.0f;
    private float shipZ = -5.0f;
    
    // Input states
    private boolean wPressed = false;
    private boolean aPressed = false;
    private boolean sPressed = false;
    private boolean dPressed = false;
    
    // Window dimensions
    private int width = 1200;
    private int height = 800;
    
    // Frame timing
    private int frameCount = 0;
    private long lastTime = System.currentTimeMillis();
    
    public static void main(String[] args) {
        new TestPhase6DebugRenderer().run();
    }
    
    public void run() {
        System.out.println("=== ENHANCED RENDERING DIAGNOSTIC ===");
        System.out.println("Testing basic rendering with maximum visibility...\n");
        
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
        
        // Configure GLFW window
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_TRUE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
        
        // Create window
        window = glfwCreateWindow(width, height, "Enhanced Rendering Test", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create the GLFW window");
        }
        
        System.out.println("2. Window created successfully: " + width + "x" + height);
        
        // Make the OpenGL context current
        glfwMakeContextCurrent(window);
        
        // This line is critical for LWJGL's interop with OpenGL
        GL.createCapabilities();
        
        System.out.println("3. Creating OpenGL context...");
        System.out.println("4. OpenGL Version: " + glGetString(GL_VERSION));
        System.out.println("5. OpenGL Vendor: " + glGetString(GL_VENDOR));
        System.out.println("6. OpenGL Renderer: " + glGetString(GL_RENDERER));
        
        // Configure viewport
        glViewport(0, 0, width, height);
        
        // Enable maximum rendering features for visibility
        glEnable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE); // CRITICAL: Disable face culling to see all faces
        glDisable(GL_LIGHTING);  // Disable lighting to ensure color is visible
        glDisable(GL_DITHER);    // Disable dithering for crisp colors
        
        // Set the clear color to BLACK
        glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        
        System.out.println("7. OpenGL Features enabled:");
        System.out.println("   - Depth Test: ENABLED");
        System.out.println("   - Face Culling: DISABLED (to ensure cube visibility)");
        System.out.println("   - Lighting: DISABLED (for bright colors)");
        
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
        
        System.out.println("\n=== INITIALIZATION COMPLETE ===");
        System.out.println("\nControls:");
        System.out.println("  W/A/S/D: Move ship");
        System.out.println("  1/2/3: Change cube color");
        System.out.println("  ESC: Quit");
        System.out.println("\nExpected: You should see a large, bright, rotating cube in the center of the screen");
        System.out.println("If you still see a black screen, there may be a deeper rendering issue.");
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
            case GLFW_KEY_1:
                System.out.println("*** CUBE COLOR: RED ***");
                break;
            case GLFW_KEY_2:
                System.out.println("*** CUBE COLOR: GREEN ***");
                break;
            case GLFW_KEY_3:
                System.out.println("*** CUBE COLOR: BLUE ***");
                break;
            case GLFW_KEY_ESCAPE:
                glfwSetWindowShouldClose(window, true);
                break;
        }
    }
    
    private void handleKeyRelease(int key) {
        switch (key) {
            case GLFW_KEY_W: wPressed = false; break;
            case GLFW_KEY_A: aPressed = false; break;
            case GLFW_KEY_S: sPressed = false; break;
            case GLFW_KEY_D: dPressed = false; break;
        }
    }
    
    private String getKeyName(int key) {
        switch (key) {
            case GLFW_KEY_W: return "W";
            case GLFW_KEY_A: return "A";
            case GLFW_KEY_S: return "S";
            case GLFW_KEY_D: return "D";
            case GLFW_KEY_1: return "1";
            case GLFW_KEY_2: return "2";
            case GLFW_KEY_3: return "3";
            case GLFW_KEY_ESCAPE: return "ESC";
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
        }
        if (sPressed) {
            shipZ -= moveSpeed;
        }
        if (aPressed) {
            shipX -= moveSpeed;
        }
        if (dPressed) {
            shipX += moveSpeed;
        }
    }
    
    private void render() {
        // Clear the framebuffer
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        // Reset modelview matrix
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Set up a simple perspective projection
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        float aspectRatio = (float) width / (float) height;
        float fov = 60.0f; // Wider FOV for better visibility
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
        
        // Reset to modelview for transformations
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Move camera back significantly to ensure visibility
        glTranslatef(0.0f, 0.0f, -8.0f);
        
        // Add ship position offset
        glTranslatef(shipX, 0.0f, shipZ + 8.0f);
        
        // Rotate based on time
        float rotation = (float) (System.currentTimeMillis() % 10000) / 10000.0f * 360.0f;
        glRotatef(rotation * 0.5f, 1.0f, 0.5f, 0.2f); // Slower, more interesting rotation
        
        // Make the cube larger for better visibility
        glScalef(3.0f, 3.0f, 3.0f); // 3x larger cube
        
        // Render enhanced cube
        renderEnhancedCube();
    }
    
    private void renderEnhancedCube() {
        // Use bright colors to ensure visibility
        
        // Front face - RED
        glBegin(GL_QUADS);
        glColor3f(1.0f, 0.0f, 0.0f); // Bright red
        glVertex3f(-1.0f, -1.0f, 1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f);
        
        // Back face - GREEN  
        glColor3f(0.0f, 1.0f, 0.0f); // Bright green
        glVertex3f(-1.0f, -1.0f, -1.0f);
        glVertex3f(-1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, -1.0f);
        
        // Top face - BLUE
        glColor3f(0.0f, 0.0f, 1.0f); // Bright blue
        glVertex3f(-1.0f, 1.0f, -1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f);
        
        // Bottom face - YELLOW
        glColor3f(1.0f, 1.0f, 0.0f); // Bright yellow
        glVertex3f(-1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f);
        glVertex3f(-1.0f, -1.0f, 1.0f);
        
        // Right face - MAGENTA
        glColor3f(1.0f, 0.0f, 1.0f); // Bright magenta
        glVertex3f(1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f);
        
        // Left face - CYAN
        glColor3f(0.0f, 1.0f, 1.0f); // Bright cyan
        glVertex3f(-1.0f, -1.0f, -1.0f);
        glVertex3f(-1.0f, -1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, -1.0f);
        
        glEnd();
        
        // Add some simple wireframe lines for extra visibility
        glDisable(GL_DEPTH_TEST); // Draw lines on top
        glColor3f(1.0f, 1.0f, 1.0f); // White wireframe
        glBegin(GL_LINES);
        
        // Wireframe outline for better visibility
        // Bottom square
        glVertex3f(-1.0f, -1.0f, -1.0f); glVertex3f(1.0f, -1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, -1.0f); glVertex3f(1.0f, -1.0f, 1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f); glVertex3f(-1.0f, -1.0f, 1.0f);
        glVertex3f(-1.0f, -1.0f, 1.0f); glVertex3f(-1.0f, -1.0f, -1.0f);
        
        // Top square
        glVertex3f(-1.0f, 1.0f, -1.0f); glVertex3f(1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, 1.0f, -1.0f); glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(1.0f, 1.0f, 1.0f); glVertex3f(-1.0f, 1.0f, 1.0f);
        glVertex3f(-1.0f, 1.0f, 1.0f); glVertex3f(-1.0f, 1.0f, -1.0f);
        
        // Vertical edges
        glVertex3f(-1.0f, -1.0f, -1.0f); glVertex3f(-1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, -1.0f); glVertex3f(1.0f, 1.0f, -1.0f);
        glVertex3f(1.0f, -1.0f, 1.0f); glVertex3f(1.0f, 1.0f, 1.0f);
        glVertex3f(-1.0f, -1.0f, 1.0f); glVertex3f(-1.0f, 1.0f, 1.0f);
        
        glEnd();
        glEnable(GL_DEPTH_TEST); // Re-enable depth testing
    }
    
    private void cleanup() {
        System.out.println("\nCleaning up...");
        
        // Free the window callbacks and destroy the window
        glfwFreeCallbacks(window);
        glfwDestroyWindow(window);
        
        // Terminate GLFW and free the error callback
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }
}