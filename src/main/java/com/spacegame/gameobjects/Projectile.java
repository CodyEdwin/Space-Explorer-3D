package com.spacegame.gameobjects;

import com.spacegame.util.Logger;
import com.spacegame.graphics.*;
import org.joml.Vector3f;

/**
 * Advanced Projectile class for the 3D space exploration game
 * Features:
 * - Multiple projectile types (laser, missile, plasma, etc.)
 * - Physics simulation
 * - Particle effects
 * - Explosive damage
 * - Homing capabilities
 * - Piercing through targets
 * - Chain reactions
 */
public class Projectile extends GameObject {
    
    // Projectile properties
    private String projectileType;
    private int damage;
    private float speed;
    private float range;
    private float lifetime;
    private float creationTime;
    
    // Physics properties
    private Vector3f direction;
    private float gravity;
    private float drag;
    private boolean affectedByGravity;
    private boolean isHoming;
    private GameObject homingTarget;
    private float turnRate;
    private float maxTurnAngle;
    
    // Visual properties
    private Texture projectileTexture;
    private String trailEffect;
    private String impactEffect;
    private float scale;
    private Vector3f color;
    private boolean emitLight;
    private float lightIntensity;
    
    // Behavior properties
    private boolean explosive;
    private float explosionRadius;
    private int explosionDamage;
    private String explosionEffect;
    private boolean areaDamage;
    private boolean piercing;
    private int maxPierces;
    private int currentPierces;
    
    // Special properties
    private boolean canSeekTargets;
    private float seekRadius;
    private final java.util.List<GameObject> potentialTargets;
    private boolean energyBased;
    private float energyCost;
    private boolean plasmaBased;
    private float plasmaTemperature;
    
    // Environmental interaction
    private boolean canPassThroughWalls;
    private boolean affectedByFields;
    private Vector3f forceFieldInfluence;
    private float electromagneticEffect;
    
    // Performance optimization
    private boolean canBePooled;
    private boolean poolable;
    private int poolId;
    private float lastUpdateTime;
    private boolean updateOffscreen;
    
    // Network properties (for multiplayer)
    private boolean networkSynced;
    private int networkId;
    private boolean isLocal;
    private long lastNetworkUpdate;
    
    // Ownership and targeting
    private GameObject owner;
    private boolean friendlyFire;
    private java.util.Set<String> targetTags;
    private float collisionRadius;
    
    // State tracking
    private boolean active;
    private boolean expired;
    private boolean isFromPlayer;
    private boolean isFromEnemy;
    private int totalDistanceTraveled;
    private float averageSpeed;
    private long timesUpdated;
    
    // Accuracy and trajectory
    private float accuracy;
    private Vector3f initialVelocity;
    private float spin;
    private Vector3f spinAxis;
    private boolean ballistic;
    private float dropRate;
    
    // Countermeasures
    private boolean vulnerableToCountermeasures;
    private float jamResistance;
    private boolean canBeShotDown;
    private float interceptionDifficulty;
    
    // Cost and resources
    private int ammoCost;
    private float energyCostPerSecond;
    private boolean limitedAmmo;
    private int availableAmmo;
    
