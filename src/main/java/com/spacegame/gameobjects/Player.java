package com.spacegame.gameobjects;

import com.spacegame.util.Logger;
import com.spacegame.graphics.*;
import com.spacegame.physics.RigidBody;
import org.joml.Vector3f;

/**
 * Advanced Player class for the 3D space exploration game
 * Features:
 * - Spaceship movement and controls
 * - Health and energy systems
 * - Weapon systems
 * - Shield protection
 * - Skill progression
 * - Equipment management
 * - Multiplayer support
 */
public class Player extends GameObject {
    
    // Player stats
    private int health;
    private int maxHealth;
    private float energy;
    private float maxEnergy;
    private int shield;
    private int maxShield;
    private int experience;
    private int level;
    private int credits;
    
    // Ship properties
    private float maxSpeed;
    private float acceleration;
    private float maneuverability;
    private float jumpPower;
    private float dashDistance;
    private float boostSpeed;
    private float boostDuration;
    private float boostCooldown;
    
    // Weapons
    private int primaryWeapon;
    private int secondaryWeapon;
    private int specialWeapon;
    private int weaponSlots;
    private final java.util.List<Weapon> weapons;
    private int currentWeaponIndex;
    private float weaponCooldown;
    private float lastFireTime;
    
    // Equipment and upgrades
    private final java.util.Map<String, Equipment> equipment;
    private final java.util.List<Upgrade> upgrades;
    private float enginePower;
    private float shieldRegenRate;
    private float energyRegenRate;
    private float cargoCapacity;
    private float currentCargoWeight;
    
    // Skills and abilities
    private final java.util.Map<String, Integer> skills;
    private final java.util.Set<String> abilities;
    private float abilityCooldowns;
    private final java.util.Map<String, Float> abilityTimers;
    
    // AI and control
    private boolean isHuman;
    private String controlType;
    private boolean aiPilot;
    private float aiAggression;
    private float aiAccuracy;
    private float aiReactionTime;
    
    // State management
    private PlayerState currentPlayerState;
    private PlayerState previousPlayerState;
    private float stateTimer;
    private boolean isAlive;
    private boolean isInvulnerable;
    private float invulnerabilityTime;
    private boolean isInVehicle;
    private GameObject vehicle;
    
    // Multiplayer
    private String playerName;
    private int playerId;
    private String team;
    private boolean isLocalPlayer;
    private float ping;
    private boolean isConnected;
    
    // Progression
    private final java.util.List<String> unlockedShips;
    private final java.util.List<String> completedMissions;
    private final java.util.Map<String, Integer> statistics;
    private final java.util.List<Achievement> achievements;
    private float playTime;
    private long lastSaveTime;
    
    // Communication
    private boolean voiceChatEnabled;
    private boolean textChatEnabled;
    private final java.util.List<String> recentMessages;
    private String currentChannel;
    
    // Environment interaction
    private boolean canDock;
    private boolean canTrade;
    private boolean canMine;
    private float miningPower;
    private float scanningRange;
    
    // Quest system
    private final java.util.List<Quest> activeQuests;
    private final java.util.List<Quest> completedQuests;
    private Quest currentQuest;
    
