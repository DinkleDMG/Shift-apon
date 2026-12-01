package game;

/**
 * Represents in-flight projectiles: Elf arrows, throwable spinning axes,
 * boulder rocks, and boss shockwaves.
 */
public class Projectile {
    public float x, y;
    public float vx, vy;
    public int damage;
    public boolean isPlayer;
    public String type; // "arrow", "throwing_axe", "boulder", "boss_energy"
    public boolean active = true;
    public float rotation = 0f;

    public Projectile(float x, float y, float vx, float vy, int damage, boolean isPlayer, String type) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.isPlayer = isPlayer;
        this.type = type;
    }

    public void update() {
        x += vx;
        y += vy;
        if ("boulder".equals(type)) {
            vy += 0.25f; // Gravity
            rotation += 0.15f;
        } else if ("arrow".equals(type)) {
            vy += 0.08f;
            rotation = (float) Math.atan2(vy, vx);
        } else if ("throwing_axe".equals(type)) {
            vy += 0.20f; // Gravity arc
            rotation += 0.45f; // Spinning end-over-end
        }
    }
}
