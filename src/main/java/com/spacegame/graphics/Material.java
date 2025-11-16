package com.spacegame.graphics;

import com.spacegame.util.Logger;
import org.joml.Vector3f;
import org.joml.Vector4f;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.*;

/**
 * Advanced material class supporting:
 * - PBR (Physically Based Rendering) properties
 * - Multiple texture maps
 * - Custom shader parameters
 * - Animation support
 * - Material blending modes
 * - Material instancing
 */
public class Material {
    
    // Material identification
    private final String name;
    private int id;
    
    // PBR Properties
    private Vector3f albedoColor;
    private float metallic;
    private float roughness;
    private Vector3f emission;
    private float emissionStrength;
    
    // Traditional properties
    private Vector3f diffuseColor;
    private Vector3f specularColor;
    private float shininess;
    private float transparency;
    private boolean transparent;
    
    // Texture maps
    private Texture albedoMap;
    private Texture normalMap;
    private Texture metallicMap;
    private Texture roughnessMap;
    private Texture aoMap;
    private Texture emissionMap;
    private Texture heightMap;
    private Texture detailMap;
    
    // Shader uniforms
    private final java.util.Map<String, Object> customUniforms;
    
    // Material states
    private boolean cullBack;
    private boolean depthTest;
    private boolean depthWrite;
    private boolean blendMode;
    private int blendSrc;
    private int blendDst;
    
    // Animation properties
    private float animationTime;
    private float animationSpeed;
    private boolean animated;
    
    // Material variations
    private java.util.List<Material> variations;
    private int currentVariation;
    
    // Instancing support
    private boolean instanced;
    private int instanceCount;
    private java.util.List<MaterialInstance> instances;
    
    // Statistics
    private long lastUsed;
    private int renderCount;
    
    public Material(String name) {
        this.name = name;
        this.id = hashCode();
        
        // Initialize PBR properties
        this.albedoColor = new Vector3f(0.8f, 0.8f, 0.8f);
        this.metallic = 0.0f;
        this.roughness = 0.5f;
        this.emission = new Vector3f(0.0f, 0.0f, 0.0f);
        this.emissionStrength = 1.0f;
        
        // Initialize traditional properties
        this.diffuseColor = new Vector3f(0.8f, 0.8f, 0.8f);
        this.specularColor = new Vector3f(0.1f, 0.1f, 0.1f);
        this.shininess = 32.0f;
        this.transparency = 1.0f;
        this.transparent = false;
        
        // Initialize texture references
        this.albedoMap = null;
        this.normalMap = null;
        this.metallicMap = null;
        this.roughnessMap = null;
        this.aoMap = null;
        this.emissionMap = null;
        this.heightMap = null;
        this.detailMap = null;
        
        // Initialize shader uniforms
        this.customUniforms = new java.util.HashMap<>();
        
        // Initialize states
        this.cullBack = true;
        this.depthTest = true;
        this.depthWrite = true;
        this.blendMode = false;
        this.blendSrc = GL_SRC_ALPHA;
        this.blendDst = GL_ONE_MINUS_SRC_ALPHA;
        
        // Initialize animation
        this.animationTime = 0.0f;
        this.animationSpeed = 1.0f;
        this.animated = false;
        
        // Initialize variations
        this.variations = new java.util.ArrayList<>();
        this.currentVariation = 0;
        
        // Initialize instancing
        this.instanced = false;
        this.instanceCount = 0;
        this.instances = new java.util.ArrayList<>();
        
        // Initialize statistics
        this.lastUsed = System.currentTimeMillis();
        this.renderCount = 0;
        
        Logger.debug("Material", "Created material: " + name);
    }
    
    // PBR Material Properties
    public void setAlbedoColor(Vector3f color) {
        this.albedoColor.set(color);
        this.diffuseColor.set(color);
    }
    
    public void setAlbedoColor(float r, float g, float b) {
        this.albedoColor.set(r, g, b);
        this.diffuseColor.set(r, g, b);
    }
    
    public void setMetallic(float metallic) {
        this.metallic = Math.max(0.0f, Math.min(1.0f, metallic));
    }
    
    public void setRoughness(float roughness) {
        this.roughness = Math.max(0.0f, Math.min(1.0f, roughness));
    }
    
    public void setEmission(Vector3f emission) {
        this.emission.set(emission);
    }
    
    public void setEmission(Vector3f emission, float strength) {
        this.emission.set(emission);
        this.emissionStrength = Math.max(0.0f, strength);
    }
    
    public void setEmissionColor(Vector3f emission) {
        this.emission.set(emission);
    }
    
    // Traditional Material Properties
    public void setDiffuseColor(Vector3f color) {
        this.diffuseColor.set(color);
        this.albedoColor.set(color);
    }
    
    public void setDiffuseColor(float r, float g, float b) {
        this.diffuseColor.set(r, g, b);
        this.albedoColor.set(r, g, b);
    }
    
