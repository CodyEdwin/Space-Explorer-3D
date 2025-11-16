package com.spacegame.core;

import com.spacegame.util.Logger;
import com.spacegame.graphics.Model;
import com.spacegame.graphics.Texture;
import com.spacegame.graphics.Shader;
import com.spacegame.graphics.Material;
import com.spacegame.audio.SoundClip;
import com.spacegame.audio.Music;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipInputStream;

/**
 * Advanced asset management system for the 3D space exploration game
 * Handles loading, caching, and managing all game assets including:
 * - 3D models and meshes
 * - Textures and materials
 * - Shaders and programs
 * - Audio clips and music
 * - Configuration files
 * - Data files
 */
public class AssetManager {
    
    // Asset storage
    private final Map<String, Model> models;
    private final Map<String, Texture> textures;
    private final Map<String, Shader> shaders;
    private final Map<String, Material> materials;
    private final Map<String, SoundClip> soundClips;
    private final Map<String, Music> musicTracks;
    private final Map<String, String> textAssets;
    private final Map<String, byte[]> binaryAssets;
    private final Map<String, Object> gameData;
    
    // Asset metadata
    private final Map<String, AssetMetadata> assetMetadata;
    private final Set<String> loadedAssets;
    private final Set<String> failedLoads;
    
    // Configuration
    private boolean enableCaching;
    private boolean enableCompression;
    private boolean enableValidation;
    private int maxCacheSize;
    private long maxCacheMemory;
    
    // File paths
    private final String modelsPath = "assets/models/";
    private final String texturesPath = "assets/textures/";
    private final String shadersPath = "assets/shaders/";
    private final String materialsPath = "assets/materials/";
    private final String soundsPath = "assets/sounds/";
    private final String musicPath = "assets/music/";
    private final String dataPath = "assets/data/";
    private final String configsPath = "assets/configs/";
    
    // Package system
    private final Map<String, InputStream> assetPackages;
    private boolean usePackages;
    
    public AssetManager() {
        // Initialize storage
        this.models = new ConcurrentHashMap<>();
        this.textures = new ConcurrentHashMap<>();
        this.shaders = new ConcurrentHashMap<>();
        this.materials = new ConcurrentHashMap<>();
        this.soundClips = new ConcurrentHashMap<>();
        this.musicTracks = new ConcurrentHashMap<>();
        this.textAssets = new ConcurrentHashMap<>();
        this.binaryAssets = new ConcurrentHashMap<>();
        this.gameData = new ConcurrentHashMap<>();
        this.assetMetadata = new ConcurrentHashMap<>();
        this.loadedAssets = new HashSet<>();
        this.failedLoads = new HashSet<>();
        this.assetPackages = new ConcurrentHashMap<>();
        
        // Initialize configuration
        this.enableCaching = true;
        this.enableCompression = false;
        this.enableValidation = true;
        this.maxCacheSize = 1000;
        this.maxCacheMemory = 512 * 1024 * 1024; // 512MB
        this.usePackages = false;
        
        Logger.info("AssetManager", "Asset manager initialized with advanced caching");
    }
    
    /**
     * Load all game assets
     */
    public void loadAssets() {
        Logger.info("AssetManager", "Starting comprehensive asset loading...");
        
        long startTime = System.nanoTime();
        int assetsLoaded = 0;
        int assetsFailed = 0;
        
        try {
            // Load shaders first (required for rendering)
            assetsLoaded += loadShaders();
            
            // Load materials
            assetsLoaded += loadMaterials();
            
            // Load 3D models
            assetsLoaded += loadModels();
            
            // Load textures
            assetsLoaded += loadTextures();
            
            // Load sound effects
            assetsLoaded += loadSoundClips();
            
            // Load music
            assetsLoaded += loadMusic();
            
            // Load text assets
            assetsLoaded += loadTextAssets();
            
            // Load configuration files
            assetsLoaded += loadConfigurationFiles();
            
            // Load game data
            assetsLoaded += loadGameData();
            
            // Create procedural assets
            createProceduralAssets();
            
            long endTime = System.nanoTime();
            double loadTime = (endTime - startTime) / 1_000_000.0;
            
            Logger.info("AssetManager", String.format(
                "Asset loading complete: %d loaded, %d failed, %.2fms", 
                assetsLoaded, assetsFailed, loadTime
            ));
            
            // Log memory usage
            logMemoryUsage();
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Critical error during asset loading", e);
        }
    }
    
    private int loadShaders() {
        Logger.info("AssetManager", "Loading shader programs...");
        int loaded = 0;
        
        try {
            // Load vertex shaders
            loaded += loadShader("main", 
                shadersPath + "vertex.glsl", 
                shadersPath + "fragment.glsl");
            
            loaded += loadShader("particle", 
                shadersPath + "particle_vertex.glsl", 
                shadersPath + "particle_fragment.glsl");
            
            loaded += loadShader("ui", 
                shadersPath + "ui_vertex.glsl", 
                shadersPath + "ui_fragment.glsl");
            
            loaded += loadShader("skybox", 
                shadersPath + "skybox_vertex.glsl", 
                shadersPath + "skybox_fragment.glsl");
            
            // Create default shaders if files don't exist
            if (loaded == 0) {
                createDefaultShaders();
                loaded = 4;
            }
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error loading shaders", e);
        }
        
        return loaded;
    }
    
