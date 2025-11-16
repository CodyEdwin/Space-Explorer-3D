package com.spacegame.graphics;

import com.spacegame.util.Logger;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Advanced light class supporting multiple light types and properties:
 * - Point lights
 * - Spot lights
 * - Directional lights
 * - Area lights
 * - Shadow mapping
 * - Light animation
 * - Volumetric lighting
 */
public class Light {
    
    // Light identification
    private final String name;
    private int id;
    private boolean enabled;
    private boolean castShadows;
    
    // Light type
    public enum Type {
        POINT(0),
        SPOT(1),
        DIRECTIONAL(2),
        AREA(3),
        ENVIRONMENT(4);
        
        private final int value;
        
        Type(int value) {
            this.value = value;
        }
        
        public int getValue() {
            return value;
        }
    }
    
    private Type type;
    
    // Position and direction
    private Vector3f position;
    private Vector3f direction;
    private Vector3f target;
    
    // Light properties
    private Vector3f color;
    private float intensity;
    private float range;
    private float innerConeAngle;
    private float outerConeAngle;
    private float falloff;
    private float hotspot;
    
    // Shadow properties
    private boolean shadowEnabled;
    private int shadowMapResolution;
    private float shadowBias;
    private float normalBias;
    private float shadowStrength;
    private Vector3f shadowColor;
    
    // Area light properties
    private Vector3f size;
    private int samples;
    
    // Animation
    private boolean animated;
    private float animationTime;
    private float animationSpeed;
    private LightAnimation animation;
    
    // Volumetric properties
    private boolean volumetric;
    private float scatter;
    private float anisotropy;
    private Vector3f fogColor;
    private float fogDensity;
    
    // Performance and optimization
    private boolean culled;
    private boolean inRange;
    private float lastDistanceToCamera;
    private long lastUpdate;
    private int renderCount;
    
    // Light groups and layering
    private java.util.Set<String> groups;
    private int layer;
    private boolean visibleInReflections;
    private boolean visibleInRefractions;
    
    public Light(String name, Type type, Vector3f position, Vector3f color, float intensity) {
        this.name = name;
        this.id = hashCode();
        this.type = type;
        this.enabled = true;
        this.castShadows = false;
        
        // Initialize position and direction
        this.position = new Vector3f(position);
        this.direction = new Vector3f(0, 0, -1); // Default forward
        this.target = new Vector3f();
        
        // Initialize properties
        this.color = new Vector3f(color);
        this.intensity = intensity;
        this.range = 10.0f;
        this.innerConeAngle = 0.0f;
        this.outerConeAngle = 45.0f;
        this.falloff = 1.0f;
        this.hotspot = 0.5f;
        
        // Initialize shadow properties
        this.shadowEnabled = false;
        this.shadowMapResolution = 1024;
        this.shadowBias = 0.005f;
        this.normalBias = 0.4f;
        this.shadowStrength = 1.0f;
        this.shadowColor = new Vector3f(1, 1, 1);
        
        // Initialize area light properties
        this.size = new Vector3f(1, 1, 0);
        this.samples = 8;
        
        // Initialize animation
        this.animated = false;
        this.animationTime = 0.0f;
        this.animationSpeed = 1.0f;
        this.animation = null;
        
        // Initialize volumetric properties
        this.volumetric = false;
        this.scatter = 0.1f;
        this.anisotropy = 0.5f;
        this.fogColor = new Vector3f(1, 1, 1);
        this.fogDensity = 0.01f;
        
        // Initialize performance tracking
        this.culled = false;
        this.inRange = true;
        this.lastDistanceToCamera = 0.0f;
        this.lastUpdate = System.currentTimeMillis();
        this.renderCount = 0;
        
        // Initialize groups and layering
        this.groups = new java.util.HashSet<>();
        this.layer = 0;
        this.visibleInReflections = true;
        this.visibleInRefractions = true;
        
        Logger.debug("Light", "Created " + type + " light: " + name);
    }
    
    // Basic light creation methods
    public static Light createPointLight(String name, Vector3f position, Vector3f color, float intensity) {
        return new Light(name, Type.POINT, position, color, intensity);
    }
    