    public Projectile(String projectileType) {
        super("Projectile_" + projectileType);
        
        this.projectileType = projectileType;
        this.damage = 25;
        this.speed = 50.0f;
        this.range = 100.0f;
        this.lifetime = 5.0f;
        this.creationTime = System.currentTimeMillis() / 1000.0f;
        
        // Initialize physics
        this.direction = new Vector3f(0, 0, 1);
        this.gravity = 0.0f; // No gravity in space by default
        this.drag = 0.0f;
        this.affectedByGravity = false;
        this.isHoming = false;
        this.homingTarget = null;
        this.turnRate = 5.0f;
        this.maxTurnAngle = 45.0f;
        
        // Initialize visual
        this.projectileTexture = null;
        this.trailEffect = "";
        this.impactEffect = "";
        this.scale = 1.0f;
        this.color = new Vector3f(1, 0, 0);
        this.emitLight = false;
        this.lightIntensity = 1.0f;
        
        // Initialize behavior
        this.explosive = false;
        this.explosionRadius = 5.0f;
        this.explosionDamage = damage;
        this.explosionEffect = "explosion";
        this.areaDamage = false;
        this.piercing = false;
        this.maxPierces = 0;
        this.currentPierces = 0;
        
        // Initialize special properties
        this.canSeekTargets = false;
        this.seekRadius = 20.0f;
        this.potentialTargets = new java.util.ArrayList<>();
        this.energyBased = false;
        this.energyCost = 0.0f;
        this.plasmaBased = false;
        this.plasmaTemperature = 1000.0f;
        
        // Initialize environmental interaction
        this.canPassThroughWalls = false;
        this.affectedByFields = true;
        this.forceFieldInfluence = new Vector3f();
        this.electromagneticEffect = 0.0f;
        
        // Initialize performance
        this.canBePooled = true;
        this.poolable = true;
        this.poolId = 0;
        this.lastUpdateTime = System.currentTimeMillis() / 1000.0f;
        this.updateOffscreen = false;
        
        // Initialize network
        this.networkSynced = false;
        this.networkId = 0;
        this.isLocal = true;
        this.lastNetworkUpdate = System.currentTimeMillis();
        
        // Initialize ownership
        this.owner = null;
        this.friendlyFire = false;
        this.targetTags = new java.util.HashSet<>();
        this.collisionRadius = 0.5f;
        
        // Initialize state
        this.active = true;
        this.expired = false;
        this.isFromPlayer = false;
        this.isFromEnemy = false;
        this.totalDistanceTraveled = 0;
        this.averageSpeed = 0.0f;
        this.timesUpdated = 0;
        
        // Initialize accuracy
        this.accuracy = 1.0f;
        this.initialVelocity = new Vector3f();
        this.spin = 0.0f;
        this.spinAxis = new Vector3f(0, 1, 0);
        this.ballistic = false;
        this.dropRate = 0.0f;
        
        // Initialize countermeasures
        this.vulnerableToCountermeasures = false;
        this.jamResistance = 0.5f;
        this.canBeShotDown = false;
        this.interceptionDifficulty = 0.5f;
        
        // Initialize cost
        this.ammoCost = 1;
        this.energyCostPerSecond = 0.0f;
        this.limitedAmmo = false;
        this.availableAmmo = -1;
        
        // Configure based on projectile type
        configureProjectileType();
        
        // Add component for projectile physics
        addComponent(new ProjectilePhysicsComponent());
        
        Logger.debug("Projectile", "Created projectile: " + projectileType);
    }
    
    private void configureProjectileType() {
        switch (projectileType.toLowerCase()) {
            case "laser":
                configureLaser();
                break;
            case "missile":
                configureMissile();
                break;
            case "plasma":
                configurePlasma();
                break;
            case "railgun":
                configureRailgun();
                break;
            case "rocket":
                configureRocket();
                break;
            case "energy_ball":
                configureEnergyBall();
                break;
            case "bullet":
                configureBullet();
                break;
            case "arrow":
                configureArrow();
                break;
            case "magic_missile":
                configureMagicMissile();
                break;
            case "flame":
                configureFlame();
                break;
            default:
                configureDefault();
        }
    }
    
    private void configureLaser() {
        damage = 25;
        speed = 100.0f;
        range = 200.0f;
        lifetime = 2.0f;
        color.set(1, 0, 0);
        emitLight = true;
        lightIntensity = 2.0f;
        trailEffect = "laser_trail";
        impactEffect = "laser_impact";
        energyBased = true;
        energyCost = 10.0f;
    }
    
    private void configureMissile() {
        damage = 75;
        speed = 30.0f;
        range = 150.0f;
        lifetime = 10.0f;
        color.set(0.8f, 0.8f, 0.2f);
        explosive = true;
        explosionRadius = 8.0f;
        explosionDamage = 100;
        isHoming = true;
        canSeekTargets = true;
        turnRate = 3.0f;
        trailEffect = "rocket_trail";
        impactEffect = "missile_explosion";
    }
    
    private void configurePlasma() {
        damage = 40;
        speed = 60.0f;
        range = 120.0f;
        lifetime = 3.0f;
        color.set(0, 0.8f, 1);
        plasmaBased = true;
        plasmaTemperature = 2000.0f;
        emitLight = true;
        lightIntensity = 1.5f;
        trailEffect = "plasma_trail";
        impactEffect = "plasma_impact";
        energyBased = true;
        energyCost = 15.0f;
    }
    
    private void configureRailgun() {
        damage = 200;
        speed = 200.0f;
        range = 500.0f;
        lifetime = 1.0f;
        color.set(0.5f, 0.5f, 1);
        piercing = true;
        maxPierces = 3;
        trailEffect = "railgun_trail";
        impactEffect = "railgun_impact";
        ballistic = true;
        dropRate = 0.01f;
    }
    