    private int loadMaterials() {
        Logger.info("AssetManager", "Loading materials...");
        int loaded = 0;
        
        try {
            // Create default materials
            Material defaultMaterial = new Material("default");
            defaultMaterial.setDiffuseColor(new Vector3f(0.8f, 0.8f, 0.8f));
            defaultMaterial.setSpecularColor(new Vector3f(0.1f, 0.1f, 0.1f));
            defaultMaterial.setShininess(32.0f);
            materials.put("default", defaultMaterial);
            loaded++;
            
            Material metalMaterial = new Material("metal");
            metalMaterial.setDiffuseColor(new Vector3f(0.6f, 0.6f, 0.7f));
            metalMaterial.setSpecularColor(new Vector3f(0.8f, 0.8f, 0.9f));
            metalMaterial.setShininess(64.0f);
            materials.put("metal", metalMaterial);
            loaded++;
            
            Material glassMaterial = new Material("glass");
            glassMaterial.setDiffuseColor(new Vector3f(0.9f, 0.9f, 1.0f));
            glassMaterial.setSpecularColor(new Vector3f(1.0f, 1.0f, 1.0f));
            glassMaterial.setShininess(128.0f);
            glassMaterial.setTransparency(0.8f);
            materials.put("glass", glassMaterial);
            loaded++;
            
            Material rockMaterial = new Material("rock");
            rockMaterial.setDiffuseColor(new Vector3f(0.4f, 0.35f, 0.3f));
            rockMaterial.setSpecularColor(new Vector3f(0.1f, 0.1f, 0.1f));
            rockMaterial.setShininess(8.0f);
            materials.put("rock", rockMaterial);
            loaded++;
            
            Material energyMaterial = new Material("energy");
            energyMaterial.setDiffuseColor(new Vector3f(0.1f, 0.8f, 1.0f));
            energyMaterial.setSpecularColor(new Vector3f(0.3f, 0.9f, 1.0f));
            energyMaterial.setShininess(256.0f);
            energyMaterial.setEmission(new Vector3f(0.1f, 0.5f, 1.0f));
            materials.put("energy", energyMaterial);
            loaded++;
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error loading materials", e);
        }
        
        return loaded;
    }
    
    private int loadModels() {
        Logger.info("AssetManager", "Loading 3D models...");
        int loaded = 0;
        
        try {
            // Create basic geometric models procedurally
            Model point = createPoint();
            models.put("point", point);
            loaded++;
            
            Model cube = createCube();
            models.put("cube", cube);
            loaded++;
            
            Model sphere = createSphere();
            models.put("sphere", sphere);
            loaded++;
            
            Model cylinder = createCylinder();
            models.put("cylinder", cylinder);
            loaded++;
            
            Model cone = createCone();
            models.put("cone", cone);
            loaded++;
            
            Model plane = createPlane();
            models.put("plane", plane);
            loaded++;
            
            // Create space-specific models
            Model ship = createShip();
            models.put("ship", ship);
            loaded++;
            
            Model asteroid = createAsteroid();
            models.put("asteroid", asteroid);
            loaded++;
            
            Model laserBolt = createLaserBolt();
            models.put("laser_bolt", laserBolt);
            loaded++;
            
            Model missile = createMissile();
            models.put("missile", missile);
            loaded++;
            
            Model planet = createPlanet();
            models.put("planet", planet);
            loaded++;
            
            Model star = createStar();
            models.put("star", star);
            loaded++;
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error loading models", e);
        }
        
        return loaded;
    }
    
    private int loadTextures() {
        Logger.info("AssetManager", "Loading textures...");
        int loaded = 0;
        
        try {
            // Create procedural textures
            Texture whiteTexture = createSolidTexture(new Vector3f(1, 1, 1));
            textures.put("white", whiteTexture);
            loaded++;
            
            Texture blackTexture = createSolidTexture(new Vector3f(0, 0, 0));
            textures.put("black", blackTexture);
            loaded++;
            
            Texture metalTexture = createMetalTexture();
            textures.put("metal", metalTexture);
            loaded++;
            
            Texture spaceTexture = createSpaceTexture();
            textures.put("space", spaceTexture);
            loaded++;
            
            Texture energyTexture = createEnergyTexture();
            textures.put("energy", energyTexture);
            loaded++;
            
            Texture rockTexture = createRockTexture();
            textures.put("rock", rockTexture);
            loaded++;
            
            Texture fireTexture = createFireTexture();
            textures.put("fire", fireTexture);
            loaded++;
            
            // Create UI textures
            Texture buttonTexture = createButtonTexture();
            textures.put("button", buttonTexture);
            loaded++;
            
            Texture hudTexture = createHUDTexture();
            textures.put("hud", hudTexture);
            loaded++;
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error loading textures", e);
        }
        
        return loaded;
    }
    
    private int loadSoundClips() {
        Logger.info("AssetManager", "Loading sound effects...");
        int loaded = 0;
        
        try {
            // Create synthetic sound clips
            SoundClip laserSound = createLaserSound();
            soundClips.put("laser", laserSound);
            loaded++;
            
            SoundClip explosionSound = createExplosionSound();
            soundClips.put("explosion", explosionSound);
            loaded++;
            
            SoundClip engineSound = createEngineSound();
            soundClips.put("engine", engineSound);
            loaded++;
            
            SoundClip hitSound = createHitSound();
            soundClips.put("hit", hitSound);
            loaded++;
            
            SoundClip powerupSound = createPowerupSound();
            soundClips.put("powerup", powerupSound);
            loaded++;
            
            SoundClip enemyHitSound = createEnemyHitSound();
            soundClips.put("enemy_hit", enemyHitSound);
            loaded++;
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error loading sound clips", e);
        }
        
        return loaded;
    }
    
    private int loadMusic() {
        Logger.info("AssetManager", "Loading music tracks...");
        int loaded = 0;
        
        try {
            // Create synthetic music tracks
            Music spaceTheme = createSpaceTheme();
            musicTracks.put("background", spaceTheme);
            loaded++;
            
            Music actionTheme = createActionTheme();
            musicTracks.put("action", actionTheme);
            loaded++;
            
            Music ambientTheme = createAmbientTheme();
            musicTracks.put("ambient", ambientTheme);
            loaded++;
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error loading music", e);
        }
        
        return loaded;
    }
    
