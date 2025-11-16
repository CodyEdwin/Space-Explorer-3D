package com.spacegame.graphics;

import com.spacegame.util.Logger;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL;

import java.util.Random;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

/**
 * 3D Starfield for infinite space environment
 * Creates thousands of stars with proper depth and parallax
 */
public class Starfield {
    
    // OpenGL buffers
    private int vaoId;
    private int vboId;
    private int shaderProgramId;
    
    // Star properties - temporarily reduced for stability
    private final int STAR_COUNT = 1000;
    private final float STARFIELD_RADIUS = 1000.0f;
    private final float MIN_DISTANCE = 100.0f;
    private final float MAX_DISTANCE = 500.0f;
    
    // Star data
    private float[] starPositions;
    private float[] starColors;
    private float[] starSizes;
    private int[] starDepths;
    
    // Camera tracking
    private Vector3f lastCameraPosition = new Vector3f();
    private Vector3f cameraVelocity = new Vector3f();
    
    // Starfield settings
    private boolean useParallax = true;
    private float parallaxStrength = 0.1f;
    private float twinkleSpeed = 0.5f;
    private float twinkleIntensity = 0.2f;
    
    // Random number generator
    private Random random = new Random();
    
    public Starfield() {
        generateStarfield();
        initializeOpenGLBuffers();
        initializeShader();
        
        Logger.info("Starfield", "3D starfield created with " + STAR_COUNT + " stars");
    }
    
    /**
     * Generate random star positions, colors, and properties
     */
    private void generateStarfield() {
        starPositions = new float[STAR_COUNT * 3];
        starColors = new float[STAR_COUNT * 3];
        starSizes = new float[STAR_COUNT];
        starDepths = new int[STAR_COUNT];
        
        for (int i = 0; i < STAR_COUNT; i++) {
            // Random position in sphere around origin
            float angle1 = random.nextFloat() * 2.0f * (float) Math.PI;
            float angle2 = random.nextFloat() * (float) Math.PI;
            float distance = MIN_DISTANCE + random.nextFloat() * (MAX_DISTANCE - MIN_DISTANCE);
            
            float x = (float) (Math.cos(angle1) * Math.sin(angle2)) * distance;
            float y = (float) Math.sin(angle2) * distance;
            float z = (float) (Math.sin(angle1) * Math.sin(angle2)) * distance;
            
            starPositions[i * 3] = x;
            starPositions[i * 3 + 1] = y;
            starPositions[i * 3 + 2] = z;
            
            // Star color (white to blue-white)
            float brightness = 0.8f + random.nextFloat() * 0.2f;
            float blueBias = random.nextFloat() * 0.3f;
            starColors[i * 3] = brightness;     // Red
            starColors[i * 3 + 1] = brightness; // Green
            starColors[i * 3 + 2] = brightness + blueBias; // Blue
            
            // Star size (1-4 pixels)
            starSizes[i] = 1.0f + random.nextFloat() * 3.0f;
            
            // Depth layers for parallax
            starDepths[i] = i % 10; // 10 depth layers
        }
        
        Logger.debug("Starfield", "Generated stars with positions and colors");
    }
    
    /**
     * Initialize OpenGL buffers for stars
     */
    private void initializeOpenGLBuffers() {
        // Create Vertex Array Object
        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);
        
        // Create Vertex Buffer Object
        vboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        
        // Combine position, color, size, and depth into single buffer
        float[] combinedData = new float[STAR_COUNT * 8]; // pos(3) + color(3) + size(1) + depth(1)
        
        for (int i = 0; i < STAR_COUNT; i++) {
            int baseIndex = i * 8;
            combinedData[baseIndex] = starPositions[i * 3];     // x
            combinedData[baseIndex + 1] = starPositions[i * 3 + 1]; // y
            combinedData[baseIndex + 2] = starPositions[i * 3 + 2]; // z
            combinedData[baseIndex + 3] = starColors[i * 3];     // r
            combinedData[baseIndex + 4] = starColors[i * 3 + 1]; // g
            combinedData[baseIndex + 5] = starColors[i * 3 + 2]; // b
            combinedData[baseIndex + 6] = starSizes[i];          // size
            combinedData[baseIndex + 7] = starDepths[i];         // depth
        }
        
