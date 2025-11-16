package com.spacegame;

import com.spacegame.math.Camera3D;

import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Random;

/**
 * Realistic 3D Star renderer with different star types and properties
 */
public class StarRenderer {
    private int vaoId;
    private int vboId;
    private int shaderProgramId;
    private int uniformViewMatrix;
    private int uniformProjectionMatrix;
    private int uniformTime;
    private int uniformCameraPosition;
    private int uniformStarPosition;
    private int uniformStarColor;
    private int uniformStarBrightness;
    private int uniformStarSize;
    private int uniformStarIntensity;
    private int uniformTwinkleSpeed;
    private int uniformPulsingSpeed;
    
    private float starPositionX, starPositionY, starPositionZ;
    private float[] starColor;
    private float starBrightness;
    private float starSize;
    private float starIntensity;
    private float twinkleSpeed;
    private float pulsingSpeed;
    private String starType;
    
    // Star types with their properties
    public enum StarType {
        YELLOW_DWARF(new float[]{1.0f, 0.9f, 0.6f}, 0.8f, 15.0f, 1.0f, 1.0f, 2.0f), // Sun-like
        RED_DWARF(new float[]{1.0f, 0.4f, 0.2f}, 0.6f, 12.0f, 0.8f, 0.8f, 1.5f), // Cool red
        BLUE_GIANT(new float[]{0.6f, 0.8f, 1.0f}, 1.5f, 25.0f, 2.0f, 2.0f, 3.0f), // Hot blue
        WHITE_DWARF(new float[]{1.0f, 1.0f, 1.0f}, 1.2f, 10.0f, 1.5f, 0.5f, 4.0f), // Hot white
        RED_GIANT(new float[]{1.0f, 0.3f, 0.1f}, 2.0f, 30.0f, 1.8f, 1.2f, 1.8f), // Large red
        ORANGE_GIANT(new float[]{1.0f, 0.6f, 0.2f}, 1.8f, 22.0f, 1.6f, 1.5f, 2.2f), // Orange giant
        BINARY_SYSTEM(new float[]{1.0f, 0.8f, 0.7f}, 1.3f, 18.0f, 1.2f, 1.8f, 2.5f); // Two stars
        
        public final float[] color;
        public final float brightness;
        public final float size;
        public final float intensity;
        public final float twinkleSpeed;
        public final float pulsingSpeed;
        
        StarType(float[] color, float brightness, float size, float intensity, float twinkleSpeed, float pulsingSpeed) {
            this.color = color;
            this.brightness = brightness;
            this.size = size;
            this.intensity = intensity;
            this.twinkleSpeed = twinkleSpeed;
            this.pulsingSpeed = pulsingSpeed;
        }
    }

    public StarRenderer(float x, float y, float z, StarType type) {
        this.starPositionX = x;
        this.starPositionY = y;
        this.starPositionZ = z;
        this.starType = type.name();
        
        setupStarProperties(type);
        initializeOpenGL();
        createShaderProgram();
    }
    
    private void setupStarProperties(StarType type) {
        this.starColor = type.color.clone();
        this.starBrightness = type.brightness;
        this.starSize = type.size;
        this.starIntensity = type.intensity;
        this.twinkleSpeed = type.twinkleSpeed;
        this.pulsingSpeed = type.pulsingSpeed;
    }
    
    private void initializeOpenGL() {
        GL.createCapabilities(); // Initialize LWJGL capabilities
        
        // Create VAO and VBO for star point
        vaoId = glGenVertexArrays();
        vboId = glGenBuffers();
        
        // Create a single vertex at origin (will be positioned via uniforms)
        float[] starVertex = {0.0f, 0.0f, 0.0f};
        
        glBindVertexArray(vaoId);
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        
        FloatBuffer vertexBuffer = org.lwjgl.BufferUtils.createFloatBuffer(starVertex.length);
        vertexBuffer.put(starVertex).flip();
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);
        
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
        