    public Player(String name) {
        super(name);
        
        // Initialize player stats
        this.maxHealth = 100;
        this.health = maxHealth;
        this.maxEnergy = 100;
        this.energy = maxEnergy;
        this.maxShield = 50;
        this.shield = maxShield;
        this.experience = 0;
        this.level = 1;
        this.credits = 1000;
        
        // Initialize ship properties
        this.maxSpeed = 50.0f;
        this.acceleration = 20.0f;
        this.maneuverability = 1.0f;
        this.jumpPower = 10.0f;
        this.dashDistance = 15.0f;
        this.boostSpeed = 100.0f;
        this.boostDuration = 2.0f;
        this.boostCooldown = 5.0f;
        
        // Initialize weapons
        this.primaryWeapon = 0;
        this.secondaryWeapon = 1;
        this.specialWeapon = 2;
        this.weaponSlots = 3;
        this.weapons = new java.util.ArrayList<>();
        this.currentWeaponIndex = 0;
        this.weaponCooldown = 0.0f;
        this.lastFireTime = 0.0f;
        
        // Initialize equipment and upgrades
        this.equipment = new java.util.HashMap<>();
        this.upgrades = new java.util.ArrayList<>();
        this.enginePower = 1.0f;
        this.shieldRegenRate = 2.0f;
        this.energyRegenRate = 5.0f;
        this.cargoCapacity = 100.0f;
        this.currentCargoWeight = 0.0f;
        
        // Initialize skills and abilities
        this.skills = new java.util.HashMap<>();
        this.abilities = new java.util.HashSet<>();
        this.abilityCooldowns = 0.0f;
        this.abilityTimers = new java.util.HashMap<>();
        
        // Initialize AI and control
        this.isHuman = true;
        this.controlType = "keyboard";
        this.aiPilot = false;
        this.aiAggression = 0.5f;
        this.aiAccuracy = 0.5f;
        this.aiReactionTime = 0.1f;
        
        // Initialize state management
        this.currentPlayerState = PlayerState.IDLE;
        this.previousPlayerState = PlayerState.IDLE;
        this.stateTimer = 0.0f;
        this.isAlive = true;
        this.isInvulnerable = false;
        this.invulnerabilityTime = 0.0f;
        this.isInVehicle = false;
        this.vehicle = null;
        
        // Initialize multiplayer
        this.playerName = name;
        this.playerId = hashCode();
        this.team = "neutral";
        this.isLocalPlayer = true;
        this.ping = 0.0f;
        this.isConnected = true;
        
        // Initialize progression
        this.unlockedShips = new java.util.ArrayList<>();
        this.completedMissions = new java.util.ArrayList<>();
        this.statistics = new java.util.HashMap<>();
        this.achievements = new java.util.ArrayList<>();
        this.playTime = 0.0f;
        this.lastSaveTime = System.currentTimeMillis();
        
        // Initialize communication
        this.voiceChatEnabled = true;
        this.textChatEnabled = true;
        this.recentMessages = new java.util.ArrayList<>();
        this.currentChannel = "local";
        
        // Initialize environment interaction
        this.canDock = true;
        this.canTrade = true;
        this.canMine = true;
        this.miningPower = 1.0f;
        this.scanningRange = 100.0f;
        
        // Initialize quest system
        this.activeQuests = new java.util.ArrayList<>();
        this.completedQuests = new java.util.ArrayList<>();
        this.currentQuest = null;
        
        // Add specific components
        addComponent(new PlayerInputComponent());
        addComponent(new PlayerPhysicsComponent());
        addComponent(new PlayerCombatComponent());
        
        // Initialize default equipment
        initializeDefaultEquipment();
        
        Logger.info("Player", "Created player: " + name);
    }
    
    private void initializeDefaultEquipment() {
        // Add default weapons
        weapons.add(new Weapon("Laser Cannon", Weapon.Type.PRIMARY, 25, 0.2f, 100.0f, 50));
        weapons.add(new Weapon("Missile Launcher", Weapon.Type.SECONDARY, 50, 1.0f, 80.0f, 20));
        weapons.add(new Weapon("Plasma Burst", Weapon.Type.SPECIAL, 75, 0.5f, 120.0f, 10));
        
        // Add default skills
        skills.put("pilot", 1);
        skills.put("gunner", 1);
        skills.put("engineer", 1);
        skills.put("navigator", 1);
        
        // Add default abilities
        abilities.add("boost");
        abilities.add("dash");
        abilities.add("shield_recharge");
        abilities.add("emergency_repair");
    }
    
    @Override
    public void update(double deltaTime) {
        super.update(deltaTime);
        
        if (!isAlive) return;
        
        // Update player-specific systems
        updateStats(deltaTime);
        updateWeapons(deltaTime);
        updateAbilities(deltaTime);
        updateState(deltaTime);
        updateAI(deltaTime);
        updateProgression(deltaTime);
        
        // Handle input (if human player)
        if (isHuman && !isInVehicle) {
            handleInput();
        }
    }
    
