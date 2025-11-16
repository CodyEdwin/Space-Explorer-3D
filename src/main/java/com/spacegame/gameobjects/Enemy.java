package com.spacegame.gameobjects;

import com.spacegame.util.Logger;
import com.spacegame.graphics.*;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Advanced Enemy AI class for the 3D space exploration game
 * Features:
 * - Multiple AI behaviors (aggressive, defensive, patrol, etc.)
 * - State machine for AI states
 * - Pathfinding and navigation
 * - Squad coordination
 * - Adaptive difficulty
 * - Learning and memory system
 * - Equipment and upgrades
 */
public class Enemy extends GameObject {
    
    // AI Properties
    private AIType aiType;
    private AIDifficulty difficulty;
    private float aggression;
    private float intelligence;
    private float reactionTime;
    private float accuracy;
    private float awareness;
    
    // AI State Management
    private AIState currentAIState;
    private AIState previousAIState;
    private float stateTimer;
    private final Map<AIState, Float> stateDurations;
    private boolean isAggro;
    private float aggroRange;
    private float loseAggroRange;
    
    // Combat Properties
    private int health;
    private int maxHealth;
    private int damage;
    private int armor;
    private float attackRange;
    private float attackCooldown;
    private float lastAttackTime;
    private List<Weapon> weapons;
    private boolean isAlive;
    private int currentWeaponIndex;
    private boolean canRangedAttack;
    private boolean canMeleeAttack;
    
    // Behavior and Tactics
    private BehaviorType behaviorType;
    private final List<Vector3f> patrolPoints;
    private int currentPatrolIndex;
    private float patrolSpeed;
    private float chaseSpeed;
    private float retreatHealth;
    private float formationOffset;
    private boolean isLeader;
    private List<Enemy> squadMembers;
    private Enemy squadLeader;
    
    // Navigation and Movement
    private boolean hasPathfinding;
    private final List<Vector3f> currentPath;
    private int pathIndex;
    private float repathInterval;
    private float lastRepathTime;
    private float avoidanceRadius;
    private boolean canJump;
    private float jumpPower;
    
    // Targeting and Perception
    private GameObject currentTarget;
    private final Set<GameObject> knownTargets;
    private final Map<GameObject, Float> targetMemory;
    private float sightRange;
    private float hearingRange;
    private float detectionRadius;
    private boolean canDetectStealth;
    private float detectionChance;
    
    // Equipment and Upgrades
    private final Map<String, Equipment> equipment;
    private final List<Upgrade> upgrades;
    private int level;
    private int experience;
    private int creditsDrop;
    private final List<String> lootTable;
    
    // Adaptive AI
    private boolean adaptiveAI;
    private int playerKills;
    private int timesDamaged;
    private float averageDamageTaken;
    private float learningRate;
    private final Map<String, Float> playerBehaviorMemory;
    private int difficultyAdjustments;
    
    // Special Abilities
    private final Set<String> specialAbilities;
    private final Map<String, Float> abilityCooldowns;
    private boolean canCallReinforcements;
    private int reinforcementCount;
    private float reinforcementCooldown;
    private boolean canTeleport;
    private float teleportCooldown;
    private boolean canInvisibility;
    private float invisibilityCooldown;
    
    // Group Behavior
    private String faction;
    private String enemyType;
    private float groupCooperation;
    private boolean sharesInformation;
    private float communicationRange;
    private final List<Enemy> nearbyAllies;
    
    // Audio and Visual
    private String[] vocalizationSounds;
    private String[] attackSounds;
    private String[] deathSound;
    private boolean makeNoise;
    private float noiseRadius;
    private String[] visualEffects;
    
    // Statistics and Tracking
    private int totalDamageDealt;
    private int totalDamageReceived;
    private int enemiesKilled;
    private long totalAliveTime;
    private int timesFlanked;
    private int timesOutnumbered;
    private float averageResponseTime;
    
    // Despawn and Lifecycle
    private boolean isElite;
    private boolean isBoss;
    private String bossPhase;
    private int phaseHealthThreshold;
    private float despawnTimer;
    private boolean canRespawn;
    private float respawnTime;
    private Vector3f respawnPoint;
    