    private int loadTextAssets() {
        Logger.info("AssetManager", "Loading text assets...");
        int loaded = 0;
        
        try {
            // Load game text
            textAssets.put("title", "3D Space Explorer");
            loaded++;
            
            textAssets.put("subtitle", "Ultimate Edition");
            loaded++;
            
            textAssets.put("play_button", "PLAY");
            loaded++;
            
            textAssets.put("settings_button", "SETTINGS");
            loaded++;
            
            textAssets.put("quit_button", "QUIT");
            loaded++;
            
            textAssets.put("pause_text", "PAUSED");
            loaded++;
            
            textAssets.put("game_over", "GAME OVER");
            loaded++;
            
            textAssets.put("victory", "VICTORY");
            loaded++;
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error loading text assets", e);
        }
        
        return loaded;
    }
    
    private int loadConfigurationFiles() {
        Logger.info("AssetManager", "Loading configuration files...");
        int loaded = 0;
        
        try {
            // Game configuration
            Properties gameConfig = new Properties();
            gameConfig.setProperty("max_asteroids", "100");
            gameConfig.setProperty("max_enemies", "20");
            gameConfig.setProperty("spawn_rate", "1.0");
            gameConfig.setProperty("difficulty", "1");
            gameConfig.setProperty("sound_volume", "0.8");
            gameConfig.setProperty("music_volume", "0.6");
            gameConfig.setProperty("graphics_quality", "high");
            gameConfig.setProperty("fps_limit", "60");
            
            gameData.put("game_config", gameConfig);
            loaded++;
            
            // Controls configuration
            Properties controlsConfig = new Properties();
            controlsConfig.setProperty("move_forward", "W");
            controlsConfig.setProperty("move_backward", "S");
            controlsConfig.setProperty("move_left", "A");
            controlsConfig.setProperty("move_right", "D");
            controlsConfig.setProperty("fire", "J");
            controlsConfig.setProperty("special_weapon", "K");
            controlsConfig.setProperty("boost", "L");
            controlsConfig.setProperty("pause", "P");
            
            gameData.put("controls_config", controlsConfig);
            loaded++;
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error loading configuration files", e);
        }
        
        return loaded;
    }
    
    private int loadGameData() {
        Logger.info("AssetManager", "Loading game data...");
        int loaded = 0;
        
        try {
            // Player statistics
            gameData.put("high_score", 0);
            gameData.put("total_playtime", 0L);
            gameData.put("asteroids_destroyed", 0);
            gameData.put("enemies_killed", 0);
            gameData.put("missions_completed", 0);
            gameData.put("unlocked_ships", Arrays.asList("starter"));
            
            // Achievement data
            Map<String, Object> achievements = new HashMap<>();
            achievements.put("first_kill", false);
            achievements.put("asteroid_hunter", false);
            achievements.put("ace_pilot", false);
            achievements.put("survivor", false);
            achievements.put("speed_demon", false);
            achievements.put("space_legend", false);
            
            gameData.put("achievements", achievements);
            loaded++;
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error loading game data", e);
        }
        
        return loaded;
    }
    
    private void createProceduralAssets() {
        Logger.info("AssetManager", "Creating procedural assets...");
        
        // Create dynamic environment assets
        createStarFieldData();
        createNebulaData();
        createAsteroidBeltData();
        
        Logger.info("AssetManager", "Procedural assets created successfully");
    }
    
    // Shader creation methods
    private int loadShader(String name, String vertexPath, String fragmentPath) {
        try {
            String vertexSource = loadTextAsset(vertexPath);
            String fragmentSource = loadTextAsset(fragmentPath);
            
            if (vertexSource != null && fragmentSource != null) {
                Shader shader = new Shader(name);
                shader.createFromSource(vertexSource, fragmentSource);
                shaders.put(name, shader);
                return 1;
            }
        } catch (Exception e) {
            Logger.warn("AssetManager", "Could not load shader: " + name);
        }
        return 0;
    }
    
