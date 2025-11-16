package com.spacegame;

import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL.*;
import static org.lwjgl.opengl.GL11.*;

/**
 * Step-by-step 3D diagnostic - testing progressive 3D complexity.
 * 1. 2D triangle (should work)
 * 2. 3D triangle with perspective (test perspective matrix)
 * 3. Simple 3D cube (test depth testing)
 */
public class TestPhase6Progressive3D {
    
    private long window;
    private int width = 1200;
    private int height = 800;
    
    // Object positions
    private float angle = 0.0f;
    private float posX = 0.0f, posZ = -5.0f;
    
    // Input
    private boolean wPressed = false, aPressed = false, sPressed = false, dPressed = false;
    
    private GLFWKeyCallback keyCallback;
    
    public static void main(String[] args) {
        new TestPhase6Progressive3D().run();
    }
    
    public void run() {
        System.out.println("=== PROGRESSIVE 3D DIAGNOSTIC ===");
        System.out.println("Testing 3D complexity step by step...\n");
        
        init();
        loop();
        cleanup();
    }
    
    private void init() {
        System.out.println("1. Initializing GLFW...");
        
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_COMPAT_PROFILE);
        
        window = glfwCreateWindow(width, height, "Progressive 3D Test", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create GLFW window");
        }
        
        glfwMakeContextCurrent(window);
        GL.createCapabilities();
        
        System.out.println("2. OpenGL initialized: " + glGetString(GL_VERSION));
        
        glViewport(0, 0, width, height);
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
        glDisable(GL_CULL_FACE);
        
        // Clear to dark gray so we can see if anything is drawn
        glClearColor(0.3f, 0.3f, 0.3f, 1.0f);
        