    public Enemy(String name) {
        super(name);
        
        // Initialize AI properties
        this.aiType = AIType.BASIC;
        this.difficulty = AIDifficulty.NORMAL;
        this.aggression = 0.5f;
        this.intelligence = 0.5f;
        this.reactionTime = 0.5f;
        this.accuracy = 0.5f;
        this.awareness = 0.5f;
        
        // Initialize AI state management
        this.currentAIState = AIState.IDLE;
        this.previousAIState = AIState.IDLE;
        this.stateTimer = 0.0f;
        this.stateDurations = new ConcurrentHashMap<>();
        this.isAggro = false;
        this.aggroRange = 50.0f;
        this.loseAggroRange = 75.0f;
        
        // Initialize combat properties
        this.maxHealth = 50;
        this.health = maxHealth;
        this.damage = 15;
        this.armor = 5;
        this.attackRange = 10.0f;
        this.attackCooldown = 2.0f;
        this.lastAttackTime = 0.0f;
        this.weapons = new ArrayList<>();
        this.currentWeaponIndex = 0;
        this.canRangedAttack = true;
        this.canMeleeAttack = false;
        
        // Initialize behavior and tactics
        this.behaviorType = BehaviorType.AGGRESSIVE;
        this.patrolPoints = new ArrayList<>();
        this.currentPatrolIndex = 0;
        this.patrolSpeed = 5.0f;
        this.chaseSpeed = 10.0f;
        this.retreatHealth = 0.2f;
        this.formationOffset = 5.0f;
        this.isLeader = false;
        this.squadMembers = new ArrayList<>();
        this.squadLeader = null;
        
        // Initialize navigation
        this.hasPathfinding = false;
        this.currentPath = new ArrayList<>();
        this.pathIndex = 0;
        this.repathInterval = 2.0f;
        this.lastRepathTime = 0.0f;
        this.avoidanceRadius = 2.0f;
        this.canJump = false;
        this.jumpPower = 0.0f;
        
        // Initialize targeting
        this.currentTarget = null;
        this.knownTargets = new HashSet<>();
        this.targetMemory = new ConcurrentHashMap<>();
        this.sightRange = 30.0f;
        this.hearingRange = 15.0f;
        this.detectionRadius = 25.0f;
        this.canDetectStealth = false;
        this.detectionChance = 0.5f;
        
        // Initialize equipment
        this.equipment = new ConcurrentHashMap<>();
        this.upgrades = new ArrayList<>();
        this.level = 1;
        this.experience = 0;
        this.creditsDrop = 50;
        this.lootTable = new ArrayList<>();
        
        // Initialize adaptive AI
        this.adaptiveAI = false;
        this.playerKills = 0;
        this.timesDamaged = 0;
        this.averageDamageTaken = 0.0f;
        this.learningRate = 0.1f;
        this.playerBehaviorMemory = new ConcurrentHashMap<>();
        this.difficultyAdjustments = 0;
        
        // Initialize special abilities
        this.specialAbilities = new HashSet<>();
        this.abilityCooldowns = new ConcurrentHashMap<>();
        this.canCallReinforcements = false;
        this.reinforcementCount = 0;
        this.reinforcementCooldown = 30.0f;
        this.canTeleport = false;
        this.teleportCooldown = 60.0f;
        this.canInvisibility = false;
        this.invisibilityCooldown = 45.0f;
        
        // Initialize group behavior
        this.faction = "hostile";
        this.enemyType = "basic";
        this.groupCooperation = 0.5f;
        this.sharesInformation = true;
        this.communicationRange = 100.0f;
        this.nearbyAllies = new ArrayList<>();
        
        // Initialize audio and visual
        this.vocalizationSounds = new String[0];
        this.attackSounds = new String[0];
        this.deathSound = new String[0];
        this.makeNoise = true;
        this.noiseRadius = 10.0f;
        this.visualEffects = new String[0];
        
        // Initialize statistics
        this.totalDamageDealt = 0;
        this.totalDamageReceived = 0;
        this.enemiesKilled = 0;
        this.totalAliveTime = System.currentTimeMillis();
        this.timesFlanked = 0;
        this.timesOutnumbered = 0;
        this.averageResponseTime = 0.5f;
        
        // Initialize despawn and lifecycle
        this.isElite = false;
        this.isBoss = false;
        this.bossPhase = "phase1";
        this.phaseHealthThreshold = 50;
        this.despawnTimer = 0.0f;
        this.canRespawn = false;
        this.respawnTime = 30.0f;
        this.respawnPoint = new Vector3f();
        
        // Add AI components
        addComponent(new EnemyAIComponent());
        addComponent(new EnemyCombatComponent());
        addComponent(new EnemyNavigationComponent());
        
        // Initialize default equipment
        initializeDefaultEquipment();
        
        Logger.info("Enemy", "Created enemy: " + name);
    }
    
    private void initializeDefaultEquipment() {
        // Add default weapons based on AI type
        weapons.add(new Weapon("Basic Blaster", Weapon.Type.RANGED, 15, 1.5f, 25.0f));
        weapons.add(new Weapon("Melee Strike", Weapon.Type.MELEE, 20, 0.8f, 2.0f));
        
        // Add default special abilities
        if (aiType == AIType.ELITE) {
            specialAbilities.add("enhanced_accuracy");
            specialAbilities.add("rapid_fire");
        } else if (aiType == AIType.BOSS) {
            specialAbilities.add("area_attack");
            specialAbilities.add("enrage");
            specialAbilities.add("summon_minions");
        }
    }
    
    @Override
    public void update(double deltaTime) {
        super.update(deltaTime);
        
        if (!active) return;
        
        // Update AI system
        updateAI(deltaTime);
        
        // Update targeting and perception
        updateTargeting(deltaTime);
        
        // Update behavior
        updateBehavior(deltaTime);
        
        // Update combat
        updateCombat(deltaTime);
        
        // Update abilities
        updateAbilities(deltaTime);
        
        // Update group behavior
        updateGroupBehavior(deltaTime);
        
        // Update statistics
        updateStatistics(deltaTime);
        
        // Check boss phases
        if (isBoss) {
            checkBossPhases();
        }
        
        // Handle adaptive AI
        if (adaptiveAI) {
            updateAdaptiveAI(deltaTime);
        }
    }
    
