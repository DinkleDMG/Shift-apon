package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Celeste-style atmospheric particle and floating combat text popup engine.
 * Handles snowdrift, glowing crystalline motes, footstep dust, hit flashes,
 * and bouncing retro damage numbers.
 */
public class ParticleSystem {
    public static class Particle {
        public float x, y;
        public float vx, vy;
        public int life, maxLife;
        public Color color;
        public int size;
        public boolean glowing;

        public Particle(float x, float y, float vx, float vy, int life, Color color, int size, boolean glowing) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.life = this.maxLife = life;
            this.color = color;
            this.size = size;
            this.glowing = glowing;
        }

        public void update() {
            x += vx;
            y += vy;
            life--;
        }
    }

    public static class TextPopup {
        public float x, y;
        public String text;
        public Color color;
        public int size;
        public int life, maxLife;

        public TextPopup(float x, float y, String text, Color color, int size) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.color = color;
            this.size = size;
            this.life = this.maxLife = 45;
        }

        public void update() {
            y -= 1.2f;
            life--;
        }
    }

    private final List<Particle> particles = new ArrayList<>();
    private final List<Particle> ambientSnow = new ArrayList<>();
    private final List<TextPopup> popups = new ArrayList<>();
    private final Random rand = new Random();

    public ParticleSystem(int screenWidth, int screenHeight) {
        // Initialize ambient Celeste snow / dust motes
        for (int i = 0; i < 70; i++) {
            ambientSnow.add(new Particle(
                rand.nextInt(screenWidth),
                rand.nextInt(screenHeight),
                -0.8f - rand.nextFloat() * 1.5f,
                0.4f + rand.nextFloat() * 0.8f,
                Integer.MAX_VALUE,
                new Color(220, 240, 255, 120 + rand.nextInt(100)),
                rand.nextInt(3) + 2,
                true
            ));
        }
    }

    public void update(int screenWidth, int screenHeight) {
        // Update ambient snow
        for (Particle p : ambientSnow) {
            p.x += p.vx;
            p.y += p.vy;
            if (p.x < -10) p.x = screenWidth + 10;
            if (p.y > screenHeight + 10) p.y = -10;
        }

        // Update transient particles
        Iterator<Particle> pIt = particles.iterator();
        while (pIt.hasNext()) {
            Particle p = pIt.next();
            p.update();
            if (p.life <= 0) {
                pIt.remove();
            }
        }

        // Update popups
        Iterator<TextPopup> tIt = popups.iterator();
        while (tIt.hasNext()) {
            TextPopup tp = tIt.next();
            tp.update();
            if (tp.life <= 0) {
                tIt.remove();
            }
        }
    }

    public void spawnHitSparks(float x, float y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            float angle = (float) (rand.nextDouble() * Math.PI * 2);
            float speed = 2.0f + rand.nextFloat() * 5.0f;
            particles.add(new Particle(
                x, y,
                (float) Math.cos(angle) * speed,
                (float) Math.sin(angle) * speed,
                20 + rand.nextInt(15),
                color,
                rand.nextInt(3) + 2,
                true
            ));
        }
    }

    public void spawnDustPuff(float x, float y) {
        for (int i = 0; i < 4; i++) {
            particles.add(new Particle(
                x + rand.nextFloat() * 10 - 5,
                y,
                (rand.nextFloat() * 2 - 1) * 0.8f,
                -rand.nextFloat() * 1.5f - 0.5f,
                18,
                new Color(180, 210, 230, 160),
                rand.nextInt(4) + 2,
                false
            ));
        }
    }

    public void spawnFeverSparks(float x, float y) {
        Color[] feverColors = {
            new Color(0x00f0ff), // Cyan
            new Color(0xff2a6d), // Magenta
            new Color(0xffd166)  // Gold
        };
        for (int i = 0; i < 3; i++) {
            Color c = feverColors[rand.nextInt(feverColors.length)];
            particles.add(new Particle(
                x + rand.nextFloat() * 20 - 10,
                y + rand.nextFloat() * 20 - 10,
                (rand.nextFloat() * 2 - 1) * 2f,
                -rand.nextFloat() * 3f - 1f,
                25,
                c,
                rand.nextInt(3) + 3,
                true
            ));
        }
    }

    public void addPopup(float x, float y, String text, Color color, int size) {
        popups.add(new TextPopup(x, y, text, color, size));
    }

    public void renderAmbient(Graphics2D g) {
        for (Particle p : ambientSnow) {
            g.setColor(p.color);
            g.fillRect((int) p.x, (int) p.y, p.size, p.size);
        }
    }

    public void renderParticles(Graphics2D g, int cameraX) {
        for (Particle p : particles) {
            float alpha = (float) p.life / p.maxLife;
            Color c = new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(),
                                Math.max(0, Math.min(255, (int) (alpha * 240))));
            g.setColor(c);
            int sx = (int) p.x - cameraX;
            g.fillRect(sx - p.size / 2, (int) p.y - p.size / 2, p.size, p.size);
        }
    }

    public void renderPopups(Graphics2D g, int cameraX) {
        for (TextPopup tp : popups) {
            float alpha = (float) tp.life / tp.maxLife;
            g.setFont(new Font("Monospaced", Font.BOLD, tp.size));
            int sx = (int) tp.x - cameraX;
            int sy = (int) tp.y;

            // Shadow
            g.setColor(new Color(10, 10, 25, (int) (alpha * 200)));
            g.drawString(tp.text, sx + 2, sy + 2);

            // Colored text
            g.setColor(new Color(tp.color.getRed(), tp.color.getGreen(), tp.color.getBlue(),
                                (int) (alpha * 255)));
            g.drawString(tp.text, sx, sy);
        }
    }
}