    private void createDefaultShaders() {
        // Create basic shader programs
        String basicVertexShader = """
            #version 410 core
            layout (location = 0) in vec3 aPos;
            layout (location = 1) in vec3 aNormal;
            layout (location = 2) in vec2 aTexCoord;
            
            uniform mat4 model;
            uniform mat4 view;
            uniform mat4 projection;
            uniform vec3 lightPos;
            uniform vec3 viewPos;
            uniform vec3 lightColor;
            uniform vec3 objectColor;
            uniform float ambientStrength;
            uniform float specularStrength;
            uniform float shininess;
            uniform float transparency;
            uniform bool useLighting;
            uniform bool useTexture;
            uniform bool useEmission;
            uniform vec3 emissionColor;
            
            out vec3 FragPos;
            out vec3 Normal;
            out vec2 TexCoord;
            out vec3 LightingColor;
            out float Transparency;
            flat out float UseTexture;
            
            void main() {
                gl_Position = projection * view * model * vec4(aPos, 1.0);
                FragPos = (model * vec4(aPos, 1.0)).xyz;
                Normal = mat3(transpose(inverse(model))) * aNormal;
                TexCoord = aTexCoord;
                Transparency = transparency;
                UseTexture = useTexture ? 1.0 : 0.0;
                
                // Lighting calculation
                vec3 ambient = ambientStrength * lightColor;
                
                vec3 norm = normalize(Normal);
                vec3 lightDir = normalize(lightPos - FragPos);
                float diff = max(dot(norm, lightDir), 0.0);
                vec3 diffuse = diff * lightColor;
                
                vec3 viewDir = normalize(viewPos - FragPos);
                vec3 reflectDir = reflect(-lightDir, norm);
                float spec = pow(max(dot(viewDir, reflectDir), 0.0), shininess);
                vec3 specular = specularStrength * spec * lightColor;
                
                if (useLighting) {
                    LightingColor = ambient + diffuse + specular;
                } else {
                    LightingColor = vec3(1.0);
                }
                
                if (useEmission) {
                    LightingColor += emissionColor;
                }
            }
            """;
        
        String basicFragmentShader = """
            #version 410 core
            out vec4 FragColor;
            
            in vec3 FragPos;
            in vec3 Normal;
            in vec2 TexCoord;
            in vec3 LightingColor;
            in float Transparency;
            flat in float UseTexture;
            
            uniform sampler2D texture1;
            uniform vec3 objectColor;
            uniform bool useTransparency;
            
            void main() {
                vec4 texColor = (UseTexture > 0.5) ? texture(texture1, TexCoord) : vec4(objectColor, 1.0);
                vec4 finalColor = vec4(texColor.rgb * LightingColor, texColor.a);
                
                if (useTransparency) {
                    if (finalColor.a < 0.1) {
                        discard;
                    }
                }
                
                FragColor = finalColor;
            }
            """;
        
        try {
            Shader basicShader = new Shader("main");
            basicShader.createFromSource(basicVertexShader, basicFragmentShader);
            shaders.put("main", basicShader);
            
            // Create other default shaders with similar structure
            Shader particleShader = new Shader("particle");
            particleShader.createFromSource(basicVertexShader, basicFragmentShader);
            shaders.put("particle", particleShader);
            
            Shader uiShader = new Shader("ui");
            uiShader.createFromSource(basicVertexShader, basicFragmentShader);
            shaders.put("ui", uiShader);
            
            Shader skyboxShader = new Shader("skybox");
            skyboxShader.createFromSource(basicVertexShader, basicFragmentShader);
            shaders.put("skybox", skyboxShader);
            
        } catch (Exception e) {
            Logger.error("AssetManager", "Error creating default shaders", e);
        }
    }
    
    // Model creation methods
    private Model createCube() {
        Model cube = new Model("cube");
        float[] vertices = {
            // Front face
            -0.5f, -0.5f,  0.5f,  0.0f, 0.0f,  1.0f,
             0.5f, -0.5f,  0.5f,  0.0f, 0.0f,  1.0f,
             0.5f,  0.5f,  0.5f,  0.0f, 0.0f,  1.0f,
            -0.5f,  0.5f,  0.5f,  0.0f, 0.0f,  1.0f,
            
            // Back face
            -0.5f, -0.5f, -0.5f,  0.0f, 0.0f, -1.0f,
            -0.5f,  0.5f, -0.5f,  0.0f, 0.0f, -1.0f,
             0.5f,  0.5f, -0.5f,  0.0f, 0.0f, -1.0f,
             0.5f, -0.5f, -0.5f,  0.0f, 0.0f, -1.0f,
            
            // Top face
            -0.5f,  0.5f,  0.5f,  0.0f, 1.0f,  0.0f,
             0.5f,  0.5f,  0.5f,  0.0f, 1.0f,  0.0f,
             0.5f,  0.5f, -0.5f,  0.0f, 1.0f,  0.0f,
            -0.5f,  0.5f, -0.5f,  0.0f, 1.0f,  0.0f,
            
            // Bottom face
            -0.5f, -0.5f,  0.5f,  0.0f, -1.0f,  0.0f,
            -0.5f, -0.5f, -0.5f,  0.0f, -1.0f,  0.0f,
             0.5f, -0.5f, -0.5f,  0.0f, -1.0f,  0.0f,
             0.5f, -0.5f,  0.5f,  0.0f, -1.0f,  0.0f,
            
            // Right face
             0.5f, -0.5f,  0.5f,  1.0f, 0.0f,  0.0f,
             0.5f, -0.5f, -0.5f,  1.0f, 0.0f,  0.0f,
             0.5f,  0.5f, -0.5f,  1.0f, 0.0f,  0.0f,
             0.5f,  0.5f,  0.5f,  1.0f, 0.0f,  0.0f,
            
            // Left face
            -0.5f, -0.5f,  0.5f, -1.0f, 0.0f,  0.0f,
            -0.5f,  0.5f,  0.5f, -1.0f, 0.0f,  0.0f,
            -0.5f,  0.5f, -0.5f, -1.0f, 0.0f,  0.0f,
            -0.5f, -0.5f, -0.5f, -1.0f, 0.0f,  0.0f,
        };
        
        int[] indices = {
            0,  1,  2,  2,  3,  0,  // Front
            4,  5,  6,  6,  7,  4,  // Back
            8,  9, 10, 10, 11,  8,  // Top
            12, 13, 14, 14, 15, 12, // Bottom
            16, 17, 18, 18, 19, 16, // Right
            20, 21, 22, 22, 23, 20, // Left
        };
        
        cube.createFromArrays(vertices, indices);
        return cube;
    }
    
    private Model createPoint() {
        Model point = new Model("point");
        float[] vertices = {
            // Simple quad for point/particle rendering
            // Position        // Normal
            -0.5f, -0.5f,  0.0f,  0.0f, 0.0f,  1.0f,  // Bottom-left
             0.5f, -0.5f,  0.0f,  0.0f, 0.0f,  1.0f,  // Bottom-right
             0.5f,  0.5f,  0.0f,  0.0f, 0.0f,  1.0f,  // Top-right
            -0.5f,  0.5f,  0.0f,  0.0f, 0.0f,  1.0f,  // Top-left
        };
        
        int[] indices = {
            0, 1, 2, 2, 3, 0  // Single quad
        };
        
        point.createFromArrays(vertices, indices);
        return point;
    }
    