    private void updateAI(double deltaTime) {
        stateTimer += deltaTime;
        
        // State machine for AI behavior
        switch (currentAIState) {
            case IDLE:
                updateIdleState(deltaTime);
                break;
            case PATROL:
                updatePatrolState(deltaTime);
                break;
            case INVESTIGATE:
                updateInvestigateState(deltaTime);
                break;
            case CHASE:
                updateChaseState(deltaTime);
                break;
            case ATTACK:
                updateAttackState(deltaTime);
                break;
            case RETREAT:
                updateRetreatState(deltaTime);
                break;
            case DEAD:
                updateDeadState(deltaTime);
                break;
        }
        
        // Check for state transitions
        checkStateTransitions();
    }
    
    private void updateTargeting(double deltaTime) {
        // Update known targets
        for (GameObject target : new HashSet<>(knownTargets)) {
            if (target == null || !target.isActive()) {
                knownTargets.remove(target);
                targetMemory.remove(target);
            } else {
                // Update target memory timer
                float memoryTime = targetMemory.getOrDefault(target, 0.0f);
                targetMemory.put(target, memoryTime + (float) deltaTime);
                
                // Forget old targets
                if (memoryTime > 30.0f) { // 30 second memory
                    knownTargets.remove(target);
                    targetMemory.remove(target);
                }
            }
        }
        
        // Scan for new targets
        scanForTargets();
        
        // Update current target
        if (currentTarget == null || !isValidTarget(currentTarget)) {
            selectNewTarget();
        }
    }
    
    private void updateBehavior(double deltaTime) {
        switch (behaviorType) {
            case AGGRESSIVE:
                updateAggressiveBehavior(deltaTime);
                break;
            case DEFENSIVE:
                updateDefensiveBehavior(deltaTime);
                break;
            case PATROL:
                updatePatrolBehavior(deltaTime);
                break;
            case AMBUSH:
                updateAmbushBehavior(deltaTime);
                break;
            case SWARM:
                updateSwarmBehavior(deltaTime);
                break;
        }
        
        // Update pathfinding
        if (hasPathfinding && currentTarget != null) {
            updatePathfinding(deltaTime);
        }
    }
    
    private void updateCombat(double deltaTime) {
        if (currentTarget == null || !canAttack(currentTarget)) return;
        
        float distance = position.distance(currentTarget.getPosition());
        
        if (distance <= attackRange) {
            // In attack range
            if (canRangedAttack && distance > 2.0f) {
                // Ranged attack
                if (System.currentTimeMillis() / 1000.0f - lastAttackTime >= attackCooldown) {
                    performRangedAttack();
                }
            } else if (canMeleeAttack && distance <= 2.0f) {
                // Melee attack
                if (System.currentTimeMillis() / 1000.0f - lastAttackTime >= attackCooldown * 0.5f) {
                    performMeleeAttack();
                }
            }
        } else if (distance <= aggroRange) {
            // Move closer to target
            moveTowardsTarget();
        } else {
            // Target out of range, lose aggro
            if (distance > loseAggroRange) {
                loseAggro();
            }
        }
    }
    
    private void updateAbilities(double deltaTime) {
        // Update ability cooldowns
        for (String ability : specialAbilities) {
            float cooldown = abilityCooldowns.getOrDefault(ability, 0.0f);
            if (cooldown > 0) {
                abilityCooldowns.put(ability, cooldown - (float) deltaTime);
            }
        }
        
        // Use abilities based on situation
        if (currentTarget != null) {
            useOffensiveAbilities();
        }
        
        if (health < maxHealth * 0.3f) {
            useDefensiveAbilities();
        }
        
        // Boss-specific abilities
        if (isBoss) {
            useBossAbilities();
        }
    }
    
    private void updateGroupBehavior(double deltaTime) {
        // Find nearby allies
        findNearbyAllies();
        
        // Coordinate with squad
        if (isLeader && !squadMembers.isEmpty()) {
            coordinateSquad();
        }
        
        // Follow squad leader
        if (squadLeader != null && !isLeader) {
            followSquadLeader();
        }
        
        // Share information
        if (sharesInformation) {
            shareTargetInformation();
        }
    }
    
    private void updateStatistics(double deltaTime) {
        totalAliveTime = System.currentTimeMillis() - totalAliveTime;
        
        // Update average response time
        float currentResponseTime = reactionTime;
        averageResponseTime = (averageResponseTime * 0.9f) + (currentResponseTime * 0.1f);
    }
    
    // State-specific updates
    private void updateIdleState(double deltaTime) {
        // Idle behavior - look for targets or patrol
        if (knownTargets.isEmpty()) {
            if (!patrolPoints.isEmpty()) {
                setAIState(AIState.PATROL);
            }
        } else {
            setAIState(AIState.INVESTIGATE);
        }
    }
    