    private void configureRocket() {
        damage = 50;
        speed = 40.0f;
        range = 100.0f;
        lifetime = 8.0f;
        color.set(0.6f, 0.3f, 0.1f);
        explosive = true;
        explosionRadius = 6.0f;
        explosionDamage = 75;
        trailEffect = "rocket_trail";
        impactEffect = "rocket_explosion";
    }
    
    private void configureEnergyBall() {
        damage = 60;
        speed = 25.0f;
        range = 80.0f;
        lifetime = 6.0f;
        color.set(0, 1, 0.5f);
        energyBased = true;
        energyCost = 20.0f;
        emitLight = true;
        lightIntensity = 1.0f;
        areaDamage = true;
        trailEffect = "energy_trail";
        impactEffect = "energy_impact";
    }
    
    private void configureBullet() {
        damage = 15;
        speed = 80.0f;
        range = 50.0f;
        lifetime = 1.0f;
        color.set(0.8f, 0.8f, 0.8f);
        ballistic = true;
        dropRate = 0.02f;
        trailEffect = "bullet_trail";
        impactEffect = "bullet_impact";
    }
    
    private void configureArrow() {
        damage = 30;
        speed = 50.0f;
        range = 60.0f;
        lifetime = 2.0f;
        color.set(0.4f, 0.2f, 0.1f);
        ballistic = true;
        dropRate = 0.05f;
        piercing = true;
        maxPierces = 1;
        trailEffect = "arrow_trail";
        impactEffect = "arrow_impact";
    }
    
    private void configureMagicMissile() {
        damage = 35;
        speed = 35.0f;
        range = 100.0f;
        lifetime = 7.0f;
        color.set(0.8f, 0, 1);
        isHoming = true;
        canSeekTargets = true;
        energyBased = true;
        energyCost = 12.0f;
        emitLight = true;
        lightIntensity = 1.8f;
        trailEffect = "magic_trail";
        impactEffect = "magic_impact";
    }
    
    private void configureFlame() {
        damage = 10;
        speed = 20.0f;
        range = 30.0f;
        lifetime = 4.0f;
        color.set(1, 0.5f, 0);
        areaDamage = true;
        explosive = true;
        explosionRadius = 3.0f;
        trailEffect = "fire_trail";
        impactEffect = "fire_explosion";
    }
    
    private void configureDefault() {
        damage = 20;
        speed = 40.0f;
        range = 80.0f;
        lifetime = 3.0f;
        color.set(1, 1, 1);
        trailEffect = "default_trail";
        impactEffect = "default_impact";
    }
    
    @Override
    public void update(double deltaTime) {
        super.update(deltaTime);
        
        if (!active || expired) return;
        
        timesUpdated++;
        
        // Update lifetime
        float currentTime = System.currentTimeMillis() / 1000.0f;
        if (currentTime - creationTime > lifetime) {
            expire();
            return;
        }
        
        // Update position
        updatePosition(deltaTime);
        
        // Update physics
        updatePhysics(deltaTime);
        
        // Update homing behavior
        if (isHoming) {
            updateHoming(deltaTime);
        }
        
        // Update seeking behavior
        if (canSeekTargets) {
            updateSeeking(deltaTime);
        }
        
        // Update environmental effects
        updateEnvironmentalEffects(deltaTime);
        
        // Update special effects
        updateSpecialEffects();
        
        // Check for out of range
        if (totalDistanceTraveled > range) {
            expire();
        }
        
        lastUpdateTime = currentTime;
    }
    
    private void updatePosition(double deltaTime) {
        if (initialVelocity.length() == 0) {
            initialVelocity.set(direction).mul(speed);
        }
        
        Vector3f velocity = new Vector3f(initialVelocity);
        
        // Apply ballistic effects
        if (ballistic && affectedByGravity) {
            velocity.y -= gravity * deltaTime;
            velocity.z -= dropRate * deltaTime;
        }
        
        // Apply homing adjustment
        if (isHoming && homingTarget != null) {
            applyHomingAdjustment(velocity, deltaTime);
        }
        
        // Apply environmental forces
        if (affectedByFields && forceFieldInfluence.length() > 0) {
            velocity.add(new Vector3f(forceFieldInfluence).mul(electromagneticEffect * (float) deltaTime));
        }
        
        // Apply spin effects
        if (spin != 0.0f) {
            // Apply rotational effect to trajectory
        }
        
        // Update position
        Vector3f delta = new Vector3f(velocity).mul((float) deltaTime);
        position.add(delta);
        totalDistanceTraveled += delta.length();
        
        // Update average speed
        averageSpeed = totalDistanceTraveled / (float) (timesUpdated * deltaTime);
    }
    