    public void setSpecularColor(Vector3f color) {
        this.specularColor.set(color);
    }
    
    public void setSpecularColor(float r, float g, float b) {
        this.specularColor.set(r, g, b);
    }
    
    public void setShininess(float shininess) {
        this.shininess = Math.max(0.0f, shininess);
    }
    
    public void setTransparency(float transparency) {
        this.transparency = Math.max(0.0f, Math.min(1.0f, transparency));
        this.transparent = this.transparency < 1.0f;
    }
    
    // Texture Map Management
    public void setAlbedoMap(Texture texture) {
        this.albedoMap = texture;
    }
    
    public void setNormalMap(Texture texture) {
        this.normalMap = texture;
    }
    
    public void setMetallicMap(Texture texture) {
        this.metallicMap = texture;
    }
    
    public void setRoughnessMap(Texture texture) {
        this.roughnessMap = texture;
    }
    
    public void setAOMap(Texture texture) {
        this.aoMap = texture;
    }
    
    public void setEmissionMap(Texture texture) {
        this.emissionMap = texture;
    }
    
    public void setHeightMap(Texture texture) {
        this.heightMap = texture;
    }
    
    public void setDetailMap(Texture texture) {
        this.detailMap = texture;
    }
    
    // Custom Shader Uniforms
    public void setUniform(String name, float value) {
        customUniforms.put(name, value);
    }
    
    public void setUniform(String name, int value) {
        customUniforms.put(name, value);
    }
    
    public void setUniform(String name, boolean value) {
        customUniforms.put(name, value);
    }
    
    public void setUniform(String name, Vector3f value) {
        customUniforms.put(name, value);
    }
    
    public void setUniform(String name, Vector4f value) {
        customUniforms.put(name, value);
    }
    
    public Object getUniform(String name) {
        return customUniforms.get(name);
    }
    
    public void removeUniform(String name) {
        customUniforms.remove(name);
    }
    
    // Material States
    public void setCullBack(boolean cullBack) {
        this.cullBack = cullBack;
    }
    
    public void setDepthTest(boolean depthTest) {
        this.depthTest = depthTest;
    }
    
    public void setDepthWrite(boolean depthWrite) {
        this.depthWrite = depthWrite;
    }
    
    public void setBlending(boolean enabled) {
        this.blendMode = enabled;
        this.transparent = enabled;
    }
    
    public void setBlendFunction(int src, int dst) {
        this.blendSrc = src;
        this.blendDst = dst;
    }
    
    // Animation Support
    public void setAnimated(boolean animated) {
        this.animated = animated;
    }
    
    public void updateAnimation(float deltaTime) {
        if (animated) {
            animationTime += deltaTime * animationSpeed;
        }
    }
    
    public void setAnimationSpeed(float speed) {
        this.animationSpeed = Math.max(0.0f, speed);
    }
    
    // Material Variations
    public void addVariation(Material material) {
        variations.add(material);
    }
    
    public void setVariation(int index) {
        if (index >= 0 && index < variations.size()) {
            this.currentVariation = index;
        }
    }
    
    public void nextVariation() {
        if (!variations.isEmpty()) {
            currentVariation = (currentVariation + 1) % variations.size();
        }
    }
    
    public Material getCurrentVariation() {
        if (currentVariation < variations.size()) {
            return variations.get(currentVariation);
        }
        return this;
    }
    
    // Instancing Support
    public void enableInstancing(int count) {
        this.instanced = true;
        this.instanceCount = count;
        this.instances.clear();
    }
    
    public void addInstance(MaterialInstance instance) {
        if (instanced) {
            instances.add(instance);
        }
    }
    
    public void clearInstances() {
        instances.clear();
        instanced = false;
    }
    
    // Material Operations
    public Material clone() {
        Material cloned = new Material(name + "_clone");
        
        // Copy properties
        cloned.albedoColor.set(albedoColor);
        cloned.metallic = metallic;
        cloned.roughness = roughness;
        cloned.emission.set(emission);
        cloned.emissionStrength = emissionStrength;
        
        cloned.diffuseColor.set(diffuseColor);
        cloned.specularColor.set(specularColor);
        cloned.shininess = shininess;
        cloned.transparency = transparency;
        cloned.transparent = transparent;
        
        // Copy texture references
        cloned.albedoMap = albedoMap;
        cloned.normalMap = normalMap;
        cloned.metallicMap = metallicMap;
        cloned.roughnessMap = roughnessMap;
        cloned.aoMap = aoMap;
        cloned.emissionMap = emissionMap;
        cloned.heightMap = heightMap;
        cloned.detailMap = detailMap;
        
        // Copy states
        cloned.cullBack = cullBack;
        cloned.depthTest = depthTest;
        cloned.depthWrite = depthWrite;
        cloned.blendMode = blendMode;
        cloned.blendSrc = blendSrc;
        cloned.blendDst = blendDst;
        
        return cloned;
    }
    