    private void updatePatrolState(double deltaTime) {
        if (patrolPoints.isEmpty()) return;
        
        Vector3f targetPatrolPoint = patrolPoints.get(currentPatrolIndex);
        float distance = position.distance(targetPatrolPoint);
        
        if (distance < 2.0f) {
            // Reached patrol point, move to next
            currentPatrolIndex = (currentPatrolIndex + 1) % patrolPoints.size();
        } else {
            // Move towards patrol point
            moveTowards(targetPatrolPoint);
        }
    }
    
    private void updateInvestigateState(double deltaTime) {
        // Investigate last known target position
        if (currentTarget != null) {
            Vector3f targetPos = currentTarget.getPosition();
            float distance = position.distance(targetPos);
            
            if (distance < 5.0f) {
                // Reached last known position
                if (canSeeTarget(currentTarget)) {
                    setAIState(AIState.CHASE);
                } else {
                    setAIState(AIState.IDLE);
                }
            } else {
                moveTowards(targetPos);
            }
        } else {
            setAIState(AIState.IDLE);
        }
    }
    
    private void updateChaseState(double deltaTime) {
        if (currentTarget == null) {
            setAIState(AIState.IDLE);
            return;
        }
        
        float distance = position.distance(currentTarget.getPosition());
        
        if (distance <= attackRange) {
            setAIState(AIState.ATTACK);
        } else if (distance > loseAggroRange) {
            setAIState(AIState.IDLE);
        } else {
            moveTowardsTarget();
        }
    }
    
    private void updateAttackState(double deltaTime) {
        if (currentTarget == null) {
            setAIState(AIState.IDLE);
            return;
        }
        
        float distance = position.distance(currentTarget.getPosition());
        
        if (distance > attackRange) {
            setAIState(AIState.CHASE);
        } else if (health <= maxHealth * retreatHealth) {
            setAIState(AIState.RETREAT);
        }
    }
    
    private void updateRetreatState(double deltaTime) {
        // Move to safe position or healing point
        Vector3f retreatPoint = findRetreatPoint();
        if (retreatPoint != null) {
            moveTowards(retreatPoint);
            
            // Check if safe
            if (position.distance(retreatPoint) < 5.0f) {
                if (health > maxHealth * 0.5f) {
                    setAIState(AIState.IDLE);
                }
            }
        }
    }
    
    private void updateDeadState(double deltaTime) {
        // Handle death
        if (canRespawn) {
            despawnTimer += deltaTime;
            if (despawnTimer >= respawnTime) {
                respawn();
            }
        }
    }
    
    // Behavior-specific updates
    private void updateAggressiveBehavior(double deltaTime) {
        // Aggressive behavior - seek and destroy
        if (currentTarget == null && !knownTargets.isEmpty()) {
            selectNewTarget();
        }
        
        if (currentTarget != null) {
            // Move aggressively towards target
            setAIState(AIState.CHASE);
        }
    }
    
    private void updateDefensiveBehavior(double deltaTime) {
        // Defensive behavior - hold position and defend
        if (currentTarget != null) {
            float distance = position.distance(currentTarget.getPosition());
            if (distance > attackRange * 1.5f) {
                // Move closer but stay somewhat defensive
                moveTowardsTarget();
            }
        }
    }
    
    private void updatePatrolBehavior(double deltaTime) {
        // Patrol behavior - move between waypoints
        setAIState(AIState.PATROL);
    }
    
    private void updateAmbushBehavior(double deltaTime) {
        // Ambush behavior - stay hidden and attack from surprise
        if (currentTarget != null && canSeeTarget(currentTarget)) {
            if (!isAggro) {
                // Surprise attack
                isAggro = true;
                useAbility("surprise_attack");
            }
            setAIState(AIState.ATTACK);
        }
    }
    
    private void updateSwarmBehavior(double deltaTime) {
        // Swarm behavior - coordinate with allies
        if (squadLeader != null) {
            // Follow squad leader's target
            currentTarget = squadLeader.getCurrentTarget();
        } else if (!squadMembers.isEmpty()) {
            // Select target as group
            selectGroupTarget();
        }
    }
    
    // Utility methods
    private void setAIState(AIState newState) {
        if (currentAIState != newState) {
            previousAIState = currentAIState;
            currentAIState = newState;
            stateTimer = 0.0f;
            
            Logger.debug("Enemy", name + " AI state changed: " + previousAIState + " -> " + newState);
        }
    }
    
    private void checkStateTransitions() {
        // State transition logic
        switch (currentAIState) {
            case IDLE:
                if (!knownTargets.isEmpty()) {
                    setAIState(AIState.INVESTIGATE);
                }
                break;
            case PATROL:
                if (!knownTargets.isEmpty() && isAggro) {
                    setAIState(AIState.CHASE);
                }
                break;
        }
    }
    
    private void scanForTargets() {
        // Scan for targets within sight and hearing range
        // This would iterate through nearby game objects and check for valid targets
        // For now, just placeholder logic
    }
    