    private void updateStats(double deltaTime) {
        // Regenerate shield
        if (shield < maxShield) {
            shield = Math.min(maxShield, shield + (int) (shieldRegenRate * deltaTime));
        }
        
        // Regenerate energy
        if (energy < maxEnergy) {
            energy = Math.min(maxEnergy, energy + energyRegenRate * (float) deltaTime);
        }
        
        // Handle invulnerability
        if (isInvulnerable) {
            invulnerabilityTime -= deltaTime;
            if (invulnerabilityTime <= 0) {
                isInvulnerable = false;
            }
        }
        
        // Check death
        if (health <= 0 && isAlive) {
            die();
        }
    }
    
    private void updateWeapons(double deltaTime) {
        // Update weapon cooldowns
        if (weaponCooldown > 0) {
            weaponCooldown -= deltaTime;
        }
        
        // Update current weapon
        if (currentWeaponIndex < weapons.size()) {
            Weapon currentWeapon = weapons.get(currentWeaponIndex);
            currentWeapon.update(deltaTime);
        }
    }
    
    private void updateAbilities(double deltaTime) {
        // Update ability cooldowns
        for (String ability : abilities) {
            float cooldown = abilityTimers.getOrDefault(ability, 0.0f);
            if (cooldown > 0) {
                abilityTimers.put(ability, cooldown - (float) deltaTime);
            }
        }
    }
    
    private void updateState(double deltaTime) {
        stateTimer += deltaTime;
        
        // State-specific updates
        switch (currentPlayerState) {
            case COMBAT:
                updateCombatState(deltaTime);
                break;
            case EXPLORING:
                updateExploringState(deltaTime);
                break;
            case TRADING:
                updateTradingState(deltaTime);
                break;
            case DOCKED:
                updateDockedState(deltaTime);
                break;
            case DEAD:
                updateDeadState(deltaTime);
                break;
        }
    }
    
    private void updateAI(double deltaTime) {
        if (!aiPilot) return;
        
        // Simple AI behavior
        float reactionDelay = aiReactionTime;
        
        // AI will make decisions based on situation
        if (health < maxHealth * 0.3f) {
            // Low health - become defensive
            if (canUseAbility("emergency_repair")) {
                useAbility("emergency_repair");
            }
        }
        
        // AI combat behavior
        if (aiAggression > 0.5f && hasEnemiesNearby()) {
            enterCombatState();
        }
    }
    
    private void updateProgression(double deltaTime) {
        playTime += deltaTime;
        
        // Check for level up
        int experienceNeeded = level * 1000;
        if (experience >= experienceNeeded) {
            levelUp();
        }
        
        // Auto-save periodically
        if (System.currentTimeMillis() - lastSaveTime > 300000) { // 5 minutes
            saveProgress();
            lastSaveTime = System.currentTimeMillis();
        }
    }
    
    private void handleInput() {
        // This would integrate with InputManager
        // For now, just placeholder methods
        
        // Movement is handled in physics component
        // Combat is handled in combat component
    }
    
    // Combat methods
    public void fireWeapon(Weapon.Type weaponType) {
        if (weaponCooldown > 0) return;
        
        Weapon weapon = getWeapon(weaponType);
        if (weapon != null && weapon.canFire()) {
            weapon.fire();
            weaponCooldown = weapon.getCooldown();
            lastFireTime = System.currentTimeMillis() / 1000.0f;
            
            // Consume energy
            energy = Math.max(0, energy - weapon.getEnergyCost());
            
            Logger.debug("Player", name + " fired " + weapon.getName());
        }
    }
    
    public void switchWeapon(int index) {
        if (index >= 0 && index < weapons.size()) {
            currentWeaponIndex = index;
            Logger.debug("Player", name + " switched to weapon " + index);
        }
    }
    
    public void useAbility(String abilityName) {
        if (!abilities.contains(abilityName)) return;
        
        float cooldown = abilityTimers.getOrDefault(abilityName, 0.0f);
        if (cooldown > 0) return;
        
        switch (abilityName) {
            case "boost":
                activateBoost();
                break;
            case "dash":
                activateDash();
                break;
            case "shield_recharge":
                activateShieldRecharge();
                break;
            case "emergency_repair":
                activateEmergencyRepair();
                break;
        }
        
        // Set ability cooldown
        abilityTimers.put(abilityName, getAbilityCooldown(abilityName));
    }
    