    private void updatePhysics(double deltaTime) {
        // Apply drag
        if (drag > 0) {
            float dragForce = drag * speed * speed;
            Vector3f dragVector = new Vector3f().sub(direction).mul(dragForce * (float) deltaTime);
            velocity.add(dragVector);
        }
        
        // Update collision radius
        updateCollisionRadius();
        
        // Apply electromagnetic effects
        if (electromagneticEffect > 0) {
            // Apply electromagnetic forces
        }
    }
    
    private void updateHoming(double deltaTime) {
        if (homingTarget == null || !homingTarget.isActive()) {
            // Find new target
            findNewHomingTarget();
            return;
        }
        
        Vector3f targetDirection = new Vector3f().sub(homingTarget.getPosition(), position).normalize();
        float angle = direction.dot(targetDirection);
        
        if (angle < Math.cos(Math.toRadians(maxTurnAngle))) {
            // Turn towards target
            float turnAmount = turnRate * (float) deltaTime;
            direction.lerp(targetDirection, turnAmount).normalize();
        }
    }
    
    private void findNewHomingTarget() {
        if (potentialTargets.isEmpty()) return;
        
        GameObject bestTarget = null;
        float bestScore = 0.0f;
        
        for (GameObject target : potentialTargets) {
            if (target != null && target.isActive()) {
                float score = calculateTargetScore(target);
                if (score > bestScore) {
                    bestScore = score;
                    bestTarget = target;
                }
            }
        }
        
        homingTarget = bestTarget;
    }
    
    private float calculateTargetScore(GameObject target) {
        float score = 1.0f;
        
        // Distance factor
        float distance = position.distance(target.getPosition());
        score /= (1.0f + distance * 0.1f);
        
        // Tag preference
        if (target.hasTag("player")) {
            score *= 2.0f;
        } else if (target.hasTag("enemy")) {
            score *= 1.5f;
        }
        
        // Health factor
        if (target instanceof Player) {
            Player player = (Player) target;
            score *= (2.0f - player.getHealth() / (float) player.getMaxHealth());
        }
        
        return score;
    }
    
    private void updateSeeking(double deltaTime) {
        // Look for targets within seek radius
        // This would use spatial queries to find nearby objects
        potentialTargets.clear();
        
        // For now, just placeholder logic
        // In a real implementation, this would query the game world
    }
    
    private void updateEnvironmentalEffects(double deltaTime) {
        // Apply force field effects
        if (affectedByFields) {
            // Simulate electromagnetic field effects
            float fieldStrength = calculateFieldStrength();
            if (fieldStrength > 0) {
                electromagneticEffect = fieldStrength;
            }
        }
        
        // Check for wall collisions
        if (!canPassThroughWalls) {
            // Check collision with environment
            // This would use raycasting or spatial queries
        }
    }
    
    private void updateSpecialEffects() {
        // Update trail effect
        if (!trailEffect.isEmpty()) {
            // Create/update trail particles
        }
        
        // Update lighting
        if (emitLight) {
            // Update light position and intensity
        }
    }
    
    private void applyHomingAdjustment(Vector3f velocity, double deltaTime) {
        if (homingTarget == null) return;
        
        Vector3f targetPos = homingTarget.getPosition();
        Vector3f toTarget = new Vector3f().sub(targetPos, position);
        float distance = toTarget.length();
        
        if (distance > 0) {
            toTarget.normalize();
            float homingForce = Math.min(turnRate * speed, distance * 2.0f);
            Vector3f adjustment = new Vector3f(toTarget).mul(homingForce * (float) deltaTime);
            velocity.add(adjustment);
        }
    }
    
    private void updateCollisionRadius() {
        // Update collision radius based on speed and type
        float baseRadius = 0.5f;
        float speedFactor = speed / 100.0f; // Normalize speed
        collisionRadius = baseRadius + speedFactor * 0.3f;
    }
    