    private void selectNewTarget() {
        // Select the highest priority target from known targets
        GameObject bestTarget = null;
        float bestPriority = 0.0f;
        
        for (GameObject target : knownTargets) {
            float priority = calculateTargetPriority(target);
            if (priority > bestPriority) {
                bestPriority = priority;
                bestTarget = target;
            }
        }
        
        if (bestTarget != null) {
            currentTarget = bestTarget;
            isAggro = true;
            setAIState(AIState.CHASE);
        }
    }
    
    private float calculateTargetPriority(GameObject target) {
        float priority = 1.0f;
        
        // Distance factor (closer targets are higher priority)
        float distance = position.distance(target.getPosition());
        priority /= (1.0f + distance * 0.1f);
        
        // Health factor (injured targets might be easier)
        if (target instanceof Player) {
            Player player = (Player) target;
            priority *= (2.0f - player.getHealth() / (float) player.getMaxHealth());
        }
        
        // Threat assessment
        if (target.hasTag("player")) {
            priority *= 2.0f;
        } else if (target.hasTag("ally")) {
            priority *= 0.5f;
        }
        
        return priority;
    }
    
    private boolean isValidTarget(GameObject target) {
        return target != null && target.isActive() && 
               position.distance(target.getPosition()) <= loseAggroRange &&
               canSeeTarget(target);
    }
    
    private boolean canSeeTarget(GameObject target) {
        if (target == null) return false;
        
        float distance = position.distance(target.getPosition());
        if (distance > sightRange) return false;
        
        // Line of sight check (simplified)
        // In a real implementation, this would use raycasting
        return true;
    }
    
    private void loseAggro() {
        isAggro = false;
        currentTarget = null;
        setAIState(AIState.IDLE);
    }
    
    private void moveTowardsTarget() {
        if (currentTarget != null) {
            moveTowards(currentTarget.getPosition());
        }
    }
    
    private void moveTowards(Vector3f target) {
        Vector3f direction = new Vector3f().sub(target, position).normalize();
        float speed = (currentAIState == AIState.CHASE) ? chaseSpeed : patrolSpeed;
        velocity.add(direction.mul(speed * 0.1f)); // Acceleration
    }
    
    private void performRangedAttack() {
        if (currentTarget != null && currentWeaponIndex < weapons.size()) {
            Weapon weapon = weapons.get(currentWeaponIndex);
            if (weapon.getType() == Weapon.Type.RANGED) {
                weapon.fire();
                lastAttackTime = System.currentTimeMillis() / 1000.0f;
                totalDamageDealt += weapon.getDamage();
                
                // Create projectile (this would integrate with projectile system)
                Logger.debug("Enemy", name + " performed ranged attack");
            }
        }
    }
    
    private void performMeleeAttack() {
        if (currentTarget != null) {
            int damage = this.damage;
            currentTarget.takeDamage(damage);
            totalDamageDealt += damage;
            lastAttackTime = System.currentTimeMillis() / 1000.0f;
            
            Logger.debug("Enemy", name + " performed melee attack");
        }
    }
    
    private boolean canAttack(GameObject target) {
        if (target == null || !target.isActive()) return false;
        
        float distance = position.distance(target.getPosition());
        return distance <= attackRange + getWeaponRange();
    }
    
    private float getWeaponRange() {
        if (currentWeaponIndex < weapons.size()) {
            return weapons.get(currentWeaponIndex).getRange();
        }
        return 5.0f;
    }
    
    private void useOffensiveAbilities() {
        if (specialAbilities.contains("rapid_fire") && 
            abilityCooldowns.getOrDefault("rapid_fire", 0.0f) <= 0) {
            useAbility("rapid_fire");
        }
        
        if (specialAbilities.contains("enhanced_accuracy") && 
            accuracy < 0.8f && 
            abilityCooldowns.getOrDefault("enhanced_accuracy", 0.0f) <= 0) {
            useAbility("enhanced_accuracy");
        }
    }
    
    private void useDefensiveAbilities() {
        if (specialAbilities.contains("heal") && 
            abilityCooldowns.getOrDefault("heal", 0.0f) <= 0) {
            useAbility("heal");
        }
        
        if (specialAbilities.contains("shield") && 
            abilityCooldowns.getOrDefault("shield", 0.0f) <= 0) {
            useAbility("shield");
        }
    }
    
    private void useBossAbilities() {
        if (specialAbilities.contains("enrage") && 
            health < maxHealth * 0.3f && 
            abilityCooldowns.getOrDefault("enrage", 0.0f) <= 0) {
            useAbility("enrage");
        }
        
        if (specialAbilities.contains("summon_minions") && 
            abilityCooldowns.getOrDefault("summon_minions", 0.0f) <= 0) {
            useAbility("summon_minions");
        }
    }
    