    public static Light createSpotLight(String name, Vector3f position, Vector3f direction, 
                                       Vector3f color, float intensity, float coneAngle) {
        Light light = new Light(name, Type.SPOT, position, color, intensity);
        light.setDirection(direction);
        light.setOuterConeAngle(coneAngle);
        return light;
    }
    
    public static Light createDirectionalLight(String name, Vector3f direction, 
                                             Vector3f color, float intensity) {
        Light light = new Light(name, Type.DIRECTIONAL, new Vector3f(0, 10, 0), color, intensity);
        light.setDirection(direction);
        light.setRange(1000.0f); // Directional lights have very large range
        return light;
    }
    
    public static Light createAreaLight(String name, Vector3f position, Vector3f size, 
                                      Vector3f color, float intensity) {
        Light light = new Light(name, Type.AREA, position, color, intensity);
        light.setSize(size);
        return light;
    }
    
    // Property setters
    public void setType(Type type) {
        this.type = type;
        updateTypeSpecificProperties();
    }
    
    public void setPosition(Vector3f position) {
        this.position.set(position);
    }
    
    public void setPosition(float x, float y, float z) {
        this.position.set(x, y, z);
    }
    
    public void setDirection(Vector3f direction) {
        this.direction.set(direction).normalize();
    }
    
    public void setDirection(float x, float y, float z) {
        this.direction.set(x, y, z).normalize();
    }
    
    public void setTarget(Vector3f target) {
        this.target.set(target);
        // Auto-calculate direction from position to target
        if (this.target.length() > 0) {
            setDirection(new Vector3f().sub(target, position).normalize());
        }
    }
    
    public void setColor(Vector3f color) {
        this.color.set(color);
    }
    
    public void setColor(float r, float g, float b) {
        this.color.set(r, g, b);
    }
    
    public void setIntensity(float intensity) {
        this.intensity = Math.max(0.0f, intensity);
    }
    
    public void setRange(float range) {
        this.range = Math.max(0.1f, range);
    }
    
    public void setInnerConeAngle(float angle) {
        this.innerConeAngle = Math.max(0.0f, Math.min(180.0f, angle));
    }
    
    public void setOuterConeAngle(float angle) {
        this.outerConeAngle = Math.max(0.0f, Math.min(180.0f, angle));
        if (innerConeAngle > outerConeAngle) {
            innerConeAngle = outerConeAngle;
        }
    }
    
    public void setFalloff(float falloff) {
        this.falloff = Math.max(0.1f, falloff);
    }
    
    public void setHotspot(float hotspot) {
        this.hotspot = Math.max(0.0f, Math.min(1.0f, hotspot));
    }
    
    // Shadow properties
    public void setShadowEnabled(boolean enabled) {
        this.shadowEnabled = enabled;
        this.castShadows = enabled;
    }
    
    public void setShadowMapResolution(int resolution) {
        this.shadowMapResolution = Math.max(256, Math.min(4096, resolution));
    }
    
    public void setShadowBias(float bias) {
        this.shadowBias = Math.max(0.0f, Math.min(0.1f, bias));
    }
    
    public void setNormalBias(float bias) {
        this.normalBias = Math.max(0.0f, Math.min(2.0f, bias));
    }
    
    public void setShadowStrength(float strength) {
        this.shadowStrength = Math.max(0.0f, Math.min(1.0f, strength));
    }
    
    public void setShadowColor(Vector3f color) {
        this.shadowColor.set(color);
    }
    
    // Area light properties
    public void setSize(Vector3f size) {
        this.size.set(Math.max(0.1f, size.x), Math.max(0.1f, size.y), Math.max(0.1f, size.z));
    }
    
    public void setSamples(int samples) {
        this.samples = Math.max(1, Math.min(64, samples));
    }
    
    // Animation
    public void setAnimation(LightAnimation animation) {
        this.animation = animation;
        this.animated = (animation != null);
    }
    
    public void setAnimationSpeed(float speed) {
        this.animationSpeed = Math.max(0.0f, speed);
    }
    
