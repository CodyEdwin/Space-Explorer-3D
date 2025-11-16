package com.spacegame;

import com.spacegame.math.Camera3D;

import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL11.*;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Random;

/**
 * Beautiful 3D Nebula renderer with particle effects and transparency
 */
public class NebulaRenderer {
    private int vaoId;
    private int vboId;
    private int shaderProgramId;
    private int uniformViewMatrix;
    private int uniformProjectionMatrix;
    private int uniformTime;
    private int uniformCameraPosition;
    private int uniformNebulaCenter;
    private int uniformNebulaRadius;
    private int uniformNebulaColor;
    private int uniformNebulaIntensity;
    private int uniformNebulaDensity;
    private int uniformPointSize;
    
    private ArrayList<Particle> particles;
    private float[] nebulaCenter;
    private float nebulaRadius;
    private float[] nebulaColor;
    private float nebulaIntensity;
    private float nebulaDensity;
    private String nebulaType;
    
    private static class Particle {
        float x, y, z;
        float vx, vy, vz;
        float size;
        float opacity;
        float lifespan;
        float maxLifespan;
        
        Particle(float x, float y, float z, float radius) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.vx = (float)(Math.random() - 0.5) * 0.1f;
            this.vy = (float)(Math.random() - 0.5) * 0.1f;
            this.vz = (float)(Math.random() - 0.5) * 0.1f;
            this.size = (float)Math.random() * 10.0f + 5.0f;
            this.opacity = (float)Math.random() * 0.8f + 0.2f;
            this.lifespan = 0.0f;
            this.maxLifespan = 10.0f + (float)Math.random() * 20.0f;
            
            // Adjust for distance from center
            float distFromCenter = (float)Math.sqrt(x*x + y*y + z*z);
            float densityFactor = Math.max(0.1f, 1.0f - (distFromCenter / radius));
            this.opacity *= densityFactor;
        }
        
        void update(float deltaTime) {
            // Drift particles
            x += vx * deltaTime * 60;
            y += vy * deltaTime * 60;
            z += vz * deltaTime * 60;
            
            // Age particles
            lifespan += deltaTime;
            
            // Pulsing effect
            float pulse = 1.0f + (float)Math.sin(lifespan * 2.0f) * 0.2f;
            opacity = opacity * pulse;
            
            // Fade out near end of life
            if (lifespan > maxLifespan * 0.8f) {
                float fade = 1.0f - ((lifespan - maxLifespan * 0.8f) / (maxLifespan * 0.2f));
                opacity *= Math.max(0.0f, fade);
            }
        }
        
        boolean isAlive() {
            return lifespan < maxLifespan;
        }
        