    private void useAbility(String abilityName) {
        if (!specialAbilities.contains(abilityName)) return;
        
        float cooldown = getAbilityCooldown(abilityName);
        if (abilityCooldowns.getOrDefault(abilityName, 0.0f) > 0) return;
        
        // Execute ability
        switch (abilityName) {
            case "rapid_fire":
                // Increase fire rate temporarily
                attackCooldown *= 0.5f;
                abilityCooldowns.put(abilityName, cooldown);
                break;
            case "enhanced_accuracy":
                accuracy = Math.min(1.0f, accuracy + 0.3f);
                abilityCooldowns.put(abilityName, cooldown);
                break;
            case "heal":
                health = Math.min(maxHealth, health + maxHealth / 3);
                abilityCooldowns.put(abilityName, cooldown);
                break;
            case "shield":
                // Add temporary shield (would need shield system)
                abilityCooldowns.put(abilityName, cooldown);
                break;
            case "enrage":
                aggression = Math.min(1.0f, aggression + 0.3f);
                damage = (int) (damage * 1.5f);
                abilityCooldowns.put(abilityName, cooldown);
                break;
            case "summon_minions":
                // Spawn additional enemies
                summonReinforcements();
                abilityCooldowns.put(abilityName, cooldown);
                break;
        }
        
        Logger.debug("Enemy", name + " used ability: " + abilityName);
    }
    
    private float getAbilityCooldown(String abilityName) {
        switch (abilityName) {
            case "rapid_fire": return 15.0f;
            case "enhanced_accuracy": return 20.0f;
            case "heal": return 30.0f;
            case "shield": return 45.0f;
            case "enrage": return 60.0f;
            case "summon_minions": return 90.0f;
            default: return 30.0f;
        }
    }
    
    private void summonReinforcements() {
        // This would spawn additional enemies
        Logger.info("Enemy", name + " summoned reinforcements!");
    }
    
    private void findNearbyAllies() {
        // Find nearby friendly enemies
        nearbyAllies.clear();
        // This would check for other enemies within communication range
    }
    
    private void coordinateSquad() {
        // Coordinate squad behavior
        for (Enemy ally : squadMembers) {
            if (ally != null && ally.isActive()) {
                // Share target information
                if (currentTarget != null) {
                    ally.knownTargets.add(currentTarget);
                }
            }
        }
    }
    
    private void followSquadLeader() {
        if (squadLeader != null && squadLeader.isActive()) {
            // Follow squad leader with formation offset
            Vector3f leaderPos = squadLeader.getPosition();
            Vector3f offset = new Vector3f(formationOffset, 0, 0);
            Vector3f targetPos = new Vector3f().add(leaderPos).add(offset);
            
            moveTowards(targetPos);
        }
    }
    
    private void shareTargetInformation() {
        // Share information with nearby allies
        for (Enemy ally : nearbyAllies) {
            if (ally != null && ally.isActive()) {
                for (GameObject target : knownTargets) {
                    ally.knownTargets.add(target);
                }
            }
        }
    }
    
    private void selectGroupTarget() {
        // Select target as a group
        if (!squadMembers.isEmpty()) {
            // Find the target with the highest combined priority
            Map<GameObject, Float> groupPriorities = new HashMap<>();
            
            for (GameObject target : knownTargets) {
                float priority = 0.0f;
                for (Enemy ally : squadMembers) {
                    priority += ally.calculateTargetPriority(target);
                }
                groupPriorities.put(target, priority);
            }
            
            // Select target with highest group priority
            GameObject bestTarget = null;
            float bestPriority = 0.0f;
            
            for (Map.Entry<GameObject, Float> entry : groupPriorities.entrySet()) {
                if (entry.getValue() > bestPriority) {
                    bestPriority = entry.getValue();
                    bestTarget = entry.getKey();
                }
            }
            
            if (bestTarget != null) {
                currentTarget = bestTarget;
                isAggro = true;
            }
        }
    }
    
    private void updatePathfinding(double deltaTime) {
        if (currentTarget == null || currentPath.isEmpty()) return;
        
        // Check if we need to repath
        if (System.currentTimeMillis() / 1000.0f - lastRepathTime > repathInterval) {
            calculatePath();
            lastRepathTime = System.currentTimeMillis() / 1000.0f;
        }
        
        // Follow current path
        if (pathIndex < currentPath.size()) {
            Vector3f pathTarget = currentPath.get(pathIndex);
            float distance = position.distance(pathTarget);
            
            if (distance < 2.0f) {
                // Reached waypoint, move to next
                pathIndex++;
            } else {
                moveTowards(pathTarget);
            }
        }
    }
    
    private void calculatePath() {
        // Calculate path to current target
        // This would use A* or other pathfinding algorithm
        // For now, just direct line
        if (currentTarget != null) {
            currentPath.clear();
            currentPath.add(currentTarget.getPosition());
            pathIndex = 0;
        }
    }
    
    private Vector3f findRetreatPoint() {
        // Find a safe retreat position
        // This would use pathfinding or spatial queries
        return new Vector3f().sub(position).normalize().mul(20.0f).add(position);
    }
    