    private float calculateFieldStrength() {
        // Calculate electromagnetic field strength at current position
        // This would query the environment for field generators
        return 0.0f; // Placeholder
    }
    
    public boolean canHit(GameObject target) {
        if (target == null || !target.isActive()) return false;
        if (target == owner && !friendlyFire) return false;
        
        // Check target tags
        if (!targetTags.isEmpty()) {
            boolean hasValidTag = false;
            for (String tag : targetTags) {
                if (target.hasTag(tag)) {
                    hasValidTag = true;
                    break;
                }
            }
            if (!hasValidTag) return false;
        }
        
        // Check distance
        float distance = position.distance(target.getPosition());
        if (distance > collisionRadius + target.getCollisionRadius()) return false;
        
        // Check line of sight (simplified)
        // In a real implementation, this would use raycasting
        
        return true;
    }
    
    @Override
    public void takeDamage(int damage) {
        // Projectiles can be destroyed
        if (canBeShotDown) {
            Logger.debug("Projectile", "Projectile destroyed by damage");
            destroyProjectile();
        }
    }
    
    public void onImpact(GameObject target) {
        if (target != null) {
            // Apply damage
            target.takeDamage(damage);
            
            // Handle explosive damage
            if (explosive) {
                triggerExplosion(target);
            }
            
            // Handle piercing
            if (piercing) {
                currentPierces++;
                if (currentPierces >= maxPierces) {
                    destroyProjectile();
                }
            } else {
                destroyProjectile();
            }
        } else {
            // Hit environment
            if (explosive) {
                triggerExplosion(null);
            }
            destroyProjectile();
        }
        
        // Create impact effect
        if (!impactEffect.isEmpty()) {
            createImpactEffect();
        }
    }
    
    private void triggerExplosion(GameObject target) {
        Logger.info("Projectile", "Projectile exploded!");
        
        // Apply area damage
        if (areaDamage) {
            // Damage all objects within explosion radius
            // This would query the game world for nearby objects
        }
        
        // Create explosion effect
        if (!explosionEffect.isEmpty()) {
            // Create explosion particles/effects
        }
    }
    
    private void createImpactEffect() {
        // Create impact visual and audio effects
        Logger.debug("Projectile", "Creating impact effect: " + impactEffect);
    }
    
    public void expire() {
        if (!expired) {
            expired = true;
            active = false;
            
            if (explosive) {
                triggerExplosion(null);
            }
            
            Logger.debug("Projectile", "Projectile expired: " + projectileType);
        }
    }
    
    public void destroyProjectile() {
        if (!expired) {
            expired = true;
            active = false;
            
            Logger.debug("Projectile", "Projectile destroyed: " + projectileType);
        }
    }
    
    public void reset() {
        // Reset projectile to initial state for pooling
        position.set(0, 0, 0);
        direction.set(0, 0, 1);
        velocity.set(0, 0, 0);
        active = true;
        expired = false;
        currentPierces = 0;
        totalDistanceTraveled = 0;
        averageSpeed = 0.0f;
        timesUpdated = 0;
        creationTime = System.currentTimeMillis() / 1000.0f;
    }
    