    private Model createSphere() {
        Model sphere = new Model("sphere");
        // Create a basic sphere (21x21 vertices, 8 floats per vertex)
        int latitudeSegments = 21;
        int longitudeSegments = 21;
        int totalVertices = latitudeSegments * longitudeSegments; // 441 vertices
        float[] vertices = new float[totalVertices * 8]; // 3 pos + 3 normal + 2 uv = 8 floats per vertex
        int[] indices = new int[(latitudeSegments - 1) * (longitudeSegments - 1) * 6]; // Triangles
        
        // Generate sphere vertices and indices
        int vertexIndex = 0;
        for (int lat = 0; lat <= 20; lat++) {
            float theta = (float) (lat * Math.PI / 20);
            float sinTheta = (float) Math.sin(theta);
            float cosTheta = (float) Math.cos(theta);
            
            for (int lon = 0; lon <= 20; lon++) {
                float phi = (float) (lon * 2 * Math.PI / 20);
                float sinPhi = (float) Math.sin(phi);
                float cosPhi = (float) Math.cos(phi);
                
                float x = cosPhi * sinTheta;
                float y = cosTheta;
                float z = sinPhi * sinTheta;
                
                vertices[vertexIndex++] = x * 0.5f; // Position
                vertices[vertexIndex++] = y * 0.5f;
                vertices[vertexIndex++] = z * 0.5f;
                
                vertices[vertexIndex++] = x; // Normal
                vertices[vertexIndex++] = y;
                vertices[vertexIndex++] = z;
                
                vertices[vertexIndex++] = (float) lon / 20; // UV
                vertices[vertexIndex++] = (float) lat / 20;
            }
        }
        
        // Generate indices
        int indexIndex = 0;
        for (int lat = 0; lat < 20; lat++) {
            for (int lon = 0; lon < 20; lon++) {
                int first = lat * 21 + lon;
                int second = first + 21;
                
                indices[indexIndex++] = first;
                indices[indexIndex++] = second;
                indices[indexIndex++] = first + 1;
                
                indices[indexIndex++] = second;
                indices[indexIndex++] = second + 1;
                indices[indexIndex++] = first + 1;
            }
        }
        
        sphere.createFromArrays(vertices, indices);
        return sphere;
    }
    
    private Model createCylinder() {
        Model cylinder = new Model("cylinder");
        // Simplified cylinder creation
        cylinder.setVertices(new float[]{
            // Top center
            0, 0.5f, 0, 0, 1, 0, 0.5f, 0.5f,
            // Top circle
            0.5f, 0.5f, 0, 0, 1, 0, 1, 0.5f,
            // Bottom center
            0, -0.5f, 0, 0, -1, 0, 0.5f, 0.5f,
            // Bottom circle
            0.5f, -0.5f, 0, 0, -1, 0, 1, 0.5f
        });
        cylinder.setIndices(new int[]{0, 1, 2, 2, 1, 3});
        return cylinder;
    }
    
    private Model createCone() {
        Model cone = new Model("cone");
        // Simplified cone creation
        cone.setVertices(new float[]{
            0, 1, 0, 0, 1, 0, 0.5f, 0.5f,
            -0.5f, -0.5f, 0, 0, 0, 1, 0, 1,
            0.5f, -0.5f, 0, 0, 0, 1, 1, 1
        });
        cone.setIndices(new int[]{0, 1, 2});
        return cone;
    }
    
    private Model createPlane() {
        Model plane = new Model("plane");
        float[] vertices = {
            -1.0f, 0.0f, -1.0f,  0.0f, 1.0f, 0.0f,  0.0f, 0.0f,
             1.0f, 0.0f, -1.0f,  0.0f, 1.0f, 0.0f,  1.0f, 0.0f,
             1.0f, 0.0f,  1.0f,  0.0f, 1.0f, 0.0f,  1.0f, 1.0f,
            -1.0f, 0.0f,  1.0f,  0.0f, 1.0f, 0.0f,  0.0f, 1.0f,
        };
        int[] indices = {0, 1, 2, 0, 2, 3};
        plane.createFromArrays(vertices, indices);
        return plane;
    }
    
    private Model createShip() {
        Model ship = new Model("ship");
        // Create a simple spaceship shape
        float[] vertices = {
            // Nose cone
            0, 0, 1,  0, 0, 1,  0.5f, 0.5f,
            0.2f, -0.2f, 0.8f,  0, 0, 1,  0, 0,
            0.2f, 0.2f, 0.8f,  0, 0, 1,  1, 0,
            
            // Body
            0.2f, -0.2f, 0.8f,  0, 0, 1,  0, 0,
            0.2f, 0.2f, 0.8f,  0, 0, 1,  1, 0,
            -0.5f, -0.2f, 0,  0, 0, 1,  0, 1,
            -0.5f, 0.2f, 0,  0, 0, 1,  1, 1,
            
            // Wings
            -0.5f, -0.2f, 0,  0, 0, 1,  0, 1,
            -0.5f, 0.2f, 0,  0, 0, 1,  1, 1,
            -0.8f, -0.4f, 0.2f,  0, 0, 1,  0, 0,
            -0.8f, 0.4f, 0.2f,  0, 0, 1,  1, 0,
        };
        int[] indices = {
            0, 1, 2,  1, 3, 4,  3, 5, 6,
            7, 8, 9,  8, 7, 10,  9, 11, 8
        };
        ship.createFromArrays(vertices, indices);
        return ship;
    }
    