    private void activateBoost() {
        // Activate speed boost
        velocity.add(new Vector3f().sub(velocity).normalize().mul(boostSpeed));
        Logger.debug("Player", name + " activated boost");
    }
    
    private void activateDash() {
        // Activate dash maneuver
        Vector3f dashDirection = getMovementDirection();
        if (dashDirection.length() > 0) {
            position.add(dashDirection.mul(dashDistance));
        }
        Logger.debug("Player", name + " activated dash");
    }
    
    private void activateShieldRecharge() {
        // Emergency shield recharge
        shield = Math.min(maxShield, shield + maxShield / 2);
        Logger.debug("Player", name + " activated shield recharge");
    }
    
    private void activateEmergencyRepair() {
        // Emergency hull repair
        health = Math.min(maxHealth, health + maxHealth / 3);
        Logger.debug("Player", name + " activated emergency repair");
    }
    
    // State management
    public void enterCombatState() {
        changeState(PlayerState.COMBAT);
    }
    
    public void enterExploringState() {
        changeState(PlayerState.EXPLORING);
    }
    
    public void enterTradingState() {
        changeState(PlayerState.TRADING);
    }
    
    public void enterDockedState() {
        changeState(PlayerState.DOCKED);
    }
    
    private void changeState(PlayerState newState) {
        if (currentPlayerState != newState) {
            previousPlayerState = currentPlayerState;
            currentPlayerState = newState;
            stateTimer = 0.0f;
            
            Logger.debug("Player", name + " changed state from " + previousPlayerState + " to " + newState);
        }
    }
    
    private void updateCombatState(double deltaTime) {
        // Combat-specific logic
        if (health < maxHealth * 0.2f && canUseAbility("shield_recharge")) {
            useAbility("shield_recharge");
        }
    }
    
    private void updateExploringState(double deltaTime) {
        // Exploration-specific logic
        if (hasNearbyInterestingObjects()) {
            // Scan or investigate
        }
    }
    
    private void updateTradingState(double deltaTime) {
        // Trading-specific logic
    }
    
    private void updateDockedState(double deltaTime) {
        // Docked-specific logic
    }
    
    private void updateDeadState(double deltaTime) {
        // Respawn logic
        if (stateTimer > 5.0f) { // 5 second respawn
            respawn();
        }
    }
    
    // Progression methods
    private void levelUp() {
        level++;
        experience -= level * 1000;
        
        // Increase stats
        maxHealth += 10;
        maxEnergy += 5;
        maxShield += 5;
        
        // Restore all stats
        health = maxHealth;
        energy = maxEnergy;
        shield = maxShield;
        
        // Unlock new abilities
        if (level % 5 == 0) {
            unlockRandomAbility();
        }
        
        Logger.info("Player", name + " leveled up to " + level);
    }
    
    private void unlockRandomAbility() {
        String[] availableAbilities = {"advanced_targeting", "energy_overload", "stealth_mode", "EMP_blast"};
        String randomAbility = availableAbilities[(int) (Math.random() * availableAbilities.length)];
        abilities.add(randomAbility);
        
        Logger.info("Player", name + " unlocked new ability: " + randomAbility);
    }
    
    // Health and damage
    @Override
    public void takeDamage(int damage) {
        if (isInvulnerable) return;
        
        // Apply shield damage first
        int shieldDamage = Math.min(shield, damage);
        shield -= shieldDamage;
        damage -= shieldDamage;
        
        // Apply remaining damage to health
        if (damage > 0) {
            health -= damage;
            
            if (health <= 0) {
                die();
            } else {
                // Brief invulnerability after taking damage
                isInvulnerable = true;
                invulnerabilityTime = 1.0f;
            }
        }
        
        Logger.debug("Player", name + " took " + damage + " damage (Shield: " + shield + ", Health: " + health + ")");
    }
    