    // Getters and setters
    public String getProjectileType() { return projectileType; }
    public String getType() { return projectileType; }
    public int getDamage() { return damage; }
    public float getSpeed() { return speed; }
    public float getRange() { return range; }
    public float getLifetime() { return lifetime; }
    public Vector3f getDirection() { return new Vector3f(direction); }
    public float getGravity() { return gravity; }
    public float getDrag() { return drag; }
    public boolean isHoming() { return isHoming; }
    public GameObject getHomingTarget() { return homingTarget; }
    public float getTurnRate() { return turnRate; }
    public float getMaxTurnAngle() { return maxTurnAngle; }
    public Texture getProjectileTexture() { return projectileTexture; }
    public String getTrailEffect() { return trailEffect; }
    public String getImpactEffect() { return impactEffect; }
    public Vector3f getScale() { return new Vector3f(scale, scale, scale); }
    public Vector3f getColor() { return new Vector3f(color); }
    public boolean isEmitLight() { return emitLight; }
    public float getLightIntensity() { return lightIntensity; }
    public boolean isExplosive() { return explosive; }
    public float getExplosionRadius() { return explosionRadius; }
    public int getExplosionDamage() { return explosionDamage; }
    public String getExplosionEffect() { return explosionEffect; }
    public boolean isAreaDamage() { return areaDamage; }
    public boolean isPiercing() { return piercing; }
    public int getMaxPierces() { return maxPierces; }
    public int getCurrentPierces() { return currentPierces; }
    public boolean canSeekTargets() { return canSeekTargets; }
    public float getSeekRadius() { return seekRadius; }
    public boolean isEnergyBased() { return energyBased; }
    public float getEnergyCost() { return energyCost; }
    public boolean isPlasmaBased() { return plasmaBased; }
    public float getPlasmaTemperature() { return plasmaTemperature; }
    public boolean canPassThroughWalls() { return canPassThroughWalls; }
    public boolean isAffectedByFields() { return affectedByFields; }
    public boolean isPoolable() { return poolable; }
    public int getPoolId() { return poolId; }
    public boolean isNetworkSynced() { return networkSynced; }
    public int getNetworkId() { return networkId; }
    public boolean isLocal() { return isLocal; }
    public GameObject getOwner() { return owner; }
    public boolean isFriendlyFire() { return friendlyFire; }
    public java.util.Set<String> getTargetTags() { return new java.util.HashSet<>(targetTags); }
    public float getCollisionRadius() { return collisionRadius; }
    public boolean isActive() { return active; }
    public boolean isExpired() { return expired; }
    public boolean isFromPlayer() { return isFromPlayer; }
    public boolean isFromEnemy() { return isFromEnemy; }
    public int getTotalDistanceTraveled() { return totalDistanceTraveled; }
    public float getAverageSpeed() { return averageSpeed; }
    public float getAccuracy() { return accuracy; }
    public Vector3f getInitialVelocity() { return new Vector3f(initialVelocity); }
    public float getSpin() { return spin; }
    public Vector3f getSpinAxis() { return new Vector3f(spinAxis); }
    public boolean isBallistic() { return ballistic; }
    public float getDropRate() { return dropRate; }
    public boolean isVulnerableToCountermeasures() { return vulnerableToCountermeasures; }
    public float getJamResistance() { return jamResistance; }
    public boolean canBeShotDown() { return canBeShotDown; }
    public float getInterceptionDifficulty() { return interceptionDifficulty; }
    public int getAmmoCost() { return ammoCost; }
    public float getEnergyCostPerSecond() { return energyCostPerSecond; }
    public boolean isLimitedAmmo() { return limitedAmmo; }
    public int getAvailableAmmo() { return availableAmmo; }
    