    public void updateAnimation(float deltaTime) {
        if (animated && animation != null) {
            animationTime += deltaTime * animationSpeed;
            animation.update(this, animationTime);
        }
    }
    
    // Volumetric properties
    public void setVolumetric(boolean volumetric) {
        this.volumetric = volumetric;
    }
    
    public void setScatter(float scatter) {
        this.scatter = Math.max(0.0f, Math.min(1.0f, scatter));
    }
    
    public void setAnisotropy(float anisotropy) {
        this.anisotropy = Math.max(-1.0f, Math.min(1.0f, anisotropy));
    }
    
    public void setFogColor(Vector3f color) {
        this.fogColor.set(color);
    }
    
    public void setFogDensity(float density) {
        this.fogDensity = Math.max(0.0f, Math.min(1.0f, density));
    }
    
    // Layering and groups
    public void addToGroup(String group) {
        groups.add(group);
    }
    
    public void removeFromGroup(String group) {
        groups.remove(group);
    }
    
    public void setLayer(int layer) {
        this.layer = layer;
    }
    
    public void setVisibleInReflections(boolean visible) {
        this.visibleInReflections = visible;
    }
    
    public void setVisibleInRefractions(boolean visible) {
        this.visibleInRefractions = visible;
    }
    
    // Utility methods
    public float getDistanceToPoint(Vector3f point) {
        return position.distance(point);
    }
    
    public boolean isInRange(Vector3f point) {
        float distance = getDistanceToPoint(point);
        this.lastDistanceToCamera = distance;
        this.inRange = distance <= range;
        return inRange;
    }
    
    public boolean isInCone(Vector3f point) {
        if (type != Type.SPOT) return true;
        
        Vector3f toPoint = new Vector3f().sub(point, position).normalize();
        float angle = (float) Math.toDegrees(Math.acos(toPoint.dot(direction)));
        return angle <= outerConeAngle;
    }
    
    public float getAttenuation(Vector3f point) {
        float distance = getDistanceToPoint(point);
        if (distance > range) return 0.0f;
        
        switch (type) {
            case POINT:
                return 1.0f / (1.0f + 0.1f * distance + 0.01f * distance * distance);
            case SPOT:
                float coneAttenuation = 1.0f;
                if (isInCone(point)) {
                    float angle = (float) Math.toDegrees(Math.acos(
                        new Vector3f().sub(point, position).normalize().dot(direction)
                    ));
                    float coneFactor = (outerConeAngle - angle) / (outerConeAngle - innerConeAngle);
                    coneAttenuation = Math.max(0.0f, Math.min(1.0f, coneFactor));
                }
                return coneAttenuation * 1.0f / (1.0f + 0.1f * distance + 0.01f * distance * distance);
            case DIRECTIONAL:
                return 1.0f; // No distance attenuation for directional lights
            case AREA:
                return 1.0f / (1.0f + 0.05f * distance);
            default:
                return 1.0f;
        }
    }
    
    public void updateViewMatrix() {
        // Update view matrix for light's perspective
        // This would be used for shadow mapping
    }
    
    public void updateProjectionMatrix() {
        // Update projection matrix for light's perspective
        // This would be used for shadow mapping
    }
    
    private void updateTypeSpecificProperties() {
        switch (type) {
            case POINT:
                setRange(10.0f);
                break;
            case SPOT:
                setRange(20.0f);
                setOuterConeAngle(45.0f);
                break;
            case DIRECTIONAL:
                setRange(1000.0f);
                break;
            case AREA:
                setRange(15.0f);
                break;
        }
    }
    
    // Performance optimization
    public void setCulled(boolean culled) {
        this.culled = culled;
    }
    
    public void markRendered() {
        renderCount++;
        lastUpdate = System.currentTimeMillis();
    }
    
    public void resetStatistics() {
        renderCount = 0;
        lastUpdate = System.currentTimeMillis();
    }
    