    private Model createAsteroid() {
        Model asteroid = new Model("asteroid");
        // Create an irregular rock shape
        float[] vertices = {
            0, 0.3f, 0.2f,  0, 1, 0,  0.5f, 0.5f,
            0.4f, 0, 0.1f,  1, 0, 0,  1, 0.5f,
            0.2f, -0.2f, 0.3f,  0, 0, 1,  0.5f, 1,
            -0.3f, 0, 0.1f,  -1, 0, 0,  0, 0.5f,
            0.1f, 0.1f, -0.2f,  0, 1, 0,  0.5f, 0.5f,
            0, -0.1f, -0.1f,  0, -1, 0,  0.5f, 0.5f,
        };
        int[] indices = {0, 1, 2,  2, 3, 0,  0, 3, 4,  4, 1, 0,  1, 4, 5,  3, 5, 2,  5, 1, 2,  4, 3, 0};
        asteroid.createFromArrays(vertices, indices);
        return asteroid;
    }
    
    private Model createLaserBolt() {
        Model laserBolt = new Model("laser_bolt");
        // Create a thin cylinder for laser bolts
        laserBolt.setVertices(new float[]{
            0, 0.05f, 0,  0, 0, 1,  0.5f, 0,
            0.1f, 0.05f, 0,  1, 0, 0,  1, 0,
            0, -0.05f, 1,  0, 0, 1,  0.5f, 1,
            0.1f, -0.05f, 1,  1, 0, 0,  1, 1
        });
        laserBolt.setIndices(new int[]{0, 1, 2, 2, 1, 3});
        return laserBolt;
    }
    
    private Model createMissile() {
        Model missile = new Model("missile");
        // Create a missile shape
        float[] vertices = {
            0, 0, 0.3f,  0, 1, 0,  0.5f, 0,
            0.1f, 0, 0.3f,  1, 0, 0,  1, 0,
            0, -0.1f, 0.3f,  0, -1, 0,  0.5f, 0,
            0, 0, -0.3f,  0, 1, 0,  0.5f, 1,
            0.1f, 0, -0.3f,  1, 0, 0,  1, 1,
            0, -0.1f, -0.3f,  0, -1, 0,  0.5f, 1,
        };
        int[] indices = {
            0, 1, 2,  1, 4, 5,  2, 5, 3,  3, 0, 2,
            0, 1, 4,  1, 4, 5,  5, 2, 3,  3, 0, 2
        };
        missile.createFromArrays(vertices, indices);
        return missile;
    }
    
    private Model createPlanet() {
        Model planet = new Model("planet");
        // Create a large sphere for planets
        float[] vertices = new float[10000]; // Placeholder
        int[] indices = new int[15000]; // Placeholder
        
        // Use sphere generation logic but scaled up
        planet.createFromArrays(vertices, indices);
        return planet;
    }
    
    private Model createStar() {
        Model star = new Model("star");
        // Create a simple point-like object
        star.setVertices(new float[]{
            0, 0, 0,  0, 0, 1,  0.5f, 0.5f
        });
        star.setIndices(new int[]{0});
        return star;
    }
    
    // Texture creation methods
    private Texture createSolidTexture(Vector3f color) {
        return new Texture("solid_" + color.toString(), 1, 1, new byte[]{
            (byte) (color.x * 255),
            (byte) (color.y * 255),
            (byte) (color.z * 255),
            (byte) 255
        });
    }
    
    private Texture createMetalTexture() {
        // Create a procedural metal texture
        byte[] data = new byte[256 * 256 * 4];
        for (int i = 0; i < data.length; i += 4) {
            float noise = (float) Math.random() * 0.3f + 0.6f;
            data[i] = (byte) (noise * 200);     // Red
            data[i + 1] = (byte) (noise * 200); // Green
            data[i + 2] = (byte) (noise * 210); // Blue
            data[i + 3] = (byte) 255;           // Alpha
        }
        return new Texture("metal", 256, 256, data);
    }
    
    private Texture createSpaceTexture() {
        // Create a starfield texture
        byte[] data = new byte[512 * 512 * 4];
        for (int i = 0; i < data.length; i += 4) {
            if (Math.random() < 0.01) {
                // Star pixel
                data[i] = (byte) 255;     // White
                data[i + 1] = (byte) 255;
                data[i + 2] = (byte) 255;
                data[i + 3] = (byte) 255;
            } else {
                // Space background
                data[i] = 5;              // Very dark blue
                data[i + 1] = (byte) 10;
                data[i + 2] = (byte) 25;
                data[i + 3] = (byte) 255;
            }
        }
        return new Texture("space", 512, 512, data);
    }
    