    public void blendWith(Material other, float factor) {
        factor = Math.max(0.0f, Math.min(1.0f, factor));
        
        // Blend colors
        albedoColor.lerp(other.albedoColor, factor);
        diffuseColor.lerp(other.diffuseColor, factor);
        specularColor.lerp(other.specularColor, factor);
        emission.lerp(other.emission, factor);
        
        // Blend properties
        metallic = metallic * (1.0f - factor) + other.metallic * factor;
        roughness = roughness * (1.0f - factor) + other.roughness * factor;
        shininess = shininess * (1.0f - factor) + other.shininess * factor;
        transparency = transparency * (1.0f - factor) + other.transparency * factor;
    }
    
    // Utility Methods
    public boolean isOpaque() {
        return transparency >= 1.0f && !transparent;
    }
    
    public boolean isTransparent() {
        return transparent || transparency < 1.0f;
    }
    
    public boolean isMetal() {
        return metallic > 0.5f;
    }
    
    public boolean isRough() {
        return roughness > 0.7f;
    }
    
    public boolean isSmooth() {
        return roughness < 0.3f;
    }
    
    public boolean hasTexture() {
        return albedoMap != null || normalMap != null || metallicMap != null || 
               roughnessMap != null || aoMap != null || emissionMap != null ||
               heightMap != null || detailMap != null;
    }
    
    // Statistics and Performance
    public void markUsed() {
        lastUsed = System.currentTimeMillis();
        renderCount++;
    }
    
    public void resetStatistics() {
        renderCount = 0;
        lastUsed = System.currentTimeMillis();
    }
    
    // Getters
    public String getName() { return name; }
    public int getId() { return id; }
    
    // PBR Getters
    public Vector3f getAlbedoColor() { return new Vector3f(albedoColor); }
    public float getMetallic() { return metallic; }
    public float getRoughness() { return roughness; }
    public Vector3f getEmission() { return new Vector3f(emission); }
    public float getEmissionStrength() { return emissionStrength; }
    
    // Traditional Getters
    public Vector3f getDiffuseColor() { return new Vector3f(diffuseColor); }
    public Vector3f getSpecularColor() { return new Vector3f(specularColor); }
    public float getShininess() { return shininess; }
    public float getTransparency() { return transparency; }
    
    // Texture Getters
    public Texture getAlbedoMap() { return albedoMap; }
    public Texture getNormalMap() { return normalMap; }
    public Texture getMetallicMap() { return metallicMap; }
    public Texture getRoughnessMap() { return roughnessMap; }
    public Texture getAOMap() { return aoMap; }
    public Texture getEmissionMap() { return emissionMap; }
    public Texture getHeightMap() { return heightMap; }
    public Texture getDetailMap() { return detailMap; }
    
    // State Getters
    public boolean isCullBack() { return cullBack; }
    public boolean isDepthTest() { return depthTest; }
    public boolean isDepthWrite() { return depthWrite; }
    public boolean isBlending() { return blendMode; }
    public int getBlendSrc() { return blendSrc; }
    public int getBlendDst() { return blendDst; }
    
    // Animation Getters
    public boolean isAnimated() { return animated; }
    public float getAnimationTime() { return animationTime; }
    public float getAnimationSpeed() { return animationSpeed; }
    
    // Variation Getters
    public int getVariationCount() { return variations.size(); }
    public int getCurrentVariationIndex() { return currentVariation; }
    
    // Instancing Getters
    public boolean isInstanced() { return instanced; }
    public int getInstanceCount() { return instanceCount; }
    public java.util.List<MaterialInstance> getInstances() { return new java.util.ArrayList<>(instances); }
    
    // Statistics Getters
    public long getLastUsed() { return lastUsed; }
    public int getRenderCount() { return renderCount; }
    public java.util.Map<String, Object> getCustomUniforms() { 
        return new java.util.HashMap<>(customUniforms); 
    }
    
    // Setters for internal use
    void setName(String name) { /* Internal use only */ }
    void setId(int id) { this.id = id; }
    
    // Inner class for material instances
    public static class MaterialInstance {
        public final org.joml.Matrix4f transform;
        public final Vector3f color;
        public final float scale;
        public final float rotation;
        public final java.util.Map<String, Object> customProps;
        
        public MaterialInstance(org.joml.Matrix4f transform, Vector3f color) {
            this.transform = transform;
            this.color = color;
            this.scale = 1.0f;
            this.rotation = 0.0f;
            this.customProps = new java.util.HashMap<>();
        }
        
        public MaterialInstance(org.joml.Matrix4f transform, Vector3f color, float scale, float rotation) {
            this.transform = transform;
            this.color = color;
            this.scale = scale;
            this.rotation = rotation;
            this.customProps = new java.util.HashMap<>();
        }
        
        public void setProperty(String name, Object value) {
            customProps.put(name, value);
        }
        
        public Object getProperty(String name) {
            return customProps.get(name);
        }
    }
}