    public void setDamage(int damage) { this.damage = Math.max(0, damage); }
    public void setSpeed(float speed) { this.speed = Math.max(0, speed); }
    public void setRange(float range) { this.range = Math.max(0, range); }
    public void setLifetime(float lifetime) { this.lifetime = Math.max(0.1f, lifetime); }
    public void setDirection(Vector3f direction) { this.direction.set(direction).normalize(); }
    public void setGravity(float gravity) { this.gravity = gravity; }
    public void setDrag(float drag) { this.drag = Math.max(0, drag); }
    public void setAffectedByGravity(boolean affectedByGravity) { this.affectedByGravity = affectedByGravity; }
    public void setHoming(boolean homing) { this.isHoming = homing; }
    public void setHomingTarget(GameObject target) { this.homingTarget = target; }
    public void setTurnRate(float turnRate) { this.turnRate = Math.max(0, turnRate); }
    public void setMaxTurnAngle(float maxTurnAngle) { this.maxTurnAngle = Math.max(0, maxTurnAngle); }
    public void setProjectileTexture(Texture texture) { this.projectileTexture = texture; }
    public void setTrailEffect(String effect) { this.trailEffect = effect; }
    public void setImpactEffect(String effect) { this.impactEffect = effect; }
    public void setScale(float scale) { this.scale = Math.max(0.1f, scale); }
    public void setColor(Vector3f color) { this.color.set(color); }
    public void setEmitLight(boolean emitLight) { this.emitLight = emitLight; }
    public void setLightIntensity(float lightIntensity) { this.lightIntensity = Math.max(0, lightIntensity); }
    public void setExplosive(boolean explosive) { this.explosive = explosive; }
    public void setExplosionRadius(float explosionRadius) { this.explosionRadius = Math.max(0, explosionRadius); }
    public void setExplosionDamage(int explosionDamage) { this.explosionDamage = Math.max(0, explosionDamage); }
    public void setExplosionEffect(String explosionEffect) { this.explosionEffect = explosionEffect; }
    public void setAreaDamage(boolean areaDamage) { this.areaDamage = areaDamage; }
    public void setPiercing(boolean piercing) { this.piercing = piercing; }
    public void setMaxPierces(int maxPierces) { this.maxPierces = Math.max(0, maxPierces); }
    public void setCanSeekTargets(boolean canSeekTargets) { this.canSeekTargets = canSeekTargets; }
    public void setSeekRadius(float seekRadius) { this.seekRadius = Math.max(0, seekRadius); }
    public void setEnergyBased(boolean energyBased) { this.energyBased = energyBased; }
    public void setEnergyCost(float energyCost) { this.energyCost = Math.max(0, energyCost); }
    public void setPlasmaBased(boolean plasmaBased) { this.plasmaBased = plasmaBased; }
    public void setPlasmaTemperature(float plasmaTemperature) { this.plasmaTemperature = Math.max(0, plasmaTemperature); }
    public void setCanPassThroughWalls(boolean canPassThroughWalls) { this.canPassThroughWalls = canPassThroughWalls; }
    public void setAffectedByFields(boolean affectedByFields) { this.affectedByFields = affectedByFields; }
    public void setPoolId(int poolId) { this.poolId = poolId; }
    public void setNetworkSynced(boolean networkSynced) { this.networkSynced = networkSynced; }
    public void setNetworkId(int networkId) { this.networkId = networkId; }
    public void setLocal(boolean local) { this.isLocal = local; }
    public void setOwner(GameObject owner) { this.owner = owner; }
    public void setFriendlyFire(boolean friendlyFire) { this.friendlyFire = friendlyFire; }
    public void setTargetTags(java.util.Set<String> targetTags) { this.targetTags = new java.util.HashSet<>(targetTags); }
    public void setCollisionRadius(float collisionRadius) { this.collisionRadius = Math.max(0.1f, collisionRadius); }
    public void setFromPlayer(boolean fromPlayer) { this.isFromPlayer = fromPlayer; }
    public void setFromEnemy(boolean fromEnemy) { this.isFromEnemy = fromEnemy; }
    public void setAccuracy(float accuracy) { this.accuracy = Math.max(0, Math.min(1, accuracy)); }
    public void setInitialVelocity(Vector3f initialVelocity) { this.initialVelocity.set(initialVelocity); }
    public void setSpin(float spin) { this.spin = spin; }
    public void setSpinAxis(Vector3f spinAxis) { this.spinAxis.set(spinAxis); }
    public void setBallistic(boolean ballistic) { this.ballistic = ballistic; }
    public void setDropRate(float dropRate) { this.dropRate = Math.max(0, dropRate); }
    public void setVulnerableToCountermeasures(boolean vulnerableToCountermeasures) { this.vulnerableToCountermeasures = vulnerableToCountermeasures; }
    public void setJamResistance(float jamResistance) { this.jamResistance = Math.max(0, Math.min(1, jamResistance)); }
    public void setCanBeShotDown(boolean canBeShotDown) { this.canBeShotDown = canBeShotDown; }
    public void setInterceptionDifficulty(float interceptionDifficulty) { this.interceptionDifficulty = Math.max(0, Math.min(1, interceptionDifficulty)); }
    public void setAmmoCost(int ammoCost) { this.ammoCost = Math.max(0, ammoCost); }
    public void setEnergyCostPerSecond(float energyCostPerSecond) { this.energyCostPerSecond = Math.max(0, energyCostPerSecond); }
    public void setLimitedAmmo(boolean limitedAmmo) { this.limitedAmmo = limitedAmmo; }
    public void setAvailableAmmo(int availableAmmo) { this.availableAmmo = availableAmmo; }
    public void setExpired(boolean expired) { this.expired = expired; }
    
    // Component implementation
    private class ProjectilePhysicsComponent implements Component {
        private GameObject gameObject;
        
        @Override
        public void initialize() {
            // Initialize projectile physics
        }
        
        @Override
        public void update(double deltaTime) {
            // Update projectile-specific physics
        }
        
        @Override
        public void cleanup() {
            // Cleanup projectile physics
        }
        
        @Override
        public void setGameObject(GameObject gameObject) {
            this.gameObject = gameObject;
        }
        
        @Override
        public GameObject getGameObject() {
            return gameObject;
        }
        
        @Override
        public boolean isActive() {
            return true;
        }
        
        @Override
        public Component clone() {
            return new ProjectilePhysicsComponent();
        }
    }
}