        glBufferData(GL_ARRAY_BUFFER, combinedData, GL_STATIC_DRAW);
        
        // Set vertex attribute pointers
        // Position (3 floats)
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 8 * 4, 0);
        glEnableVertexAttribArray(0);
        
        // Color (3 floats)
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 8 * 4, 3 * 4);
        glEnableVertexAttribArray(1);
        
        // Size (1 float)
        glVertexAttribPointer(2, 1, GL_FLOAT, false, 8 * 4, 6 * 4);
        glEnableVertexAttribArray(2);
        
        // Depth (1 float)
        glVertexAttribPointer(3, 1, GL_FLOAT, false, 8 * 4, 7 * 4);
        glEnableVertexAttribArray(3);
        
        // Unbind
        glBindVertexArray(0);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
    }
    
    /**
     * Initialize shader program for starfield
     */
    private void initializeShader() {
        String vertexShaderSource = 
            "#version 330 core\n" +
            "layout (location = 0) in vec3 aPos;\n" +
            "layout (location = 1) in vec3 aColor;\n" +
            "layout (location = 2) in float aSize;\n" +
            "layout (location = 3) in float aDepth;\n" +
            "\n" +
            "out vec3 StarColor;\n" +
            "out float StarSize;\n" +
            "out float StarDepth;\n" +
            "\n" +
            "uniform mat4 view;\n" +
            "uniform mat4 projection;\n" +
            "uniform vec3 cameraPos;\n" +
            "uniform vec3 cameraVelocity;\n" +
            "uniform bool useParallax;\n" +
            "uniform float parallaxStrength;\n" +
            "uniform float time;\n" +
            "\n" +
            "void main() {\n" +
            "    // Apply parallax effect for depth\n" +
            "    vec3 finalPos = aPos;\n" +
            "    if (useParallax && aDepth > 0.5) {\n" +
            "        finalPos += cameraVelocity * parallaxStrength * aDepth;\n" +
            "    }\n" +
            "    \n" +
            "    vec4 viewPos = view * vec4(finalPos, 1.0);\n" +
            "    gl_Position = projection * viewPos;\n" +
            "    \n" +
            "    // Set star size based on depth (closer stars appear larger)\n" +
            "    float depthMultiplier = 1.0 / (1.0 + abs(viewPos.z) * 0.001);\n" +
            "    gl_PointSize = aSize * depthMultiplier;\n" +
            "    \n" +
            "    StarColor = aColor;\n" +
            "    StarSize = aSize;\n" +
            "    StarDepth = aDepth;\n" +
            "}\n";
            
        String fragmentShaderSource = 
            "#version 330 core\n" +
            "out vec4 FragColor;\n" +
            "\n" +
            "in vec3 StarColor;\n" +
            "in float StarSize;\n" +
            "in float StarDepth;\n" +
            "\n" +
            "uniform float time;\n" +
            "uniform float twinkleSpeed;\n" +
            "uniform float twinkleIntensity;\n" +
            "\n" +
            "void main() {\n" +
            "    // Create circular point sprite\n" +
            "    vec2 coord = gl_PointCoord - vec2(0.5);\n" +
            "    float dist = length(coord);\n" +
            "    \n" +
            "    // Star fade from center to edge\n" +
            "    float alpha = 1.0 - smoothstep(0.3, 0.5, dist);\n" +
            "    \n" +
            "    // Twinkling effect\n" +
            "    float twinkle = 1.0 + sin(time * twinkleSpeed + StarDepth) * twinkleIntensity;\n" +
            "    \n" +
            "    vec3 finalColor = StarColor * twinkle;\n" +
            "    \n" +
            "    // Fade stars with distance\n" +
            "    float distanceFade = clamp(1.0 - StarDepth * 0.1, 0.3, 1.0);\n" +
            "    finalColor *= distanceFade;\n" +
            "    alpha *= distanceFade;\n" +
            "    \n" +
            "    FragColor = vec4(finalColor, alpha);\n" +
            "}\n";
        
        // Compile shaders
        int vertexShader = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexShader, vertexShaderSource);
        glCompileShader(vertexShader);
        
        if (glGetShaderi(vertexShader, GL_COMPILE_STATUS) == 0) {
            Logger.error("Starfield", "Vertex shader compilation failed: " + glGetShaderInfoLog(vertexShader));
        }
        
        int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentShader, fragmentShaderSource);
        glCompileShader(fragmentShader);
        
        if (glGetShaderi(fragmentShader, GL_COMPILE_STATUS) == 0) {
            Logger.error("Starfield", "Fragment shader compilation failed: " + glGetShaderInfoLog(fragmentShader));
        }
        
        // Create shader program
        shaderProgramId = glCreateProgram();
        glAttachShader(shaderProgramId, vertexShader);
        glAttachShader(shaderProgramId, fragmentShader);
        glLinkProgram(shaderProgramId);
        
        if (glGetProgrami(shaderProgramId, GL_LINK_STATUS) == 0) {
            Logger.error("Starfield", "Shader program linking failed: " + glGetProgramInfoLog(shaderProgramId));
        }
        
        // Clean up shaders
        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
    }
    
    /**
     * Render the starfield
     */
    public void render(Matrix4f viewMatrix, Matrix4f projectionMatrix, Vector3f cameraPosition, float time) {
        glUseProgram(shaderProgramId);
        glBindVertexArray(vaoId);
        
        // Calculate camera velocity for parallax
        Vector3f currentVelocity = cameraPosition.sub(lastCameraPosition);
        cameraVelocity.set(currentVelocity);
        
        // Set uniform values
        int viewLoc = glGetUniformLocation(shaderProgramId, "view");
        int projLoc = glGetUniformLocation(shaderProgramId, "projection");
        int cameraPosLoc = glGetUniformLocation(shaderProgramId, "cameraPos");
        int cameraVelLoc = glGetUniformLocation(shaderProgramId, "cameraVelocity");
        int useParallaxLoc = glGetUniformLocation(shaderProgramId, "useParallax");
        int parallaxStrengthLoc = glGetUniformLocation(shaderProgramId, "parallaxStrength");
        int timeLoc = glGetUniformLocation(shaderProgramId, "time");
        int twinkleSpeedLoc = glGetUniformLocation(shaderProgramId, "twinkleSpeed");
        int twinkleIntensityLoc = glGetUniformLocation(shaderProgramId, "twinkleIntensity");
        
        glUniformMatrix4fv(viewLoc, false, viewMatrix.get(new float[16]));
        glUniformMatrix4fv(projLoc, false, projectionMatrix.get(new float[16]));
        glUniform3f(cameraPosLoc, cameraPosition.x, cameraPosition.y, cameraPosition.z);
        glUniform3f(cameraVelLoc, cameraVelocity.x, cameraVelocity.y, cameraVelocity.z);
        glUniform1i(useParallaxLoc, useParallax ? 1 : 0);
        glUniform1f(parallaxStrengthLoc, parallaxStrength);
        glUniform1f(timeLoc, time);
        glUniform1f(twinkleSpeedLoc, twinkleSpeed);
        glUniform1f(twinkleIntensityLoc, twinkleIntensity);
        
        // Enable point sprites for stars
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE);
        glDepthMask(false); // Don't write to depth buffer for stars
        
        // Render stars as points
        glDrawArrays(GL_POINTS, 0, STAR_COUNT);
        
        // Clean up
        glDepthMask(true);
        glDisable(GL_BLEND);
        glBindVertexArray(0);
        glUseProgram(0);
        
        // Update last camera position
        lastCameraPosition.set(cameraPosition);
    }
    
    /**
     * Regenerate starfield with new random positions
     */
    public void regenerate() {
        generateStarfield();
        initializeOpenGLBuffers();
        Logger.info("Starfield", "Starfield regenerated");
    }
    
    /**
     * Enable/disable parallax effect
     */
    public void setUseParallax(boolean useParallax) {
        this.useParallax = useParallax;
    }
    
    /**
     * Set parallax strength
     */
    public void setParallaxStrength(float strength) {
        this.parallaxStrength = strength;
    }
    
    /**
     * Set twinkling properties
     */
    public void setTwinkling(float speed, float intensity) {
        this.twinkleSpeed = speed;
        this.twinkleIntensity = intensity;
    }
    
    /**
     * Clean up OpenGL resources
     */
    public void cleanup() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);
        glDeleteProgram(shaderProgramId);
    }
}