    private void checkBossPhases() {
        if (!isBoss) return;
        
        float healthPercentage = (float) health / maxHealth * 100;
        
        if (healthPercentage <= 66 && !bossPhase.equals("phase2")) {
            bossPhase = "phase2";
            enterBossPhase2();
        } else if (healthPercentage <= 33 && !bossPhase.equals("phase3")) {
            bossPhase = "phase3";
            enterBossPhase3();
        }
    }
    
    private void enterBossPhase2() {
        // Boss becomes more aggressive
        aggression = Math.min(1.0f, aggression + 0.3f);
        attackCooldown *= 0.7f;
        Logger.info("Enemy", name + " entered phase 2!");
    }
    
    private void enterBossPhase3() {
        // Final phase - all abilities available
        specialAbilities.addAll(Arrays.asList("berserk", "phase_shift", "reality_warp"));
        Logger.info("Enemy", name + " entered final phase!");
    }
    
    private void updateAdaptiveAI(double deltaTime) {
        // Adapt based on performance
        if (timesDamaged > 0) {
            float damageRate = averageDamageTaken / timesDamaged;
            
            if (damageRate > 20.0f) {
                // Taking too much damage, become more defensive
                aggression = Math.max(0.2f, aggression - 0.1f);
                intelligence = Math.min(1.0f, intelligence + 0.05f);
            } else if (damageRate < 10.0f) {
                // Taking little damage, become more aggressive
                aggression = Math.min(1.0f, aggression + 0.05f);
            }
            
            difficultyAdjustments++;
            
            // Reset counters periodically
            if (difficultyAdjustments >= 10) {
                timesDamaged = 0;
                averageDamageTaken = 0.0f;
                difficultyAdjustments = 0;
            }
        }
    }
    
    private void respawn() {
        // Respawn at designated point
        position.set(respawnPoint);
        health = maxHealth;
        isAggro = false;
        currentTarget = null;
        setAIState(AIState.IDLE);
        despawnTimer = 0.0f;
        
        Logger.info("Enemy", name + " has respawned");
    }
    
    @Override
    public void takeDamage(int damage) {
        super.takeDamage(damage);
        
        totalDamageReceived += damage;
        timesDamaged++;
        averageDamageTaken = (averageDamageTaken * (timesDamaged - 1) + damage) / timesDamaged;
        
        // Take damage behavior
        if (health < maxHealth * 0.3f) {
            // Low health - become defensive or retreat
            if (intelligence > 0.6f) {
                setAIState(AIState.RETREAT);
            }
        }
        
        if (health <= 0) {
            die();
        }
    }
    
    private void die() {
        isAlive = false;
        setAIState(AIState.DEAD);
        
        // Drop loot
        dropLoot();
        
        // Notify squad
        if (squadLeader != null) {
            squadLeader.onSquadMemberDeath(this);
        }
        
        Logger.info("Enemy", name + " has been defeated!");
    }
    
    private void dropLoot() {
        // Drop credits and items
        // This would integrate with loot system
        Logger.debug("Enemy", name + " dropped " + creditsDrop + " credits");
    }
    
    public void onSquadMemberDeath(Enemy member) {
        // React to squad member death
        aggression = Math.min(1.0f, aggression + 0.2f);
        if (isLeader) {
            // Try to avenge or retreat
            if (squadMembers.size() < 2) {
                setAIState(AIState.RETREAT);
            } else {
                // Continue fight with remaining members
                aggression += 0.3f;
            }
        }
    }
    
