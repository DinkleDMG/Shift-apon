package game;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Combatant unit representing either a human hero (Celeste mountaineer style)
 * or a corrupted mountain monster.
 * Human heroes feature expressive faces, flowing Madeline-style hair,
 * warm winter climbing coats, boots, and class-specific weapons.
 */
public class Unit {
    public static class ScarfNode {
        public float x, y;
        public ScarfNode(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    public float x, y;
    public float targetX;
    public int hp, maxHp;
    public int attack, defense;
    public final boolean isPlayer;
    public final String type;
    public final boolean isBoss;

    // Formation slot tracking to prevent reverse bunching
    public int formationSlot = 0;
    public float minX = 40;

    // Combat timers & states
    public boolean isAttacking = false;
    public boolean isDefending = false;
    public boolean isRetreating = false;
    public boolean isCelebrating = false;
    public int attackTimer = 0;
    public int defendTimer = 0;
    public int retreatTimer = 0;
    public int moveTimer = 0;
    public int hurtTimer = 0;
    public int telegraphTimer = 0; // Windup timer for heavy enemy attacks
    public int attackCooldown = 0;

    public boolean alive = true;
    public int deathTimer = 0;
    public int frameCount = 0;

    // Celeste-style flowing hair / scarf trailing nodes (4 segments)
    public final List<ScarfNode> hairNodes = new ArrayList<>();

    // Human facial expression
    public float eyeGazeX = 1.0f;
    public boolean isBlinking = false;
    public int blinkTimer = 0;

    public Unit(float x, float y, String type, boolean isPlayer, int hp, int attack, int defense, boolean isBoss) {
        this.x = x;
        this.y = y;
        this.targetX = x;
        this.type = type;
        this.isPlayer = isPlayer;
        this.isBoss = isBoss;
        this.maxHp = hp;
        this.hp = hp;
        this.attack = attack;
        this.defense = defense;

        // Initialize hair/scarf trailing physics nodes behind the human head
        for (int i = 0; i < 4; i++) {
            hairNodes.add(new ScarfNode(x - i * 5, y - 32));
        }
    }

    public void update(float beatProgress, boolean feverMode) {
        frameCount++;

        if (!alive) {
            deathTimer++;
            return;
        }

        // Smooth horizontal movement towards targetX
        float dx = targetX - x;
        if (Math.abs(dx) > 0.5f) {
            x += dx * 0.16f;
        } else {
            x = targetX;
        }

        // Enforce individual minX boundary
        if (x < minX) {
            x = minX;
            targetX = Math.max(targetX, minX);
        }

        // Update Madeline-style hair trail with physics spring following human head
        float headX = x + (isPlayer ? -6 : 6);
        float headY = y - 30;
        if (!hairNodes.isEmpty()) {
            hairNodes.get(0).x += (headX - hairNodes.get(0).x) * 0.55f;
            hairNodes.get(0).y += (headY - hairNodes.get(0).y) * 0.55f;
            for (int i = 1; i < hairNodes.size(); i++) {
                ScarfNode prev = hairNodes.get(i - 1);
                ScarfNode cur = hairNodes.get(i);
                float desiredX = prev.x + (isPlayer ? -5 : 5) + (float) Math.sin(frameCount * 0.15 + i) * 1.8f;
                float desiredY = prev.y + 2.5f + (float) Math.cos(frameCount * 0.12 + i) * 1.2f;
                cur.x += (desiredX - cur.x) * 0.40f;
                cur.y += (desiredY - cur.y) * 0.40f;
            }
        }

        // Timers
        if (attackTimer > 0) {
            attackTimer--;
            if (attackTimer == 0) isAttacking = false;
        }
        if (defendTimer > 0) {
            defendTimer--;
            if (defendTimer == 0) isDefending = false;
        }
        if (retreatTimer > 0) {
            retreatTimer--;
            if (retreatTimer == 0) isRetreating = false;
        }
        if (moveTimer > 0) moveTimer--;
        if (hurtTimer > 0) hurtTimer--;
        if (telegraphTimer > 0) telegraphTimer--;
        if (attackCooldown > 0) attackCooldown--;

        // Human eye blinking & looking around
        blinkTimer++;
        if (blinkTimer > 160 + (frameCount % 80)) {
            isBlinking = true;
            if (blinkTimer > 170 + (frameCount % 80)) {
                isBlinking = false;
                blinkTimer = 0;
            }
        }
    }

    public void march(int distance) {
        targetX += distance;
        moveTimer = 22;
    }

    /**
     * Retreats without bunching up!
     * Clamps strictly to this unit's unique formation slot minX so characters
     * maintain their proper squad spacing at all times.
     */
    public void retreat(int distance) {
        targetX = Math.max(minX, targetX - distance);
        isRetreating = true;
        retreatTimer = 26;
    }

    public void attackAction() {
        isAttacking = true;
        attackTimer = 18;
    }

    public void defendAction() {
        isDefending = true;
        defendTimer = 85;
    }

    public int takeDamage(int rawDamage) {
        int damage = Math.max(1, rawDamage - defense);
        if (isDefending) {
            damage = Math.max(1, damage / 5); // 80% reduction
        }
        hp -= damage;
        hurtTimer = 14;
        if (hp <= 0) {
            hp = 0;
            alive = false;
            deathTimer = 0;
        }
        return damage;
    }

    public float getSquashY(float beatPulse) {
        if (hurtTimer > 0) return 0.88f;
        if (isAttacking) return 1.15f;
        if (isDefending) return 0.82f;
        if (moveTimer > 0) return 1.0f + (float) Math.sin(frameCount * 0.35) * 0.10f;
        return 1.0f + beatPulse * 0.08f;
    }

    public float getSquashX(float beatPulse) {
        float sqY = getSquashY(beatPulse);
        return 1.0f / (float) Math.sqrt(sqY);
    }
}
