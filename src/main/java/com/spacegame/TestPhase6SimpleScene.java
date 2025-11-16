package com.spacegame;

import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;

/**
 * Simple diagnostic to test basic 3D rendering content.
 * This tests if simple 3D geometry can be seen.
 */
public class TestPhase6SimpleScene {
    
    private long window;
    private int width = 1200;
    private int height = 800;
    
    // Simple objects
    private float cubeRotation = 0.0f;
    private float shipX = 0.0f;
    private float shipZ = -5.0f;
    
    // Input states
    private boolean wPressed = false, aPressed = false, sPressed = false, dPressed = false;
    
    // Key callback
    private GLFWKeyCallback keyCallback;
    
    public static void main(String[] args) {
        new TestPhase6SimpleScene().run();
    }
    
    public void run() {
        System.out.println("=== SIMPLE 3D SCENE DIAGNOSTIC ===");
        System.out.println("Testing if basic 3D content can be seen...\n");
        
        init();
        loop();
        cleanup();
    }
    
    private void init() {
        System.out.println("1. Initializing GLFW...");
        
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        
        // Configure GLFW - Compatibility Profile for legacy functions
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_COMPAT_PROFILE);
        
        // Create window
        window = glfwCreateWindow(width, height, "Simple 3D Scene Test", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create GLFW window");
        }
        
        System.out.println("2. Window created successfully");
        
        // Make OpenGL context current
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        
        // Create OpenGL capabilities
        GL.createCapabilities();
        
        System.out.println("3. Creating OpenGL context...");
        System.out.println("4. OpenGL Version: " + glGetString(GL_VERSION));
        System.out.println("5. OpenGL Renderer: " + glGetString(GL_RENDERER));
        System.out.println("6. OpenGL Vendor: " + glGetString(GL_VENDOR));
        
        // Configure OpenGL
        glViewport(0, 0, width, height);
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
        glDisable(GL_CULL_FACE); // Disable culling for visibility
        
        // Set clear color to DARK GRAY (not black) to see if clearing works
        glClearColor(0.2f, 0.2f, 0.2f, 1.0f);
        
        System.out.println("7. OpenGL features configured:");
        System.out.println("   - Depth test: ENABLED");
        System.out.println("   - Face culling: DISABLED");
        System.out.println("   - Clear color: DARK GRAY");
        