    private Texture createEnergyTexture() {
        // Create a glowing energy texture
        byte[] data = new byte[128 * 128 * 4];
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                float dx = (x - 64) / 64.0f;
                float dy = (y - 64) / 64.0f;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                float intensity = Math.max(0, 1.0f - dist);
                
                int i = (y * 128 + x) * 4;
                data[i] = (byte) (50 * intensity);      // Blue
                data[i + 1] = (byte) (200 * intensity); // Green
                data[i + 2] = (byte) 255;               // Full blue
                data[i + 3] = (byte) (255 * intensity); // Alpha
            }
        }
        return new Texture("energy", 128, 128, data);
    }
    
    private Texture createRockTexture() {
        // Create a rocky surface texture
        byte[] data = new byte[256 * 256 * 4];
        for (int i = 0; i < data.length; i += 4) {
            float noise = (float) Math.random();
            float brown = 80 + noise * 40;
            data[i] = (byte) brown;      // Red
            data[i + 1] = (byte) (brown * 0.8f); // Green
            data[i + 2] = (byte) (brown * 0.6f); // Blue
            data[i + 3] = (byte) 255;    // Alpha
        }
        return new Texture("rock", 256, 256, data);
    }
    
    private Texture createFireTexture() {
        // Create a fire/explosion texture
        byte[] data = new byte[128 * 128 * 4];
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                float dx = (x - 64) / 64.0f;
                float dy = (y - 64) / 64.0f;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                float intensity = Math.max(0, 1.0f - dist);
                
                int i = (y * 128 + x) * 4;
                data[i] = (byte) (255 * intensity);     // Red
                data[i + 1] = (byte) (150 * intensity); // Orange
                data[i + 2] = (byte) (50 * intensity);  // Yellow
                data[i + 3] = (byte) (255 * intensity); // Alpha
            }
        }
        return new Texture("fire", 128, 128, data);
    }
    
    private Texture createButtonTexture() {
        // Create a UI button texture
        byte[] data = new byte[256 * 64 * 4];
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 256; x++) {
                float border = Math.min(Math.min(x, 255 - x), Math.min(y, 63 - y));
                float intensity = border < 5 ? 0.8f : 0.3f;
                
                int i = (y * 256 + x) * 4;
                data[i] = (byte) (50 * intensity);      // Dark gray
                data[i + 1] = (byte) (50 * intensity);
                data[i + 2] = (byte) (50 * intensity);
                data[i + 3] = (byte) 255;
            }
        }
        return new Texture("button", 256, 64, data);
    }
    
    private Texture createHUDTexture() {
        // Create a HUD crosshair texture
        byte[] data = new byte[64 * 64 * 4];
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int i = (y * 64 + x) * 4;
                int centerX = 32, centerY = 32;
                float dist = (float) Math.sqrt((x - centerX) * (x - centerX) + (y - centerY) * (y - centerY));
                
                if (dist < 2 || Math.abs(x - centerX) < 1 || Math.abs(y - centerY) < 1) {
                    data[i] = (byte) 255;     // White
                    data[i + 1] = (byte) 255;
                    data[i + 2] = (byte) 255;
                    data[i + 3] = (byte) 255;
                } else {
                    data[i] = (byte) 0;       // Transparent
                    data[i + 1] = (byte) 0;
                    data[i + 2] = (byte) 0;
                    data[i + 3] = 0;
                }
            }
        }
        return new Texture("hud", 64, 64, data);
    }
    
    // Audio creation methods
    private SoundClip createLaserSound() {
        // Create a synthetic laser sound
        return new SoundClip("laser", generateTone(440, 0.1f, 44100, 0.3f));
    }
    
    private SoundClip createExplosionSound() {
        // Create a synthetic explosion sound
        return new SoundClip("explosion", generateNoise(0.5f, 44100));
    }
    
    private SoundClip createEngineSound() {
        // Create a synthetic engine sound
        return new SoundClip("engine", generateEngineHum(110, 44100));
    }
    
    private SoundClip createHitSound() {
        // Create a hit sound
        return new SoundClip("hit", generateTone(220, 0.05f, 44100, 0.7f));
    }
    
    private SoundClip createPowerupSound() {
        // Create a powerup sound
        return new SoundClip("powerup", generatePowerupSound(44100));
    }
    
    private SoundClip createEnemyHitSound() {
        // Create enemy hit sound
        return new SoundClip("enemy_hit", generateTone(330, 0.08f, 44100, 0.5f));
    }
    
    // Music creation methods
    private Music createSpaceTheme() {
        // Create a space ambient theme
        return new Music("background", generateAmbientTheme(44100));
    }
    
    private Music createActionTheme() {
        // Create an action theme
        return new Music("action", generateActionTheme(44100));
    }
    
    private Music createAmbientTheme() {
        // Create an ambient theme
        return new Music("ambient", generateAmbientTheme(44100));
    }
    
    // Procedural data creation
    private void createStarFieldData() {
        List<Vector3f> starPositions = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            starPositions.add(new Vector3f(
                (float) (Math.random() * 2000 - 1000),
                (float) (Math.random() * 2000 - 1000),
                (float) (Math.random() * 2000 - 1000)
            ));
        }
        gameData.put("star_field", starPositions);
    }
    
    private void createNebulaData() {
        List<Vector3f> nebulaPoints = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            nebulaPoints.add(new Vector3f(
                (float) (Math.random() * 500 - 250),
                (float) (Math.random() * 500 - 250),
                (float) (Math.random() * 500 - 250)
            ));
        }
        gameData.put("nebula_points", nebulaPoints);
    }
    
    private void createAsteroidBeltData() {
        List<Vector3f> beltPositions = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            float angle = (float) (Math.random() * Math.PI * 2);
            float radius = 80 + (float) (Math.random() * 20);
            float height = (float) (Math.random() * 20 - 10);
            beltPositions.add(new Vector3f(
                (float) Math.cos(angle) * radius,
                height,
                (float) Math.sin(angle) * radius
            ));
        }
        gameData.put("asteroid_belt", beltPositions);
    }
    
    // Audio generation helper methods
    private byte[] generateTone(float frequency, float duration, int sampleRate, float amplitude) {
        int samples = (int) (duration * sampleRate);
        byte[] data = new byte[samples];
        
        for (int i = 0; i < samples; i++) {
            float t = (float) i / sampleRate;
            float value = (float) Math.sin(2 * Math.PI * frequency * t) * amplitude;
            data[i] = (byte) (value * 127);
        }
        
        return data;
    }
    
    private byte[] generateNoise(float duration, int sampleRate) {
        int samples = (int) (duration * sampleRate);
        byte[] data = new byte[samples];
        
        for (int i = 0; i < samples; i++) {
            float t = (float) i / sampleRate;
            float decay = Math.max(0, 1.0f - t / duration);
            float value = ((float) Math.random() - 0.5f) * 2 * decay;
            data[i] = (byte) (value * 127);
        }
        
        return data;
    }
    
    private byte[] generateEngineHum(float frequency, int sampleRate) {
        int samples = sampleRate; // 1 second
        byte[] data = new byte[samples];
        
        for (int i = 0; i < samples; i++) {
            float t = (float) i / sampleRate;
            float value = ((float) Math.sin(2 * Math.PI * frequency * t) + 
                          (float) Math.sin(2 * Math.PI * frequency * 0.5f * t)) * 0.3f;
            data[i] = (byte) (value * 127);
        }
        
        return data;
    }
    
    private byte[] generatePowerupSound(int sampleRate) {
        int samples = sampleRate; // 1 second
        byte[] data = new byte[samples];
        
        for (int i = 0; i < samples; i++) {
            float t = (float) i / sampleRate;
            float frequency = 220 + 440 * t;
            float value = (float) Math.sin(2 * Math.PI * frequency * t) * (1.0f - t);
            data[i] = (byte) (value * 127);
        }
        
        return data;
    }
    
    private byte[] generateAmbientTheme(int sampleRate) {
        int samples = sampleRate * 10; // 10 seconds
        byte[] data = new byte[samples];
        
        for (int i = 0; i < samples; i++) {
            float t = (float) i / sampleRate;
            float value = ((float) Math.sin(2 * Math.PI * 55 * t) * 0.1f +
                          (float) Math.sin(2 * Math.PI * 82.5f * t) * 0.08f +
                          (float) Math.sin(2 * Math.PI * 110 * t) * 0.06f) * 0.5f;
            data[i] = (byte) (value * 127);
        }
        
        return data;
    }
    
    private byte[] generateActionTheme(int sampleRate) {
        int samples = sampleRate * 15; // 15 seconds
        byte[] data = new byte[samples];
        
        for (int i = 0; i < samples; i++) {
            float t = (float) i / sampleRate;
            float value = ((float) Math.sin(2 * Math.PI * 220 * t) * 0.3f +
                          (float) Math.sin(2 * Math.PI * 330 * t) * 0.25f +
                          (float) Math.sin(2 * Math.PI * 440 * t) * 0.2f) * 0.4f;
            data[i] = (byte) (value * 127);
        }
        
        return data;
    }
    
    // Utility methods
    private String loadTextAsset(String path) {
        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream(path);
            if (is != null) {
                return new String(is.readAllBytes());
            }
        } catch (Exception e) {
            Logger.debug("AssetManager", "Could not load text asset: " + path);
        }
        return null;
    }
    
    private void logMemoryUsage() {
        // Estimate memory usage of loaded assets
        long estimatedMemory = 0;
        for (Model model : models.values()) {
            estimatedMemory += model.getVertexCount() * 3 * 4; // float size
        }
        for (Texture texture : textures.values()) {
            estimatedMemory += texture.getWidth() * texture.getHeight() * 4;
        }
        for (SoundClip clip : soundClips.values()) {
            estimatedMemory += clip.getData().length;
        }
        
        Logger.info("AssetManager", String.format("Estimated asset memory usage: %.2f MB", estimatedMemory / (1024.0 * 1024.0)));
    }
    
    // Public access methods
    public Model getModel(String name) {
        return models.get(name);
    }
    
    public Texture getTexture(String name) {
        return textures.get(name);
    }
    
    public Shader getShader(String name) {
        return shaders.get(name);
    }
    
    public Material getMaterial(String name) {
        return materials.get(name);
    }
    
    public SoundClip getSoundClip(String name) {
        return soundClips.get(name);
    }
    
    public Music getMusic(String name) {
        return musicTracks.get(name);
    }
    
    public String getText(String key) {
        return textAssets.get(key);
    }
    
    public Object getGameData(String key) {
        return gameData.get(key);
    }
    
    public boolean hasAsset(String name) {
        return loadedAssets.contains(name);
    }
    
    public void reloadAsset(String name) {
        Logger.info("AssetManager", "Reloading asset: " + name);
        // Implementation for asset reloading
    }
    
    public void unloadAsset(String name) {
        loadedAssets.remove(name);
        failedLoads.remove(name);
        
        // Remove from all maps
        models.remove(name);
        textures.remove(name);
        shaders.remove(name);
        materials.remove(name);
        soundClips.remove(name);
        musicTracks.remove(name);
        textAssets.remove(name);
        binaryAssets.remove(name);
        gameData.remove(name);
        assetMetadata.remove(name);
        
        Logger.debug("AssetManager", "Unloaded asset: " + name);
    }
    
    public void cleanup() {
        Logger.info("AssetManager", "Cleaning up assets...");
        
        // Clean up OpenGL resources
        for (Shader shader : shaders.values()) {
            if (shader != null) shader.cleanup();
        }
        for (Texture texture : textures.values()) {
            if (texture != null) texture.cleanup();
        }
        for (Model model : models.values()) {
            if (model != null) model.cleanup();
        }
        
        // Clear all collections
        models.clear();
        textures.clear();
        shaders.clear();
        materials.clear();
        soundClips.clear();
        musicTracks.clear();
        textAssets.clear();
        binaryAssets.clear();
        gameData.clear();
        assetMetadata.clear();
        loadedAssets.clear();
        failedLoads.clear();
        assetPackages.clear();
        
        Logger.info("AssetManager", "Asset cleanup complete");
    }
    
    // Asset metadata class
    private static class AssetMetadata {
        private final String name;
        private final long loadTime;
        private final int size;
        private final String type;
        
        public AssetMetadata(String name, long loadTime, int size, String type) {
            this.name = name;
            this.loadTime = loadTime;
            this.size = size;
            this.type = type;
        }
        
        public String getName() { return name; }
        public long getLoadTime() { return loadTime; }
        public int getSize() { return size; }
        public String getType() { return type; }
    }
}