    // Getters
    public String getName() { return name; }
    public int getId() { return id; }
    public Type getType() { return type; }
    public boolean isEnabled() { return enabled; }
    public boolean isCastShadows() { return castShadows; }
    public Vector3f getPosition() { return new Vector3f(position); }
    public Vector3f getDirection() { return new Vector3f(direction); }
    public Vector3f getTarget() { return new Vector3f(target); }
    public Vector3f getColor() { return new Vector3f(color); }
    public float getIntensity() { return intensity; }
    public float getRange() { return range; }
    public float getInnerConeAngle() { return innerConeAngle; }
    public float getOuterConeAngle() { return outerConeAngle; }
    public float getFalloff() { return falloff; }
    public float getHotspot() { return hotspot; }
    public boolean isShadowEnabled() { return shadowEnabled; }
    public int getShadowMapResolution() { return shadowMapResolution; }
    public float getShadowBias() { return shadowBias; }
    public float getNormalBias() { return normalBias; }
    public float getShadowStrength() { return shadowStrength; }
    public Vector3f getShadowColor() { return new Vector3f(shadowColor); }
    public Vector3f getSize() { return new Vector3f(size); }
    public int getSamples() { return samples; }
    public boolean isAnimated() { return animated; }
    public float getAnimationTime() { return animationTime; }
    public float getAnimationSpeed() { return animationSpeed; }
    public LightAnimation getAnimation() { return animation; }
    public boolean isVolumetric() { return volumetric; }
    public float getScatter() { return scatter; }
    public float getAnisotropy() { return anisotropy; }
    public Vector3f getFogColor() { return new Vector3f(fogColor); }
    public float getFogDensity() { return fogDensity; }
    public boolean isCulled() { return culled; }
    public boolean isInRange() { return inRange; }
    public float getLastDistanceToCamera() { return lastDistanceToCamera; }
    public long getLastUpdate() { return lastUpdate; }
    public int getRenderCount() { return renderCount; }
    public java.util.Set<String> getGroups() { return new java.util.HashSet<>(groups); }
    public int getLayer() { return layer; }
    public boolean isVisibleInReflections() { return visibleInReflections; }
    public boolean isVisibleInRefractions() { return visibleInRefractions; }
    
    // Setters
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setCastShadows(boolean castShadows) { this.castShadows = castShadows; }
    
    // Inner interface for light animations
    public interface LightAnimation {
        void update(Light light, float time);
    }
    
    // Predefined light animations
    public static class FlickerAnimation implements LightAnimation {
        private final float frequency;
        private final float amplitude;
        private final float baseIntensity;
        
        public FlickerAnimation(float frequency, float amplitude, float baseIntensity) {
            this.frequency = frequency;
            this.amplitude = amplitude;
            this.baseIntensity = baseIntensity;
        }
        
        @Override
        public void update(Light light, float time) {
            float flicker = 1.0f + (float) Math.sin(time * frequency * 2 * Math.PI) * amplitude;
            light.setIntensity(baseIntensity * flicker);
        }
    }
    
    public static class PulseAnimation implements LightAnimation {
        private final float frequency;
        private final float amplitude;
        private final float baseIntensity;
        
        public PulseAnimation(float frequency, float amplitude, float baseIntensity) {
            this.frequency = frequency;
            this.amplitude = amplitude;
            this.baseIntensity = baseIntensity;
        }
        
        @Override
        public void update(Light light, float time) {
            float pulse = 1.0f + (float) Math.sin(time * frequency * 2 * Math.PI) * amplitude;
            light.setIntensity(baseIntensity * pulse);
        }
    }
    
    public static class ColorShiftAnimation implements LightAnimation {
        private final float frequency;
        private final float amplitude;
        
        public ColorShiftAnimation(float frequency, float amplitude) {
            this.frequency = frequency;
            this.amplitude = amplitude;
        }
        
        @Override
        public void update(Light light, float time) {
            float r = (float) Math.sin(time * frequency) * amplitude;
            float g = (float) Math.sin(time * frequency * 1.3f) * amplitude;
            float b = (float) Math.sin(time * frequency * 0.7f) * amplitude;
            
            light.setColor(
                0.5f + r,
                0.5f + g,
                0.5f + b
            );
        }
    }
}