        glBindVertexArray(0);
    }
    
    private void createShaderProgram() {
        String vertexShaderSource = """
            #version 330 core
            
            layout (location = 0) in vec3 starPosition;
            
            uniform mat4 viewMatrix;
            uniform mat4 projectionMatrix;
            uniform vec3 cameraPosition;
            uniform vec3 starPosition;
            uniform float starSize;
            
            void main() {
                // Transform star to world position
                vec3 worldPos = starPosition;
                
                // Calculate size based on distance
                float distance = length(cameraPosition - worldPos);
                float apparentSize = starSize / sqrt(distance * 0.01 + 1.0);
                
                // Project position
                vec4 viewPos = viewMatrix * vec4(worldPos, 1.0);
                gl_Position = projectionMatrix * viewPos;
                
                // Set point size (limit maximum size for performance)
                gl_PointSize = clamp(apparentSize, 1.0, 100.0);
            }
        """;
        
        String fragmentShaderSource = """
            #version 330 core
            
            out vec4 FragColor;
            
            uniform vec3 starColor;
            uniform float starBrightness;
            uniform float starIntensity;
            uniform float time;
            uniform float twinkleSpeed;
            uniform float pulsingSpeed;
            
            void main() {
                // Create circular star shape
                vec2 center = vec2(0.5);
                vec2 uv = gl_PointCoord - center;
                float distance = length(uv);
                
                // Star brightness falloff from center
                float brightness = 1.0 - smoothstep(0.0, 0.5, distance);
                brightness = pow(brightness, 1.5); // Sharper falloff
                
                // Add twinkle effect
                float twinkle = 1.0 + sin(time * twinkleSpeed) * 0.3;
                
                // Add pulsing effect
                float pulsing = 1.0 + sin(time * pulsingSpeed) * 0.1;
                
                // Calculate final intensity
                float finalIntensity = starBrightness * starIntensity * brightness * twinkle * pulsing;
                
                // Create glow effect at edges
                float glow = smoothstep(0.6, 0.8, distance) * 0.5;
                finalIntensity += glow * 0.3;
                
                // Color with intensity
                vec3 finalColor = starColor * finalIntensity;
                
                // Add slight blue shift at very center for realistic stars
                float centerGlow = smoothstep(0.0, 0.2, 1.0 - distance);
                finalColor += vec3(0.2, 0.3, 0.8) * centerGlow * 0.1;
                
                FragColor = vec4(finalColor, 1.0);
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
        uniformStarPosition = glGetUniformLocation(shaderProgramId, "starPosition");
        uniformStarColor = glGetUniformLocation(shaderProgramId, "starColor");
        uniformStarBrightness = glGetUniformLocation(shaderProgramId, "starBrightness");
        uniformStarSize = glGetUniformLocation(shaderProgramId, "starSize");
        uniformStarIntensity = glGetUniformLocation(shaderProgramId, "starIntensity");
        uniformTwinkleSpeed = glGetUniformLocation(shaderProgramId, "twinkleSpeed");
        uniformPulsingSpeed = glGetUniformLocation(shaderProgramId, "pulsingSpeed");
    }
    
    public void render(Camera3D camera, float[] projectionMatrix, float elapsedTime) {
        glUseProgram(shaderProgramId);
        glBindVertexArray(vaoId);
        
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
        glUniform3f(uniformStarPosition, starPositionX, starPositionY, starPositionZ);
        glUniform3f(uniformStarColor, starColor[0], starColor[1], starColor[2]);
        glUniform1f(uniformStarBrightness, starBrightness);
        glUniform1f(uniformStarSize, starSize);
        glUniform1f(uniformStarIntensity, starIntensity);
        glUniform1f(uniformTwinkleSpeed, twinkleSpeed);
        glUniform1f(uniformPulsingSpeed, pulsingSpeed);
        
        // Disable depth testing for stars so they're always visible
        glDisable(GL_DEPTH_TEST);
        
        // Draw star as a point
        glDrawArrays(GL_POINTS, 0, 1);
        
        // Re-enable depth testing
        glEnable(GL_DEPTH_TEST);
        
        glBindVertexArray(0);
        glUseProgram(0);
    }
    
    public boolean isInView(Camera3D camera) {
        // Simple distance check - stars are always rendered if within reasonable distance
        float[] cameraPos = camera.getPosition();
        float dx = starPositionX - cameraPos[0];
        float dy = starPositionY - cameraPos[1];
        float dz = starPositionZ - cameraPos[2];
        float distance = (float)Math.sqrt(dx*dx + dy*dy + dz*dz);
        
        return distance < 5000.0f; // Stars are visible from very far away
    }
    
    public void cleanup() {
        glDeleteBuffers(vboId);
        glDeleteVertexArrays(vaoId);
        glDeleteProgram(shaderProgramId);
    }
    
    // Getters
    public String getStarType() {
        return starType;
    }
    
    public float getBrightness() {
        return starBrightness;
    }
    
    public float[] getPosition() {
        return new float[]{starPositionX, starPositionY, starPositionZ};
    }
    
    public float getDistanceToCamera(Camera3D camera) {
        float[] cameraPos = camera.getPosition();
        float dx = starPositionX - cameraPos[0];
        float dy = starPositionY - cameraPos[1];
        float dz = starPositionZ - cameraPos[2];
        return (float)Math.sqrt(dx*dx + dy*dy + dz*dz);
    }
}

/**
 * StarSystem class to manage a complete star system with stars, planets, and nebulae
 */
class StarSystem {
    public String systemName;
    public ArrayList<StarRenderer> stars;
    public ArrayList<PlanetRenderer> planets;
    public ArrayList<NebulaRenderer> nebulae;
    public float systemCenterX, systemCenterY, systemCenterZ;
    public float systemRadius;
    public String systemType; // normal, binary, multiple_star, with_nebula, etc.
    
    // Star system configuration
    public static final String[] SYSTEM_TYPES = {
        "single_star", "binary_system", "multiple_star", 
        "nebula_birth", "ancient_system", "young_system"
    };
    
    public static final String[] PLANET_TYPES = {
        "rocky", "gas_giant", "ice_world", "desert", 
        "ocean", "lava_world", "iron_planet", "gas_dwarf"
    };
    
    public static final String[] NEBULA_TYPES = {
        "red_nebula", "blue_nebula", "purple_nebula", 
        "green_nebula", "golden_nebula"
    };

    public StarSystem(String name, float x, float y, float z, String type) {
        this.systemName = name;
        this.systemCenterX = x;
        this.systemCenterY = y;
        this.systemCenterZ = z;
        this.systemType = type;
        this.systemRadius = 800.0f + (float)(Math.random() * 1200.0f); // 800-2000 units
        
        this.stars = new ArrayList<>();
        this.planets = new ArrayList<>();
        this.nebulae = new ArrayList<>();
        
        generateStarSystem();
    }
    
    private void generateStarSystem() {
        Random rand = new Random();
        
        // Generate stars based on system type
        switch(systemType.toLowerCase()) {
            case "binary_system":
                generateBinarySystem();
                break;
            case "multiple_star":
                generateMultipleStarSystem();
                break;
            case "nebula_birth":
                generateNebulaSystem();
                break;
            case "ancient_system":
            case "young_system":
                generateAdvancedSystem();
                break;
            default: // single_star
                generateSingleStarSystem();
                break;
        }
        
        // Generate planets
        generatePlanets();
        
        // Generate nebulae based on system type
        if (systemType.toLowerCase().contains("nebula")) {
            generateNebulae();
        }
    }
    
    private void generateSingleStarSystem() {
        Random rand = new Random();
        float starType = (float)rand.nextDouble();
        
        StarRenderer.StarType chosenType;
        if (starType < 0.7) {
            chosenType = StarRenderer.StarType.YELLOW_DWARF; // 70% chance
        } else if (starType < 0.85) {
            chosenType = StarRenderer.StarType.RED_DWARF; // 15% chance
        } else if (starType < 0.95) {
            chosenType = StarRenderer.StarType.BLUE_GIANT; // 10% chance
        } else {
            chosenType = StarRenderer.StarType.WHITE_DWARF; // 5% chance
        }
        
        stars.add(new StarRenderer(systemCenterX, systemCenterY, systemCenterZ, chosenType));
    }
    
    private void generateBinarySystem() {
        Random rand = new Random();
        
        // Generate two stars
        StarRenderer.StarType type1 = getRandomStarType();
        StarRenderer.StarType type2 = getRandomStarType();
        
        // Position stars around each other
        float separation = 200.0f + (float)rand.nextDouble() * 300.0f;
        float angle = (float)(rand.nextDouble() * Math.PI * 2);
        
        float x1 = systemCenterX + (float)Math.cos(angle) * separation * 0.5f;
        float z1 = systemCenterZ + (float)Math.sin(angle) * separation * 0.5f;
        float x2 = systemCenterX - (float)Math.cos(angle) * separation * 0.5f;
        float z2 = systemCenterZ - (float)Math.sin(angle) * separation * 0.5f;
        
        stars.add(new StarRenderer(x1, systemCenterY, z1, type1));
        stars.add(new StarRenderer(x2, systemCenterY, z2, type2));
    }
    
    private void generateMultipleStarSystem() {
        int starCount = 2 + (int)(Math.random() * 4); // 2-5 stars
        
        for (int i = 0; i < starCount; i++) {
            StarRenderer.StarType type = getRandomStarType();
            
            // Position stars in a rough cluster
            float angle = (float)(i * Math.PI * 2 / starCount + Math.random() * 0.5);
            float distance = 300.0f + (float)(Math.random() * 500.0f);
            
            float x = systemCenterX + (float)Math.cos(angle) * distance;
            float z = systemCenterZ + (float)Math.sin(angle) * distance;
            float y = systemCenterY + (float)((Math.random() - 0.5) * 100.0f);
            
            stars.add(new StarRenderer(x, y, z, type));
        }
    }
    
    private void generateNebulaSystem() {
        // Generate a star with a nearby nebula
        generateSingleStarSystem();
        
        // Add a birth nebula
        String nebulaType = NEBULA_TYPES[(int)(Math.random() * NEBULA_TYPES.length)];
        float distance = 1500.0f + (float)(Math.random() * 1000.0f);
        float angle = (float)(Math.random() * Math.PI * 2);
        
        float x = systemCenterX + (float)Math.cos(angle) * distance;
        float z = systemCenterZ + (float)Math.sin(angle) * distance;
        float y = systemCenterY + (float)((Math.random() - 0.5) * 400.0f);
        
        nebulae.add(new NebulaRenderer(x, y, z, 400.0f + (float)(Math.random() * 600.0f), nebulaType));
    }
    
    private void generateAdvancedSystem() {
        // Mix of stars and nebulae for complex systems
        if (Math.random() < 0.5) {
            generateBinarySystem();
        } else {
            generateSingleStarSystem();
        }
        
        // Sometimes add nebulae for visual interest
        if (Math.random() < 0.3) {
            String nebulaType = NEBULA_TYPES[(int)(Math.random() * NEBULA_TYPES.length)];
            float distance = 800.0f + (float)(Math.random() * 1200.0f);
            float angle = (float)(Math.random() * Math.PI * 2);
            
            float x = systemCenterX + (float)Math.cos(angle) * distance;
            float z = systemCenterZ + (float)Math.sin(angle) * distance;
            float y = systemCenterY + (float)((Math.random() - 0.5) * 200.0f);
            
            nebulae.add(new NebulaRenderer(x, y, z, 200.0f + (float)(Math.random() * 400.0f), nebulaType));
        }
    }
    
    private void generatePlanets() {
        Random rand = new Random();
        int planetCount = (int)(Math.random() * 8) + 2; // 2-9 planets
        
        for (int i = 0; i < planetCount; i++) {
            String planetType = PLANET_TYPES[(int)(Math.random() * PLANET_TYPES.length)];
            
            // Distance from star system center
            float orbitDistance = 300.0f + (float)i * 200.0f + (float)rand.nextDouble() * 150.0f;
            float angle = (float)(rand.nextDouble() * Math.PI * 2);
            
            float x = systemCenterX + (float)Math.cos(angle) * orbitDistance;
            float z = systemCenterZ + (float)Math.sin(angle) * orbitDistance;
            float y = systemCenterY + (float)((rand.nextDouble() - 0.5) * 50.0f);
            
            // Planet radius based on type
            float planetRadius = getPlanetRadius(planetType);
            
            planets.add(new PlanetRenderer(x, y, z, planetRadius, planetType));
        }
    }
    
    private void generateNebulae() {
        // Add decorative nebulae
        int nebulaCount = (int)(Math.random() * 3); // 0-2 additional nebulae
        
        for (int i = 0; i < nebulaCount; i++) {
            String nebulaType = NEBULA_TYPES[(int)(Math.random() * NEBULA_TYPES.length)];
            float distance = systemRadius * 0.8f + (float)(Math.random() * systemRadius * 0.4f);
            float angle = (float)(Math.random() * Math.PI * 2);
            
            float x = systemCenterX + (float)Math.cos(angle) * distance;
            float z = systemCenterZ + (float)Math.sin(angle) * distance;
            float y = systemCenterY + (float)((Math.random() - 0.5) * systemRadius * 0.3f);
            
            nebulae.add(new NebulaRenderer(x, y, z, 200.0f + (float)(Math.random() * 300.0f), nebulaType));
        }
    }
    
    private StarRenderer.StarType getRandomStarType() {
        Random rand = new Random();
        double choice = rand.nextDouble();
        
        if (choice < 0.6) return StarRenderer.StarType.YELLOW_DWARF;
        if (choice < 0.8) return StarRenderer.StarType.RED_DWARF;
        if (choice < 0.9) return StarRenderer.StarType.BLUE_GIANT;
        if (choice < 0.95) return StarRenderer.StarType.RED_GIANT;
        if (choice < 0.98) return StarRenderer.StarType.ORANGE_GIANT;
        return StarRenderer.StarType.WHITE_DWARF;
    }
    
    private float getPlanetRadius(String planetType) {
        switch(planetType.toLowerCase()) {
            case "gas_giant": return 80.0f + (float)(Math.random() * 40.0f);
            case "ocean": return 45.0f + (float)(Math.random() * 25.0f);
            case "rocky": case "desert": return 25.0f + (float)(Math.random() * 15.0f);
            case "ice_world": return 35.0f + (float)(Math.random() * 20.0f);
            case "lava_world": return 20.0f + (float)(Math.random() * 10.0f);
            case "iron_planet": return 30.0f + (float)(Math.random() * 15.0f);
            case "gas_dwarf": return 15.0f + (float)(Math.random() * 10.0f);
            default: return 30.0f + (float)(Math.random() * 20.0f);
        }
    }
    
    public void update(float deltaTime) {
        // Update all planets
        for (PlanetRenderer planet : planets) {
            planet.update(deltaTime);
        }
        
        // Update all nebulae
        for (NebulaRenderer nebula : nebulae) {
            nebula.update(deltaTime, System.currentTimeMillis() * 0.001f);
        }
    }
    
    public void render(Camera3D camera, float[] projectionMatrix, float elapsedTime) {
        // Render stars first (always visible)
        for (StarRenderer star : stars) {
            if (star.isInView(camera)) {
                star.render(camera, projectionMatrix, elapsedTime);
            }
        }
        
        // Render planets
        for (PlanetRenderer planet : planets) {
            if (planet.isInView(camera)) {
                planet.render(camera, projectionMatrix);
            }
        }
        
        // Render nebulae
        for (NebulaRenderer nebula : nebulae) {
            if (nebula.isInView(camera)) {
                nebula.render(camera, projectionMatrix, elapsedTime);
            }
        }
    }
    
    public boolean isInView(Camera3D camera) {
        float[] cameraPos = camera.getPosition();
        float dx = systemCenterX - cameraPos[0];
        float dy = systemCenterY - cameraPos[1];
        float dz = systemCenterZ - cameraPos[2];
        float distance = (float)Math.sqrt(dx*dx + dy*dy + dz*dz);
        
        return distance < systemRadius + 2000.0f; // Some margin for visibility
    }
    
    public void cleanup() {
        for (StarRenderer star : stars) {
            star.cleanup();
        }
        for (PlanetRenderer planet : planets) {
            planet.cleanup();
        }
        for (NebulaRenderer nebula : nebulae) {
            nebula.cleanup();
        }
    }
    
    // Getters
    public String getSystemName() {
        return systemName;
    }
    
    public ArrayList<StarRenderer> getStars() {
        return stars;
    }
    
    public ArrayList<PlanetRenderer> getPlanets() {
        return planets;
    }
    
    public ArrayList<NebulaRenderer> getNebulae() {
        return nebulae;
    }
    
    public float getDistanceToCamera(Camera3D camera) {
        float[] cameraPos = camera.getPosition();
        float dx = systemCenterX - cameraPos[0];
        float dy = systemCenterY - cameraPos[1];
        float dz = systemCenterZ - cameraPos[2];
        return (float)Math.sqrt(dx*dx + dy*dy + dz*dz);
    }
}