    private void die() {
        isAlive = false;
        changeState(PlayerState.DEAD);
        
        // Drop some cargo
        dropCargo();
        
        Logger.warn("Player", name + " has died!");
    }
    
    private void respawn() {
        isAlive = true;
        health = maxHealth;
        energy = maxEnergy;
        shield = maxShield;
        position.set(0, 0, 0); // Respawn at origin
        
        changeState(PlayerState.EXPLORING);
        
        Logger.info("Player", name + " has respawned");
    }
    
    // Utility methods
    private boolean canUseAbility(String abilityName) {
        return abilities.contains(abilityName) && 
               abilityTimers.getOrDefault(abilityName, 0.0f) <= 0;
    }
    
    private float getAbilityCooldown(String abilityName) {
        // Return appropriate cooldown for each ability
        switch (abilityName) {
            case "boost": return 10.0f;
            case "dash": return 3.0f;
            case "shield_recharge": return 30.0f;
            case "emergency_repair": return 60.0f;
            default: return 15.0f;
        }
    }
    
    private Weapon getWeapon(Weapon.Type type) {
        for (Weapon weapon : weapons) {
            if (weapon.getType() == type) {
                return weapon;
            }
        }
        return null;
    }
    
    private boolean hasEnemiesNearby() {
        // Check for nearby enemies
        // This would iterate through game objects and check for enemy tags
        return false; // Placeholder
    }
    
    private boolean hasNearbyInterestingObjects() {
        // Check for interesting objects to explore
        return false; // Placeholder
    }
    
    private Vector3f getMovementDirection() {
        // Get current movement direction from input
        return new Vector3f(1, 0, 0); // Placeholder
    }
    
    private void dropCargo() {
        // Drop some cargo when dying
        currentCargoWeight *= 0.5f; // Lose half cargo
    }
    
    private void saveProgress() {
        // Save player progress
        Logger.debug("Player", "Auto-saving progress for " + name);
    }
    
    // Getters and setters
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public float getEnergy() { return energy; }
    public float getMaxEnergy() { return maxEnergy; }
    public int getShield() { return shield; }
    public int getMaxShield() { return maxShield; }
    public int getExperience() { return experience; }
    public int getLevel() { return level; }
    public int getCredits() { return credits; }
    public float getMaxSpeed() { return maxSpeed; }
    public float getAccelerationValue() { return acceleration; }
    public float getManeuverability() { return maneuverability; }
    public PlayerState getCurrentPlayerState() { return currentPlayerState; }
    public boolean isAlive() { return isAlive; }
    public boolean isInvulnerable() { return isInvulnerable; }
    public boolean isInVehicle() { return isInVehicle; }
    public String getPlayerName() { return playerName; }
    public int getPlayerId() { return playerId; }
    public String getTeam() { return team; }
    public boolean isLocalPlayer() { return isLocalPlayer; }
    public float getPing() { return ping; }
    public float getPlayTime() { return playTime; }
    public java.util.List<Weapon> getWeapons() { return new java.util.ArrayList<>(weapons); }
    public Weapon getCurrentWeapon() { 
        return currentWeaponIndex < weapons.size() ? weapons.get(currentWeaponIndex) : null; 
    }
    public int getCurrentWeaponIndex() { return currentWeaponIndex; }
    public java.util.Set<String> getAbilities() { return new java.util.HashSet<>(abilities); }
    public java.util.Map<String, Integer> getSkills() { return new java.util.HashMap<>(skills); }
    public java.util.List<String> getUnlockedShips() { return new java.util.ArrayList<>(unlockedShips); }
    public java.util.Map<String, Integer> getStatistics() { return new java.util.HashMap<>(statistics); }
    