        void reset(float radius) {
            // Reset particle position to center with slight randomization
            float angle = (float)(Math.random() * Math.PI * 2);
            float height = (float)(Math.random() - 0.5) * radius;
            float radial = (float)Math.random() * radius;
            
            x = (float)Math.cos(angle) * radial;
            y = height;
            z = (float)Math.sin(angle) * radial;
            
            // Reset velocity
            vx = (float)(Math.random() - 0.5) * 0.1f;
            vy = (float)(Math.random() - 0.5) * 0.1f;
            vz = (float)(Math.random() - 0.5) * 0.1f;
            
            // Reset age and properties
            lifespan = 0.0f;
            opacity = (float)Math.random() * 0.8f + 0.2f;
            size = (float)Math.random() * 10.0f + 5.0f;
            
            // Adjust for distance from center
            float distFromCenter = (float)Math.sqrt(x*x + y*y + z*z);
            float densityFactor = Math.max(0.1f, 1.0f - (distFromCenter / radius));
            opacity *= densityFactor;
        }
    }

    public NebulaRenderer(float x, float y, float z, float radius, String type) {
        this.nebulaCenter = new float[]{x, y, z};
        this.nebulaRadius = radius;
        this.nebulaType = type;
        
        setupNebulaProperties(type);
        particles = new ArrayList<>();
        
        initializeOpenGL();
        createShaderProgram();
        generateParticles();
    }
    
    private void setupNebulaProperties(String type) {
        Random rand = new Random();
        
        switch(type.toLowerCase()) {
            case "red_nebula":
            case "stellar_birth":
                nebulaColor = new float[]{1.0f, 0.3f, 0.1f}; // Red/orange
                nebulaIntensity = 0.8f;
                nebulaDensity = 0.6f;
                break;
                
            case "blue_nebula":
            case "cold_gas":
                nebulaColor = new float[]{0.2f, 0.5f, 1.0f}; // Blue
                nebulaIntensity = 0.7f;
                nebulaDensity = 0.5f;
                break;
                
            case "purple_nebula":
            case "ionized":
                nebulaColor = new float[]{0.8f, 0.2f, 0.8f}; // Purple
                nebulaIntensity = 0.9f;
                nebulaDensity = 0.4f;
                break;
                
            case "green_nebula":
            case "plasma":
                nebulaColor = new float[]{0.2f, 1.0f, 0.3f}; // Green
                nebulaIntensity = 0.8f;
                nebulaDensity = 0.5f;
                break;
                
            case "golden_nebula":
            case "dust_cloud":
                nebulaColor = new float[]{1.0f, 0.8f, 0.2f}; // Golden
                nebulaIntensity = 0.6f;
                nebulaDensity = 0.7f;
                break;
                
            default:
                nebulaColor = new float[]{0.6f, 0.8f, 1.0f}; // Default blue
                nebulaIntensity = 0.7f;
                nebulaDensity = 0.5f;
                break;
        }
    }
    
    private void initializeOpenGL() {
        GL.createCapabilities(); // Initialize LWJGL capabilities
        
        // Create VAO and VBO for particles
        vaoId = glGenVertexArrays();
        vboId = glGenBuffers();
    }
    
    private void createShaderProgram() {
        String vertexShaderSource = """
            #version 330 core
            
            layout (location = 0) in vec3 particlePosition;
            layout (location = 1) in float particleSize;
            layout (location = 2) in float particleOpacity;
            
            uniform mat4 viewMatrix;
            uniform mat4 projectionMatrix;
            uniform vec3 cameraPosition;
            uniform vec3 nebulaCenter;
            uniform float pointSize;
            
            out float particleOpacity;
            
            void main() {
                // Transform particle position to world space
                vec3 worldPos = particlePosition;
                
                // Calculate distance from camera for size attenuation
                float distance = length(cameraPosition - worldPos);
                float sizeAttenuation = pointSize / (1.0 + distance * 0.01);
                
                // Project position
                vec4 viewPos = viewMatrix * vec4(worldPos, 1.0);
                gl_Position = projectionMatrix * viewPos;
                
                // Set particle size
                gl_PointSize = max(particleSize * sizeAttenuation, 1.0);
                
                // Pass opacity to fragment shader
                particleOpacity = particleOpacity;
            }
        """;
        
        String fragmentShaderSource = """
            #version 330 core
            
            in float particleOpacity;
            out vec4 FragColor;
            
            uniform vec3 nebulaColor;
            uniform float nebulaIntensity;
            uniform float nebulaDensity;
            uniform float time;
            uniform vec3 cameraPosition;
            uniform vec3 nebulaCenter;
            uniform float nebulaRadius;
            
            void main() {
                // Create circular particle shape
                vec2 center = vec2(0.5);
                vec2 uv = gl_PointCoord - center;
                float distance = length(uv);
                
                if (distance > 0.5) {
                    discard; // Outside circular particle
                }
                
                // Smooth edge falloff
                float edge = 1.0 - smoothstep(0.3, 0.5, distance);
                
                // Create noise-like variation
                float noise = fract(sin(dot(uv, vec2(12.9898, 78.233))) * 43758.5453);
                float variation = noise * 0.3 + 0.7;
                
                // Add time-based animation
                float pulse = 1.0 + sin(time * 2.0 + distance * 10.0) * 0.1;
                
                // Calculate final opacity
                float finalOpacity = particleOpacity * edge * variation * pulse * nebulaIntensity * nebulaDensity;
                
                // Create soft, nebula-like color
                vec3 nebulaColorAdjusted = nebulaColor * (1.0 + sin(time * 0.5) * 0.1);
                vec4 color = vec4(nebulaColorAdjusted, finalOpacity);
                
                // Add some natural variation
                color.rgb *= 1.0 + noise * 0.2;
                
                FragColor = color;
            }
        """;
        
        int vertexShader = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexShader, vertexShaderSource);
        glCompileShader(vertexShader);
        
        int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentShader, fragmentShaderSource);
        glCompileShader(fragmentShader);
        
        shaderProgramId = glCreateProgram();
        glAttachShader(shaderProgramId, vertexShader);
        glAttachShader(shaderProgramId, fragmentShader);
        glLinkProgram(shaderProgramId);
        
        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
        
        // Get uniform locations
        uniformViewMatrix = glGetUniformLocation(shaderProgramId, "viewMatrix");
        uniformProjectionMatrix = glGetUniformLocation(shaderProgramId, "projectionMatrix");
        uniformTime = glGetUniformLocation(shaderProgramId, "time");
        uniformCameraPosition = glGetUniformLocation(shaderProgramId, "cameraPosition");
        uniformNebulaCenter = glGetUniformLocation(shaderProgramId, "nebulaCenter");
        uniformNebulaRadius = glGetUniformLocation(shaderProgramId, "nebulaRadius");
        uniformNebulaColor = glGetUniformLocation(shaderProgramId, "nebulaColor");
        uniformNebulaIntensity = glGetUniformLocation(shaderProgramId, "nebulaIntensity");
        uniformNebulaDensity = glGetUniformLocation(shaderProgramId, "nebulaDensity");
        uniformPointSize = glGetUniformLocation(shaderProgramId, "pointSize");
    }
    
    private void generateParticles() {
        int particleCount = (int)(nebulaDensity * 2000); // Scale particle count by density
        
        for (int i = 0; i < particleCount; i++) {
            float angle = (float)(Math.random() * Math.PI * 2);
            float height = (float)(Math.random() - 0.5) * nebulaRadius * 2;
            float radial = (float)Math.random() * nebulaRadius;
            
            float x = (float)Math.cos(angle) * radial;
            float y = height;
            float z = (float)Math.sin(angle) * radial;
            
            particles.add(new Particle(x + nebulaCenter[0], y + nebulaCenter[1], z + nebulaCenter[2], nebulaRadius));
        }
    }
    
    public void update(float deltaTime, float elapsedTime) {
        // Update all particles
        for (Particle particle : particles) {
            particle.update(deltaTime);
            
            // Reset dead particles
            if (!particle.isAlive()) {
                particle.reset(nebulaRadius);
            }
        }
        
        // Occasionally add some particle drift effect
        if (Math.random() < 0.01) { // 1% chance per frame
            // Add some randomness to particle velocities
            for (int i = 0; i < Math.random() * 10; i++) {
                if (!particles.isEmpty()) {
                    Particle p = particles.get((int)(Math.random() * particles.size()));
                    p.vx += (float)(Math.random() - 0.5) * 0.02f;
                    p.vy += (float)(Math.random() - 0.5) * 0.02f;
                    p.vz += (float)(Math.random() - 0.5) * 0.02f;
                }
            }
        }
    }
    
    public void render(Camera3D camera, float[] projectionMatrix, float elapsedTime) {
        if (particles.isEmpty()) return;
        
        glUseProgram(shaderProgramId);
        glBindVertexArray(vaoId);
        
        // Upload particle data
        int particleDataCount = particles.size();
        float[] particleData = new float[particleDataCount * 5]; // x, y, z, size, opacity
        
        int dataIndex = 0;
        for (Particle particle : particles) {
            particleData[dataIndex++] = particle.x;
            particleData[dataIndex++] = particle.y;
            particleData[dataIndex++] = particle.z;
            particleData[dataIndex++] = particle.size;
            particleData[dataIndex++] = particle.opacity;
        }
        
        // Update VBO with new particle positions
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        FloatBuffer particleBuffer = org.lwjgl.BufferUtils.createFloatBuffer(particleData.length);
        particleBuffer.put(particleData).flip();
        glBufferData(GL_ARRAY_BUFFER, particleBuffer, GL_STREAM_DRAW);
        
        // Set up vertex attributes
        glEnableVertexAttribArray(0); // particlePosition
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 20, 0);
        
        glEnableVertexAttribArray(1); // particleSize
        glVertexAttribPointer(1, 1, GL_FLOAT, false, 20, 12);
        
        glEnableVertexAttribArray(2); // particleOpacity
        glVertexAttribPointer(2, 1, GL_FLOAT, false, 20, 16);
        
        // Set uniforms
        FloatBuffer viewBuffer = org.lwjgl.BufferUtils.createFloatBuffer(camera.getViewMatrix().length);
        viewBuffer.put(camera.getViewMatrix()).flip();
        glUniformMatrix4fv(uniformViewMatrix, false, viewBuffer);
        
        FloatBuffer projectionBuffer = org.lwjgl.BufferUtils.createFloatBuffer(projectionMatrix.length);
        projectionBuffer.put(projectionMatrix).flip();
        glUniformMatrix4fv(uniformProjectionMatrix, false, projectionBuffer);
        
        glUniform1f(uniformTime, elapsedTime);
        float[] cameraPos = camera.getPosition();
        glUniform3f(uniformCameraPosition, cameraPos[0], cameraPos[1], cameraPos[2]);
        glUniform3f(uniformNebulaCenter, nebulaCenter[0], nebulaCenter[1], nebulaCenter[2]);
        glUniform1f(uniformNebulaRadius, nebulaRadius);
        glUniform3f(uniformNebulaColor, nebulaColor[0], nebulaColor[1], nebulaColor[2]);
        glUniform1f(uniformNebulaIntensity, nebulaIntensity);
        glUniform1f(uniformNebulaDensity, nebulaDensity);
        glUniform1f(uniformPointSize, 5.0f);
        
        // Enable blending for transparency
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        
        // Disable depth writing to prevent particles from blocking each other
        glDepthMask(false);
        
        // Draw particles as points
        glDrawArrays(GL_POINTS, 0, particleDataCount);
        
        // Restore state
        glDepthMask(true);
        glDisable(GL_BLEND);
        
        glBindVertexArray(0);
        glUseProgram(0);
    }
    
    public boolean isInView(Camera3D camera) {
        // Simple distance check for frustum culling
        float[] cameraPos = camera.getPosition();
        float dx = nebulaCenter[0] - cameraPos[0];
        float dy = nebulaCenter[1] - cameraPos[1];
        float dz = nebulaCenter[2] - cameraPos[2];
        float distance = (float)Math.sqrt(dx*dx + dy*dy + dz*dz);
        
        return distance < nebulaRadius + 1000.0f; // Allow some margin
    }
    
    public void cleanup() {
        glDeleteBuffers(vboId);
        glDeleteVertexArrays(vaoId);
        glDeleteProgram(shaderProgramId);
    }
    
    // Getters
    public String getNebulaType() {
        return nebulaType;
    }
    
    public float[] getCenter() {
        return nebulaCenter.clone();
    }
    
    public float getRadius() {
        return nebulaRadius;
    }
}