        keyCallback = new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (action == GLFW_PRESS) {
                    System.out.println("Key: " + getKeyName(key));
                    switch (key) {
                        case GLFW_KEY_W: wPressed = true; break;
                        case GLFW_KEY_A: aPressed = true; break;
                        case GLFW_KEY_S: sPressed = true; break;
                        case GLFW_KEY_D: dPressed = true; break;
                        case GLFW_KEY_ESCAPE:
                            glfwSetWindowShouldClose(window, true);
                            break;
                        case GLFW_KEY_1:
                            System.out.println("=== MODE 1: 2D TRIANGLE ===");
                            break;
                        case GLFW_KEY_2:
                            System.out.println("=== MODE 2: 3D TRIANGLE (Perspective) ===");
                            break;
                        case GLFW_KEY_3:
                            System.out.println("=== MODE 3: 3D CUBE ===");
                            break;
                    }
                } else if (action == GLFW_RELEASE) {
                    switch (key) {
                        case GLFW_KEY_W: wPressed = false; break;
                        case GLFW_KEY_A: aPressed = false; break;
                        case GLFW_KEY_S: sPressed = false; break;
                        case GLFW_KEY_D: dPressed = false; break;
                    }
                }
            }
        };
        
        glfwSetKeyCallback(window, keyCallback);
        
        System.out.println("\n=== INITIALIZATION COMPLETE ===");
        System.out.println("\nProgressive Test:");
        System.out.println("You should see THREE different tests in sequence:");
        System.out.println("1. BRIGHT YELLOW triangle (2D)");
        System.out.println("2. BRIGHT RED triangle that rotates (3D with perspective)");
        System.out.println("3. BRIGHT GREEN cube that rotates (3D depth test)");
        System.out.println("\nKeys: 1/2/3 to jump to specific test, WASD to move, ESC to quit");
        System.out.println("========================================\n");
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
        
        long startTime = System.currentTimeMillis();
        int frameCount = 0;
        
        while (!glfwWindowShouldClose(window)) {
            long currentTime = System.currentTimeMillis();
            frameCount++;
            
            if (currentTime - startTime >= 1000) {
                System.out.println("FPS: " + frameCount);
                frameCount = 0;
                startTime = currentTime;
            }
            
            glfwPollEvents();
            
            update();
            render();
            
            glfwSwapBuffers(window);
        }
        
        System.out.println("\nMain loop ended.");
    }
    
    private void update() {
        float moveSpeed = 0.1f;
        
        if (wPressed) posZ += moveSpeed;
        if (sPressed) posZ -= moveSpeed;
        if (aPressed) posX -= moveSpeed;
        if (dPressed) posX += moveSpeed;
        
        angle += 0.02f;
    }
    
    private void render() {
        // Clear framebuffer
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        
        // TEST 1: 2D Triangle (always visible)
        renderTest1_2DTriangle();
        
        // TEST 2: 3D Triangle with perspective (left side)
        renderTest2_3DTriangle();
        
        // TEST 3: 3D Cube with depth (right side)
        renderTest3_3DCube();
        
        // Display test descriptions
        renderTestLabels();
    }
    
    private void renderTest1_2DTriangle() {
        // 2D triangle - should always be visible
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(-1, 1, -1, 1, -1, 1); // 2D orthographic
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Move to left side
        glTranslatef(-0.7f, 0.0f, 0.0f);
        
        // Bright yellow triangle
        glColor3f(1.0f, 1.0f, 0.0f);
        glBegin(GL_TRIANGLES);
        glVertex2f(-0.2f, -0.2f);
        glVertex2f(0.2f, -0.2f);
        glVertex2f(0.0f, 0.3f);
        glEnd();
    }
    
    private void renderTest2_3DTriangle() {
        // 3D triangle with perspective
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        
        // Set up perspective
        float aspectRatio = (float) width / height;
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
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Move to center and back
        glTranslatef(posX, 0.0f, posZ);
        glRotatef((float) (angle * 57.2958), 0, 1, 0); // Convert to degrees
        
        // Bright red 3D triangle
        glColor3f(1.0f, 0.0f, 0.0f);
        glBegin(GL_TRIANGLES);
        glVertex3f(-0.5f, -0.5f, 0.0f);
        glVertex3f(0.5f, -0.5f, 0.0f);
        glVertex3f(0.0f, 0.5f, 0.0f);
        glEnd();
    }
    
    private void renderTest3_3DCube() {
        // 3D cube with depth testing
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        
        // Same perspective as test 2
        float aspectRatio = (float) width / height;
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
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Move to right side
        glTranslatef(1.0f, 0.0f, -3.0f);
        glRotatef((float) (angle * 57.2958), 1, 1, 0);
        
        // Bright green cube
        glColor3f(0.0f, 1.0f, 0.0f);
        glBegin(GL_QUADS);
        
        // Front face
        glVertex3f(-0.3f, -0.3f, 0.3f);
        glVertex3f(0.3f, -0.3f, 0.3f);
        glVertex3f(0.3f, 0.3f, 0.3f);
        glVertex3f(-0.3f, 0.3f, 0.3f);
        
        // Back face
        glVertex3f(-0.3f, -0.3f, -0.3f);
        glVertex3f(-0.3f, 0.3f, -0.3f);
        glVertex3f(0.3f, 0.3f, -0.3f);
        glVertex3f(0.3f, -0.3f, -0.3f);
        
        // Top face
        glVertex3f(-0.3f, 0.3f, -0.3f);
        glVertex3f(-0.3f, 0.3f, 0.3f);
        glVertex3f(0.3f, 0.3f, 0.3f);
        glVertex3f(0.3f, 0.3f, -0.3f);
        
        // Bottom face
        glVertex3f(-0.3f, -0.3f, -0.3f);
        glVertex3f(0.3f, -0.3f, -0.3f);
        glVertex3f(0.3f, -0.3f, 0.3f);
        glVertex3f(-0.3f, -0.3f, 0.3f);
        
        // Right face
        glVertex3f(0.3f, -0.3f, -0.3f);
        glVertex3f(0.3f, 0.3f, -0.3f);
        glVertex3f(0.3f, 0.3f, 0.3f);
        glVertex3f(0.3f, -0.3f, 0.3f);
        
        // Left face
        glVertex3f(-0.3f, -0.3f, -0.3f);
        glVertex3f(-0.3f, -0.3f, 0.3f);
        glVertex3f(-0.3f, 0.3f, 0.3f);
        glVertex3f(-0.3f, 0.3f, -0.3f);
        
        glEnd();
    }
    
    private void renderTestLabels() {
        // Simple text labels (using triangles to simulate text)
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(-1, 1, -1, 1, -1, 1);
        
        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();
        
        // Label for test 1
        glColor3f(1.0f, 1.0f, 1.0f);
        glTranslatef(-0.7f, -0.8f, 0.0f);
        glScalef(0.002f, 0.002f, 1.0f);
        
        // Simple white markers for labels
        glBegin(GL_TRIANGLES);
        // "1" - left side
        glVertex2f(-20f, -10f);
        glVertex2f(-15f, -10f);
        glVertex2f(-17.5f, 10f);
        // "2" - center
        glVertex2f(50f, -10f);
        glVertex2f(60f, -10f);
        glVertex2f(50f, 10f);
        glVertex2f(60f, 10f);
        glVertex2f(60f, -10f);
        glVertex2f(60f, 10f);
        // "3" - right
        glVertex2f(120f, -10f);
        glVertex2f(130f, -10f);
        glVertex2f(120f, 10f);
        glVertex2f(120f, 10f);
        glVertex2f(130f, -10f);
        glVertex2f(130f, 10f);
        glEnd();
    }
    
    private void cleanup() {
        System.out.println("\nCleaning up...");
        
        glfwFreeCallbacks(window);
        glfwDestroyWindow(window);
        glfwTerminate();
        if (keyCallback != null) keyCallback.free();
    }
}