    public void setHealth(int health) { this.health = Math.max(0, Math.min(maxHealth, health)); }
    public void setMaxHealth(int maxHealth) { this.maxHealth = Math.max(1, maxHealth); }
    public void setEnergy(float energy) { this.energy = Math.max(0, Math.min(maxEnergy, energy)); }
    public void setMaxEnergy(float maxEnergy) { this.maxEnergy = Math.max(1, maxEnergy); }
    public void setShield(int shield) { this.shield = Math.max(0, Math.min(maxShield, shield)); }
    public void setMaxShield(int maxShield) { this.maxShield = Math.max(1, maxShield); }
    public void setExperience(int experience) { this.experience = Math.max(0, experience); }
    public void setCredits(int credits) { this.credits = Math.max(0, credits); }
    public void setMaxSpeed(float maxSpeed) { this.maxSpeed = Math.max(0, maxSpeed); }
    public void setAcceleration(float acceleration) { this.acceleration = Math.max(0, acceleration); }
    public void setManeuverability(float maneuverability) { this.maneuverability = Math.max(0, maneuverability); }
    public void setPlayerName(String playerName) { this.playerName = playerName; }
    public void setTeam(String team) { this.team = team; }
    public void setLocalPlayer(boolean localPlayer) { this.isLocalPlayer = localPlayer; }
    public void setPing(float ping) { this.ping = Math.max(0, ping); }
    public void setInVehicle(boolean inVehicle) { this.isInVehicle = inVehicle; }
    public void setVehicle(GameObject vehicle) { this.vehicle = vehicle; }
    
    // Inner enums and classes
    public enum PlayerState {
        IDLE, MOVING, COMBAT, EXPLORING, TRADING, DOCKED, DEAD
    }
    
    public static class Weapon {
        public enum Type { PRIMARY, SECONDARY, SPECIAL }
        
        private final String name;
        private final Type type;
        private final int damage;
        private final float cooldown;
        private final float range;
        private final int ammunition;
        private int currentAmmo;
        private float lastFireTime;
        private boolean overheated;
        private float overheatTimer;
        
        public Weapon(String name, Type type, int damage, float cooldown, float range, int ammunition) {
            this.name = name;
            this.type = type;
            this.damage = damage;
            this.cooldown = cooldown;
            this.range = range;
            this.ammunition = ammunition;
            this.currentAmmo = ammunition;
            this.lastFireTime = 0.0f;
            this.overheated = false;
            this.overheatTimer = 0.0f;
        }
        
        public boolean canFire() {
            return !overheated && currentAmmo > 0 && 
                   (System.currentTimeMillis() / 1000.0f - lastFireTime) >= cooldown;
        }
        
        public void fire() {
            if (canFire()) {
                lastFireTime = System.currentTimeMillis() / 1000.0f;
                currentAmmo--;
                
                // Check for overheating
                if (currentAmmo <= ammunition * 0.1f) { // 10% remaining
                    overheated = true;
                    overheatTimer = 5.0f; // 5 second cooldown
                }
            }
        }
        
        public void update(double deltaTime) {
            if (overheated) {
                overheatTimer -= deltaTime;
                if (overheatTimer <= 0) {
                    overheated = false;
                    overheatTimer = 0;
                }
            }
        }
        
        public String getName() { return name; }
        public Type getType() { return type; }
        public int getDamage() { return damage; }
        public float getCooldown() { return cooldown; }
        public float getRange() { return range; }
        public int getAmmunition() { return ammunition; }
        public int getCurrentAmmo() { return currentAmmo; }
        public boolean isOverheated() { return overheated; }
        public float getEnergyCost() { return type == Type.PRIMARY ? 5.0f : type == Type.SECONDARY ? 10.0f : 15.0f; }
    }
    
    public static class Equipment {
        private final String name;
        private final Equipment.Type type;
        private final float bonus;
        private final int level;
        private final int cost;
        
        public Equipment(String name, Type type, float bonus, int level, int cost) {
            this.name = name;
            this.type = type;
            this.bonus = bonus;
            this.level = level;
            this.cost = cost;
        }
        
        public enum Type { ENGINE, WEAPON, SHIELD, CARGO, SPECIAL }
        
        public String getName() { return name; }
        public Type getType() { return type; }
        public float getBonus() { return bonus; }
        public int getLevel() { return level; }
        public int getCost() { return cost; }
    }
    
    public static class Upgrade {
        private final String name;
        private final String description;
        private final int cost;
        private final Upgrade.Type type;
        private final float effect;
        
        public Upgrade(String name, String description, int cost, Type type, float effect) {
            this.name = name;
            this.description = description;
            this.cost = cost;
            this.type = type;
            this.effect = effect;
        }
        