        // Set up input callback
        keyCallback = new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (action == GLFW_PRESS) {
                    handleKeyPress(key);
                } else if (action == GLFW_RELEASE) {
                    handleKeyRelease(key);
                }
            }
        };
        
        glfwSetKeyCallback(window, keyCallback);
        
        System.out.println("\n=== INITIALIZATION COMPLETE ===");
        System.out.println("\nTest Description:");
        System.out.println("- You should see a DARK GRAY screen");
        System.out.println("- Rotating blue spaceship should be visible");
        System.out.println("- Small red cube should be visible to the side");
        System.out.println("- Input should work (WASD movement)");
        System.out.println("\nIf you still see BLACK screen, the problem is deeper than we thought.");
        System.out.println("========================================\n");
    }
    
    private void handleKeyPress(int key) {
        System.out.println("KEY PRESSED: " + getKeyName(key));
        
        switch (key) {
            case GLFW_KEY_W: wPressed = true; break;
            case GLFW_KEY_A: aPressed = true; break;
            case GLFW_KEY_S: sPressed = true; break;
            case GLFW_KEY_D: dPressed = true; break;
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
            case GLFW_KEY_ESCAPE: return "ESC";
            default: return "UNKNOWN(" + key + ")";
        }
    }
    
    private void loop() {
        System.out.println("Starting main loop...\n");
        
        while (!glfwWindowShouldClose(window)) {
            // Poll events
            glfwPollEvents();
            
            // Update
            update();
            
            // Render
            render();
            
            // Swap buffers
            glfwSwapBuffers(window);
        }
        
        System.out.println("\nMain loop ended.");
    }
    
    private void update() {
        float moveSpeed = 0.1f;
        
        // Update cube rotation
        cubeRotation += 0.01f;
        
        // Update ship position
        if (wPressed) shipZ += moveSpeed;
        if (sPressed) shipZ -= moveSpeed;
        if (aPressed) shipX -= moveSpeed;
        if (dPressed) shipX += moveSpeed;
        
        // Log movement occasionally
        if (Math.random() < 0.01) {
            System.out.println("Ship Position: X=" + shipX + ", Z=" + shipZ);
        }
    }
    
    private void render() {
        // Clear framebuffer - should show DARK GRAY
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        // Reset modelview matrix
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Set up simple perspective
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
        
        // Back to modelview for rendering
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Render simple objects with bright, visible colors
        
        // 1. Draw simple spaceship (blue pyramid)
        renderSimpleSpaceship();
        
        // 2. Draw reference cube (red, smaller, to the side)
        glPushMatrix();
        glTranslatef(2.0f, 0.0f, -3.0f);
        glScalef(0.5f, 0.5f, 0.5f);
        glColor3f(1.0f, 0.0f, 0.0f); // Bright red
        renderSimpleCube();
        glPopMatrix();
        
        // 3. Draw simple ground plane (green)
        renderGroundPlane();
    }
    
    private void renderSimpleSpaceship() {
        // Apply ship transformations
        glTranslatef(shipX, 0.0f, shipZ);
        glRotatef(cubeRotation * 50, 0.0f, 1.0f, 0.0f);
        
        // Make it larger and brighter
        glScalef(2.0f, 1.5f, 3.0f);
        
        // Bright blue color
        glColor3f(0.2f, 0.6f, 1.0f); // Bright blue
        
        // Draw simple pyramid-like spaceship using triangles
        glBegin(GL_TRIANGLES);
        
        // Front face
        glVertex3f(0.0f, 0.5f, 0.0f);     // Top
        glVertex3f(-0.3f, -0.5f, 0.3f);   // Bottom left
        glVertex3f(0.3f, -0.5f, 0.3f);    // Bottom right
        
        // Back face
        glVertex3f(0.0f, 0.5f, 0.0f);     // Top
        glVertex3f(0.3f, -0.5f, -0.3f);   // Bottom right
        glVertex3f(-0.3f, -0.5f, -0.3f);  // Bottom left
        
        // Left face
        glVertex3f(0.0f, 0.5f, 0.0f);     // Top
        glVertex3f(-0.3f, -0.5f, -0.3f);  // Bottom left
        glVertex3f(-0.3f, -0.5f, 0.3f);   // Bottom right
        
        // Right face
        glVertex3f(0.0f, 0.5f, 0.0f);     // Top
        glVertex3f(0.3f, -0.5f, 0.3f);    // Bottom right
        glVertex3f(0.3f, -0.5f, -0.3f);   // Bottom left
        
        glEnd();
        
        // Add a red "thruster" effect at the back
        glPushMatrix();
        glTranslatef(0.0f, -0.2f, -0.4f);
        glScalef(0.3f, 0.3f, 0.3f);
        glColor3f(1.0f, 0.2f, 0.0f); // Red thruster
        glBegin(GL_TRIANGLES);
        glVertex3f(0.0f, 0.0f, 0.0f);
        glVertex3f(-0.5f, 0.0f, -0.5f);
        glVertex3f(0.5f, 0.0f, -0.5f);
        glEnd();
        glPopMatrix();
    }
    
    private void renderSimpleCube() {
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
    
    private void renderGroundPlane() {
        glPushMatrix();
        glTranslatef(0.0f, -2.0f, 0.0f);
        glScalef(10.0f, 0.1f, 10.0f);
        glColor3f(0.0f, 0.8f, 0.0f); // Bright green
        renderSimpleCube();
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