    // Getters and setters
    public AIType getAiType() { return aiType; }
    public AIDifficulty getDifficulty() { return difficulty; }
    public float getAggression() { return aggression; }
    public float getIntelligence() { return intelligence; }
    public AIState getCurrentAIState() { return currentAIState; }
    public boolean isAggro() { return isAggro; }
    public GameObject getCurrentTarget() { return currentTarget; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getDamage() { return damage; }
    public int getArmor() { return armor; }
    public float getAttackRange() { return attackRange; }
    public BehaviorType getBehaviorType() { return behaviorType; }
    public boolean isLeader() { return isLeader; }
    public List<Enemy> getSquadMembers() { return new ArrayList<>(squadMembers); }
    public String getFaction() { return faction; }
    public String getEnemyType() { return enemyType; }
    public boolean isElite() { return isElite; }
    public boolean isBoss() { return isBoss; }
    public String getBossPhase() { return bossPhase; }
    public int getLevel() { return level; }
    public int getExperience() { return experience; }
    public int getCreditsDrop() { return creditsDrop; }
    public List<String> getLootTable() { return new ArrayList<>(lootTable); }
    public Set<String> getSpecialAbilities() { return new HashSet<>(specialAbilities); }
    public boolean isAdaptiveAI() { return adaptiveAI; }
    public int getPlayerKills() { return playerKills; }
    public float getAverageDamageTaken() { return averageDamageTaken; }
    public int getTotalDamageDealt() { return totalDamageDealt; }
    public int getTotalDamageReceived() { return totalDamageReceived; }
    public int getEnemiesKilled() { return enemiesKilled; }
    public long getTotalAliveTime() { return totalAliveTime; }
    
    public void setAiType(AIType aiType) { this.aiType = aiType; }
    public void setDifficulty(AIDifficulty difficulty) { this.difficulty = difficulty; }
    public void setAggression(float aggression) { this.aggression = Math.max(0.0f, Math.min(1.0f, aggression)); }
    public void setIntelligence(float intelligence) { this.intelligence = Math.max(0.0f, Math.min(1.0f, intelligence)); }
    public void setBehaviorType(BehaviorType behaviorType) { this.behaviorType = behaviorType; }
    public void setLeader(boolean leader) { this.isLeader = leader; }
    public void addSquadMember(Enemy member) { squadMembers.add(member); }
    public void setFaction(String faction) { this.faction = faction; }
    public void setEnemyType(String enemyType) { this.enemyType = enemyType; }
    public void setElite(boolean elite) { this.isElite = elite; }
    public void setBoss(boolean boss) { this.isBoss = boss; }
    public void setLevel(int level) { this.level = Math.max(1, level); }
    public void setHealth(int health) { this.health = Math.max(0, health); }
    public void setMaxHealth(int maxHealth) { this.maxHealth = Math.max(1, maxHealth); }
    public void setDamage(int damage) { this.damage = Math.max(0, damage); }
    public void setAdaptiveAI(boolean adaptiveAI) { this.adaptiveAI = adaptiveAI; }
    public void addPatrolPoint(Vector3f point) { patrolPoints.add(new Vector3f(point)); }
    public void clearPatrolPoints() { patrolPoints.clear(); }
    public void setRespawnPoint(Vector3f point) { this.respawnPoint.set(point); }
    public void setCanRespawn(boolean canRespawn) { this.canRespawn = canRespawn; }
    public void setRespawnTime(float respawnTime) { this.respawnTime = Math.max(0.0f, respawnTime); }
    
    // Inner enums and classes
    public enum AIType {
        BASIC, ELITE, BOSS, MECHANICAL, ORGANIC, PSYCHIC
    }
    
    public enum AIDifficulty {
        EASY, NORMAL, HARD, EXPERT, NIGHTMARE
    }
    
    public enum AIState {
        IDLE, PATROL, INVESTIGATE, CHASE, ATTACK, RETREAT, DEAD
    }
    
    public enum BehaviorType {
        AGGRESSIVE, DEFENSIVE, PATROL, AMBUSH, SWARM, GUARDIAN
    }
    
    public static class Weapon {
        public enum Type { MELEE, RANGED, SPECIAL }
        
        private final String name;
        private final Type type;
        private final int damage;
        private final float cooldown;
        private final float range;
        
        public Weapon(String name, Type type, int damage, float cooldown, float range) {
            this.name = name;
            this.type = type;
            this.damage = damage;
            this.cooldown = cooldown;
            this.range = range;
        }
        
        public void fire() {
            // Fire weapon logic
        }
        
        public String getName() { return name; }
        public Type getType() { return type; }
        public int getDamage() { return damage; }
        public float getCooldown() { return cooldown; }
        public float getRange() { return range; }
    }
    
    public static class Equipment {
        private final String name;
        private final Equipment.Type type;
        private final float modifier;
        private final int level;
        
        public Equipment(String name, Type type, float modifier, int level) {
            this.name = name;
            this.type = type;
            this.modifier = modifier;
            this.level = level;
        }
        
        public enum Type { WEAPON, ARMOR, UTILITY, SPECIAL }
        
        public String getName() { return name; }
        public Type getType() { return type; }
        public float getModifier() { return modifier; }
        public int getLevel() { return level; }
    }
    
    public static class Upgrade {
        private final String name;
        private final Upgrade.Type type;
        private final float effect;
        private final int cost;
        
        public Upgrade(String name, Type type, float effect, int cost) {
            this.name = name;
            this.type = type;
            this.effect = effect;
            this.cost = cost;
        }
        
        public enum Type { DAMAGE, HEALTH, SPEED, ARMOR, SPECIAL }
        
        public String getName() { return name; }
        public Type getType() { return type; }
        public float getEffect() { return effect; }
        public int getCost() { return cost; }
    }
    
    // Component implementations
    private class EnemyAIComponent implements Component {
        private GameObject gameObject;
        
        @Override
        public void initialize() {
            // Initialize AI
        }
        
        @Override
        public void update(double deltaTime) {
            // Update AI behavior
        }
        
        @Override
        public void cleanup() {
            // Cleanup AI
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
            return new EnemyAIComponent();
        }
    }
    
    private class EnemyCombatComponent implements Component {
        private GameObject gameObject;
        
        @Override
        public void initialize() {
            // Initialize combat
        }
        
        @Override
        public void update(double deltaTime) {
            // Update combat logic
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
            return new EnemyCombatComponent();
        }
    }
    
    private class EnemyNavigationComponent implements Component {
        private GameObject gameObject;
        
        @Override
        public void initialize() {
            // Initialize navigation
        }
        
        @Override
        public void update(double deltaTime) {
            // Update navigation/pathfinding
        }
        
        @Override
        public void cleanup() {
            // Cleanup navigation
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
            return new EnemyNavigationComponent();
        }
    }
}