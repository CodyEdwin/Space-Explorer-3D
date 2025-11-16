package com.spacegame;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.GLUtil;
// import org.lwjgl.system.NativeTypeUtil; // Not needed for this basic test
import org.lwjgl.system.Callback;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class BasicGraphicsTest {
    private long window;
    private int shaderProgram;
    private int vao;
    private int vbo;
    
    private GLFWKeyCallback keyCallback;
    
    // Vertex shader source
    private static final String VERTEX_SHADER = 
        "#version 330 core\n" +
        "layout (location = 0) in vec3 aPos;\n" +
        "void main()\n" +
        "{\n" +
        "    gl_Position = vec4(aPos, 1.0);\n" +
        "}\n";
    
    // Fragment shader source
    private static final String FRAGMENT_SHADER = 
        "#version 330 core\n" +
        "out vec4 FragColor;\n" +
        "void main()\n" +
        "{\n" +
        "    FragColor = vec4(1.0, 0.0, 0.0, 1.0); // Red triangle\n" +
        "}\n";

    public void run() {
        System.out.println("Starting Basic Graphics Test");
        
        init();
        loop();
        
        cleanup();
    }

    private void init() {
        // Initialize GLFW
        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        // Configure GLFW
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
        
        if (OS.getCurrent().equals("macosx")) {
            GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE);
        }

        // Create window
        window = GLFW.glfwCreateWindow(800, 600, "Basic Graphics Test", 0, 0);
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
                System.out.println("Key pressed: " + key);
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
        
        // Create debug callback (optional) - commented out for compatibility
        // Callback debugProc = GLUtil.setupDebugMessageCallback();
        // if (debugProc != null) {
        //     glDebugMessageCallback(debugProc);
        // }

        setupShaders();
        setupGeometry();
    }

    private void setupShaders() {
        // Compile vertex shader
        int vertexShader = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexShader, VERTEX_SHADER);
        glCompileShader(vertexShader);
        
        if (glGetShaderi(vertexShader, GL_COMPILE_STATUS) == GL_FALSE) {
            System.err.println("Vertex shader compilation failed:");
            System.err.println(glGetShaderInfoLog(vertexShader));
            throw new RuntimeException("Vertex shader compilation failed");
        }

        // Compile fragment shader
        int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentShader, FRAGMENT_SHADER);
        glCompileShader(fragmentShader);
        
        if (glGetShaderi(fragmentShader, GL_COMPILE_STATUS) == GL_FALSE) {
            System.err.println("Fragment shader compilation failed:");
            System.err.println(glGetShaderInfoLog(fragmentShader));
            throw new RuntimeException("Fragment shader compilation failed");
        }

        // Link shaders into shader program
        shaderProgram = glCreateProgram();
        glAttachShader(shaderProgram, vertexShader);
        glAttachShader(shaderProgram, fragmentShader);
        glLinkProgram(shaderProgram);
        
        if (glGetProgrami(shaderProgram, GL_LINK_STATUS) == GL_FALSE) {
            System.err.println("Shader program linking failed:");
            System.err.println(glGetProgramInfoLog(shaderProgram));
            throw new RuntimeException("Shader program linking failed");
        }

        // Clean up shaders (they're linked into shaderProgram)
        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
        
        System.out.println("Shaders compiled and linked successfully");
    }

    private void setupGeometry() {
        // Create Vertex Array Object
        vao = glGenVertexArrays();
        glBindVertexArray(vao);

        // Create Vertex Buffer Object
        vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);

        // Triangle vertices (positions only)
        float[] vertices = {
            -0.5f, -0.5f, 0.0f,   // Bottom left
             0.5f, -0.5f, 0.0f,   // Bottom right
             0.0f,  0.5f, 0.0f    // Top
        };

        // Convert to FloatBuffer
        FloatBuffer vertexBuffer = java.nio.ByteBuffer
            .allocateDirect(vertices.length * 4)
            .order(java.nio.ByteOrder.nativeOrder())
            .asFloatBuffer();
        vertexBuffer.put(vertices);
        vertexBuffer.flip();

        // Upload vertex data to GPU
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);

        // Position attribute
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 3 * 4, 0);
        glEnableVertexAttribArray(0);

        // Unbind VAO and VBO
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
        
        System.out.println("Geometry setup complete - creating red triangle");
    }

    private void loop() {
        System.out.println("Starting render loop");
        
        // Set clear color
        glClearColor(0.0f, 0.0f, 0.5f, 1.0f); // Dark blue background

        while (!GLFW.glfwWindowShouldClose(window)) {
            // Process events
            GLFW.glfwPollEvents();

            // Clear the color buffer
            glClear(GL_COLOR_BUFFER_BIT);

            // Draw
            glUseProgram(shaderProgram);
            glBindVertexArray(vao);
            glDrawArrays(GL_TRIANGLES, 0, 3);
            
            // Swap front and back buffers
            GLFW.glfwSwapBuffers(window);
        }
        
        System.out.println("Render loop ended");
    }

    private void cleanup() {
        // Delete OpenGL resources
        glDeleteBuffers(vbo);
        glDeleteVertexArrays(vao);
        glDeleteProgram(shaderProgram);

        // Delete callbacks
        if (keyCallback != null) {
            keyCallback.free();
        }

        // Terminate GLFW
        GLFW.glfwTerminate();
        System.out.println("Cleanup complete");
    }

    public static void main(String[] args) {
        new BasicGraphicsTest().run();
    }
    
    // OS detection class
    static class OS {
        private static final String OS_NAME = System.getProperty("os.name").toLowerCase();
        
        public static String getCurrent() {
            if (OS_NAME.contains("mac") || OS_NAME.contains("darwin")) {
                return "macosx";
            } else if (OS_NAME.contains("win")) {
                return "windows";
            } else {
                return "linux";
            }
        }
    }
}