        public enum Type { STAT_BOOST, NEW_ABILITY, EQUIPMENT_SLOT, VEHICLE }
        
        public String getName() { return name; }
        public String getDescription() { return description; }
        public int getCost() { return cost; }
        public Type getType() { return type; }
        public float getEffect() { return effect; }
    }
    
    public static class Achievement {
        private final String name;
        private final String description;
        private final Achievement.Type type;
        private final int requirement;
        private final int reward;
        private boolean unlocked;
        private long unlockTime;
        
        public Achievement(String name, String description, Type type, int requirement, int reward) {
            this.name = name;
            this.description = description;
            this.type = type;
            this.requirement = requirement;
            this.reward = reward;
            this.unlocked = false;
            this.unlockTime = 0;
        }
        
        public enum Type { KILLS, EXPLORATION, COLLECTION, TIME, SPECIAL }
        
        public void unlock() {
            if (!unlocked) {
                unlocked = true;
                unlockTime = System.currentTimeMillis();
                Logger.info("Player", "Achievement unlocked: " + name);
            }
        }
        
        public String getName() { return name; }
        public String getDescription() { return description; }
        public Type getType() { return type; }
        public int getRequirement() { return requirement; }
        public int getReward() { return reward; }
        public boolean isUnlocked() { return unlocked; }
        public long getUnlockTime() { return unlockTime; }
    }
    
    public static class Quest {
        private final String name;
        private final String description;
        private final Quest.Type type;
        private final int objectiveCount;
        private int currentProgress;
        private final int reward;
        private final java.util.List<String> requirements;
        private boolean completed;
        private boolean accepted;
        
        public Quest(String name, String description, Type type, int objectiveCount, int reward) {
            this.name = name;
            this.description = description;
            this.type = type;
            this.objectiveCount = objectiveCount;
            this.currentProgress = 0;
            this.reward = reward;
            this.requirements = new java.util.ArrayList<>();
            this.completed = false;
            this.accepted = false;
        }
        
        public enum Type { KILL, COLLECT, DELIVER, EXPLORE, SPECIAL }
        
        public void accept() {
            accepted = true;
        }
        
        public void complete() {
            completed = true;
        }
        
        public void updateProgress(int amount) {
            currentProgress = Math.min(objectiveCount, currentProgress + amount);
            if (currentProgress >= objectiveCount && !completed) {
                complete();
            }
        }
        
        public String getName() { return name; }
        public String getDescription() { return description; }
        public Type getType() { return type; }
        public int getObjectiveCount() { return objectiveCount; }
        public int getCurrentProgress() { return currentProgress; }
        public int getReward() { return reward; }
        public java.util.List<String> getRequirements() { return new java.util.ArrayList<>(requirements); }
        public boolean isCompleted() { return completed; }
        public boolean isAccepted() { return accepted; }
    }
    
    // Component implementations
    private class PlayerInputComponent implements Component {
        private GameObject gameObject;
        
        @Override
        public void initialize() {
            // Initialize player input
        }
        
        @Override
        public void update(double deltaTime) {
            // Handle player input
        }
        
        @Override
        public void cleanup() {
            // Cleanup input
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
            return new PlayerInputComponent();
        }
    }
    
    private class PlayerPhysicsComponent implements Component {
        private GameObject gameObject;
        
        @Override
        public void initialize() {
            enablePhysics(mass);
        }
        
        @Override
        public void update(double deltaTime) {
            // Apply player-specific physics
            if (rigidBody != null) {
                // Apply player movement forces
            }
        }
        
        @Override
        public void cleanup() {
            // Cleanup physics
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
            return new PlayerPhysicsComponent();
        }
    }
    
    private class PlayerCombatComponent implements Component {
        private GameObject gameObject;
        
        @Override
        public void initialize() {
            // Initialize combat
        }
        
        @Override
        public void update(double deltaTime) {
            // Handle combat logic
        }
        
        @Override
        public void cleanup() {
            // Cleanup combat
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
            return new PlayerCombatComponent();
        }
    }
}