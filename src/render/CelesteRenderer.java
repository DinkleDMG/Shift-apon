package render;

import game.*;
import java.awt.*;
import java.util.List;

/**
 * Renders Shift-apon in a true Celeste-inspired pixel art aesthetic:
 * - Human mountaineer heroes with expressive faces, flowing Madeline-style hair,
 *   warm winter parkas, boots, scarves, and distinct class weapons.
 * - Corrupted mountain shadow monsters, crag cyclopses, and towering titans.
 * - Multi-layer parallax mountain peaks with mist and snowy ridges.
 * - Polished UI: Diamond beat metronome, Fever borders, dialogue boxes, and level select map.
 */
public class CelesteRenderer {
    public static final int WIDTH = 960;
    public static final int HEIGHT = 640;

    // Celeste signature color palette
    public static final Color SKY_TOP = new Color(0x0b, 0x08, 0x1e);
    public static final Color SKY_MID = new Color(0x1a, 0x15, 0x3b);
    public static final Color SKY_BOT = new Color(0x38, 0x24, 0x5a);

    public static final Color MOUNTAIN_FAR = new Color(0x22, 0x19, 0x40);
    public static final Color MOUNTAIN_FAR_SNOW = new Color(0x7c, 0x6e, 0x9f);
    public static final Color MOUNTAIN_MID = new Color(0x2c, 0x22, 0x52);
    public static final Color MOUNTAIN_NEAR = new Color(0x18, 0x16, 0x2c);
    public static final Color SNOW_WHITE = new Color(0xec, 0xf0, 0xf8);
    public static final Color SNOW_SHADOW = new Color(0x8a, 0x98, 0xb8);

    public static final Color CELESTE_CYAN = new Color(0x00, 0xf0, 0xff);
    public static final Color CELESTE_MAGENTA = new Color(0xff, 0x2a, 0x6d);
    public static final Color CELESTE_GOLD = new Color(0xff, 0xd1, 0x66);

    // Human skin & clothing tones
    public static final Color SKIN_TONE = new Color(0xff, 0xe0, 0xbd);
    public static final Color SKIN_SHADE = new Color(0xf0, 0xc4, 0xa0);
    public static final Color CHEEK_ROSY = new Color(0xff, 0x85, 0x95);
    public static final Color BOOT_BROWN = new Color(0x5c, 0x38, 0x1e);
    public static final Color PANTS_NAVY = new Color(0x1c, 0x22, 0x38);

    public void renderBackground(Graphics2D g, String theme, int cameraX, int frameCount, boolean isBoss) {
        // Sky gradient
        Color topColor = isBoss ? new Color(0x18, 0x06, 0x1a) : SKY_TOP;
        Color botColor = isBoss ? new Color(0x4a, 0x12, 0x30) : SKY_BOT;

        GradientPaint skyGrad = new GradientPaint(0, 0, topColor, 0, HEIGHT * 0.7f, botColor);
        g.setPaint(skyGrad);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Twinkling stars
        renderStars(g, frameCount);

        // Distant mountains (Parallax 0.1x)
        renderFarMountains(g, cameraX, isBoss);

        // Midground mountains and pines (Parallax 0.3x)
        renderMidMountains(g, cameraX, isBoss);

        // Near mountain ridges and snowbanks (Parallax 0.6x)
        renderNearRidges(g, cameraX, isBoss);
    }

    private void renderStars(Graphics2D g, int frameCount) {
        int[][] stars = {
            {50, 40}, {120, 80}, {210, 30}, {340, 75}, {480, 50},
            {620, 90}, {730, 35}, {850, 65}, {920, 110}, {160, 130},
            {400, 120}, {680, 140}, {280, 95}, {550, 85}, {810, 105}
        };
        for (int i = 0; i < stars.length; i++) {
            int sx = stars[i][0];
            int sy = stars[i][1];
            int twinkle = (int) (Math.sin(frameCount * 0.08 + i * 1.5) * 40);
            int size = (i % 3 == 0) ? 3 : 2;
            g.setColor(new Color(220, 240, 255, Math.max(80, Math.min(255, 180 + twinkle))));
            g.fillRect(sx, sy, size, size);
            if (i % 4 == 0) {
                // Cross shimmer
                g.fillRect(sx - 1, sy, 1, 1);
                g.fillRect(sx + size, sy, 1, 1);
                g.fillRect(sx, sy - 1, 1, 1);
                g.fillRect(sx, sy + size, 1, 1);
            }
        }
    }

    private void renderFarMountains(Graphics2D g, int cameraX, boolean isBoss) {
        int offsetX = (int) (cameraX * 0.1f);
        int[] peakX = { -100, 150, 420, 680, 960, 1250 };
        int[] peakH = { 260, 310, 280, 330, 290, 320 };

        Color mColor = isBoss ? new Color(0x32, 0x10, 0x28) : MOUNTAIN_FAR;
        Color sColor = isBoss ? new Color(0x78, 0x28, 0x48) : MOUNTAIN_FAR_SNOW;

        for (int i = 0; i < peakX.length; i++) {
            int px = peakX[i] - (offsetX % 800);
            int py = 430 - peakH[i];

            Polygon p = new Polygon();
            p.addPoint(px - 180, 440);
            p.addPoint(px, py);
            p.addPoint(px + 180, 440);

            g.setColor(mColor);
            g.fillPolygon(p);

            // Snowy cap
            Polygon snowCap = new Polygon();
            snowCap.addPoint(px - 55, py + 75);
            snowCap.addPoint(px, py);
            snowCap.addPoint(px + 45, py + 65);
            snowCap.addPoint(px + 10, py + 85);
            snowCap.addPoint(px - 20, py + 70);
            g.setColor(sColor);
            g.fillPolygon(snowCap);
        }
    }

    private void renderMidMountains(Graphics2D g, int cameraX, boolean isBoss) {
        int offsetX = (int) (cameraX * 0.35f);
        Color mColor = isBoss ? new Color(0x24, 0x0c, 0x20) : MOUNTAIN_MID;
        Color snowColor = isBoss ? new Color(0x55, 0x22, 0x38) : new Color(0x5a, 0x50, 0x7c);

        for (int i = 0; i < 7; i++) {
            int px = i * 220 - (offsetX % 220) - 80;
            int h = 180 + (i % 3) * 45;
            int py = 440 - h;

            Polygon p = new Polygon();
            p.addPoint(px - 140, 440);
            p.addPoint(px, py);
            p.addPoint(px + 140, 440);

            g.setColor(mColor);
            g.fillPolygon(p);

            // Snow layer on ridge
            Polygon snow = new Polygon();
            snow.addPoint(px - 40, py + 50);
            snow.addPoint(px, py);
            snow.addPoint(px + 35, py + 45);
            snow.addPoint(px, py + 60);
            g.setColor(snowColor);
            g.fillPolygon(snow);

            // Silhouette pines on the slope
            g.setColor(new Color(0x12, 0x0e, 0x22));
            for (int t = 0; t < 3; t++) {
                int tx = px + (t - 1) * 35;
                int ty = py + 80 + t * 25;
                drawPixelPine(g, tx, ty, 20);
            }
        }
    }

    private void renderNearRidges(Graphics2D g, int cameraX, boolean isBoss) {
        int offsetX = (int) (cameraX * 0.65f);
        Color ridgeColor = isBoss ? new Color(0x1e, 0x0a, 0x18) : MOUNTAIN_NEAR;
        for (int i = 0; i < 9; i++) {
            int px = i * 140 - (offsetX % 140) - 50;
            g.setColor(ridgeColor);
            g.fillRect(px, 400 + (i % 3) * 8, 145, 45);
        }
    }

    private void drawPixelPine(Graphics2D g, int x, int y, int height) {
        g.fillRect(x - 1, y, 3, height);
        for (int layer = 0; layer < 3; layer++) {
            int w = 8 + layer * 6;
            int ly = y - height + layer * 7;
            g.fillRect(x - w / 2, ly, w, 5);
        }
    }

    public void renderTerrain(Graphics2D g, int cameraX, int levelWidth, int frameCount, boolean isBoss) {
        int groundY = 440;

        Color stoneDark = isBoss ? new Color(0x18, 0x06, 0x14) : new Color(0x10, 0x12, 0x22);
        Color stoneMid = isBoss ? new Color(0x28, 0x10, 0x22) : new Color(0x1a, 0x1e, 0x36);
        g.setColor(stoneDark);
        g.fillRect(0, groundY, WIDTH, HEIGHT - groundY);

        // Celeste crisp snow layer
        g.setColor(SNOW_WHITE);
        g.fillRect(0, groundY, WIDTH, 10);
        g.setColor(SNOW_SHADOW);
        g.fillRect(0, groundY + 10, WIDTH, 6);

        // Snow tufts
        for (int x = 0; x < WIDTH; x += 16) {
            int worldX = x + cameraX;
            int tuftH = ((worldX * 7) % 5) + 3;
            g.setColor(SNOW_WHITE);
            g.fillRect(x, groundY - tuftH, 10, tuftH);
            g.setColor(SNOW_SHADOW);
            g.fillRect(x + 2, groundY + 14, 8, 4);
        }

        // Stone ruins in ground
        g.setColor(stoneMid);
        for (int x = 0; x < WIDTH; x += 32) {
            int worldX = x + cameraX;
            g.fillRect(x + (worldX % 8), groundY + 28, 20, 8);
            g.fillRect(x + 8 + (worldX % 12), groundY + 50, 16, 6);
        }

        // Waystone Shrine at goal
        int shrineWorldX = levelWidth - 140;
        int shrineScreenX = shrineWorldX - cameraX;
        if (shrineScreenX > -100 && shrineScreenX < WIDTH + 100) {
            drawWaystoneShrine(g, shrineScreenX, groundY, frameCount);
        }
    }

    /**
     * Renders glowing cyan and gold pixel-art diamond rhythm shockwaves pulsing across the ridge.
     */
    public void renderBeatShockwaves(Graphics2D g, int originX, int originY, float beatPulse, boolean feverMode, int frameCount) {
        if (beatPulse <= 0.05f && !feverMode) return;

        float expand = 1.0f - Math.min(1.0f, beatPulse);
        int baseRadius = 26 + (int) (expand * 110);

        // Outer Cyan diamond ripple
        int alphaCyan = Math.max(0, Math.min(200, (int) (beatPulse * 200)));
        if (alphaCyan > 10) {
            g.setColor(new Color(0x00, 0xf0, 0xff, alphaCyan));
            drawPixelDiamondRing(g, originX, originY, baseRadius, (int) (baseRadius * 0.48), 4);
        }

        // Inner Gold diamond ripple
        int innerR = Math.max(12, baseRadius - 24);
        int alphaGold = Math.max(0, Math.min(220, (int) (beatPulse * 220)));
        if (alphaGold > 10) {
            g.setColor(new Color(0xff, 0xd1, 0x66, alphaGold));
            drawPixelDiamondRing(g, originX, originY, innerR, (int) (innerR * 0.48), 4);
        }

        // Ambient Fever sparkles along the shockwave
        if (feverMode) {
            for (int i = 0; i < 6; i++) {
                double ang = frameCount * 0.08 + i * (Math.PI / 3.0);
                int sx = originX + (int) (Math.cos(ang) * (45 + (i % 2) * 20));
                int sy = originY + (int) (Math.sin(ang) * 18) - 18;
                g.setColor((i % 2 == 0) ? CELESTE_CYAN : CELESTE_GOLD);
                g.fillRect(sx - 2, sy - 2, 4, 4);
            }
        }
    }

    private void drawPixelDiamondRing(Graphics2D g, int cx, int cy, int rx, int ry, int thickness) {
        // Draw crisp stepped pixel-art diamond outline
        int steps = Math.max(12, rx / 3);
        for (int i = 0; i < steps; i++) {
            float t = (float) i / steps;
            int px, py;
            // 4 edges of the diamond
            px = cx + (int) (rx * t);
            py = cy - ry + (int) (ry * t);
            g.fillRect(px - thickness / 2, py - thickness / 2, thickness, thickness);

            px = cx + rx - (int) (rx * t);
            py = cy + (int) (ry * t);
            g.fillRect(px - thickness / 2, py - thickness / 2, thickness, thickness);

            px = cx - (int) (rx * t);
            py = cy + ry - (int) (ry * t);
            g.fillRect(px - thickness / 2, py - thickness / 2, thickness, thickness);

            px = cx - rx + (int) (rx * t);
            py = cy - (int) (ry * t);
            g.fillRect(px - thickness / 2, py - thickness / 2, thickness, thickness);
        }
    }

    private void drawWaystoneShrine(Graphics2D g, int x, int y, int frameCount) {
        int pulse = (int) (Math.sin(frameCount * 0.1) * 3);

        // Pedestal
        g.setColor(new Color(0x22, 0x20, 0x3a));
        g.fillRect(x - 24, y - 20, 48, 20);
        g.setColor(new Color(0x3a, 0x34, 0x5c));
        g.fillRect(x - 20, y - 18, 40, 16);

        // Pillar
        g.setColor(new Color(0x2a, 0x24, 0x46));
        g.fillRect(x - 14, y - 80, 28, 62);
        g.setColor(new Color(0x42, 0x3a, 0x6e));
        g.fillRect(x - 10, y - 76, 20, 54);

        // Rune core
        g.setColor(CELESTE_CYAN);
        g.fillRect(x - 6, y - 60, 12, 24);
        g.setColor(Color.WHITE);
        g.fillRect(x - 3, y - 56, 6, 16);

        // Floating Diamond
        int diamondY = y - 105 + pulse;
        Polygon d = new Polygon();
        d.addPoint(x, diamondY - 14);
        d.addPoint(x + 12, diamondY);
        d.addPoint(x, diamondY + 14);
        d.addPoint(x - 12, diamondY);
        g.setColor(CELESTE_CYAN);
        g.fillPolygon(d);
        g.setColor(Color.WHITE);
        g.drawPolygon(d);

        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(CELESTE_GOLD);
        g.drawString("GOAL", x - 14, diamondY - 20);
    }

    // ---------------------------------------------------------------------------------
    // Unit Rendering: Human Heroes & Corrupted Monsters
    // ---------------------------------------------------------------------------------

    public void renderUnits(Graphics2D g, List<Unit> units, int cameraX, float beatPulse, boolean feverMode, int frameCount) {
        for (Unit u : units) {
            int sx = (int) u.x - cameraX;
            if (sx < -90 || sx > WIDTH + 90) continue;

            if (u.isPlayer) {
                renderHumanHero(g, sx, (int) u.y, u, beatPulse, feverMode, frameCount);
            } else {
                renderMonster(g, sx, (int) u.y, u, beatPulse, frameCount);
            }
        }
    }

    /**
     * Renders human heroes in Celeste's minimalist pixel art aesthetic without detailed faces:
     * - Blonde Elf with curved bow, flowing golden hair, and pointed elven ears.
     * - Male Spearman with spiky dark blue-black hair, battle coat, and crystal spear.
     * - Skirmisher with crimson bandana, leather bandolier, and throwable spinning axes.
     * - Shieldbearer with chainmail cowl, reinforced kite shield, and sword.
     * - Joyous celebration animations (jumping, raising weapons high, sparkles) when victorious!
     */
    private void renderHumanHero(Graphics2D g, int x, int y, Unit u, float beatPulse, boolean feverMode, int frameCount) {
        if (!u.alive) {
            float fade = Math.max(0f, 1.0f - u.deathTimer / 30f);
            g.setColor(new Color(130, 130, 160, (int) (fade * 180)));
            g.fillRect(x - 8, y - 14, 16, 14);
            return;
        }

        // Celebration jump offset
        int cheerY = u.isCelebrating ? (int) (Math.abs(Math.sin(frameCount * 0.28 + u.formationSlot * 1.4)) * 14) : 0;
        int curY = y - cheerY;

        float sqX = u.getSquashX(beatPulse);
        float sqY = u.getSquashY(beatPulse);

        // Ground shadow (scales when jumping)
        float shadowScale = Math.max(0.4f, 1.0f - cheerY / 20.0f);
        g.setColor(new Color(10, 10, 25, (int) (95 * shadowScale)));
        g.fillOval(x - (int)(14 * shadowScale), y - 2, (int)(28 * shadowScale), 6);

        // --- 1. Legs & Sturdy Mountaineering Boots ---
        int legAnim = (u.moveTimer > 0) ? (int)(Math.sin(frameCount * 0.45 + x) * 5) : 0;
        if (u.isCelebrating) legAnim = (cheerY > 5) ? -2 : 0;

        int hipY = curY - 12;
        g.setColor(PANTS_NAVY);
        g.fillRect(x - 6, hipY, 5, 8 + legAnim);
        g.fillRect(x + 1, hipY, 5, 8 - legAnim);

        // Leather boots with rubber soles
        g.setColor(BOOT_BROWN);
        g.fillRect(x - 7, curY - 4 + legAnim, 6, 4);
        g.fillRect(x + 1, curY - 4 - legAnim, 6, 4);
        g.setColor(new Color(0x36, 0x1f, 0x10));
        g.fillRect(x - 7, curY - 1 + legAnim, 6, 2);
        g.fillRect(x + 1, curY - 1 - legAnim, 6, 2);

        // --- 2. Body / Armor / Tunic ---
        int coatW = (int) (18 * sqX);
        int coatH = (int) (16 * sqY);
        int coatX = x - coatW / 2;
        int coatY = hipY - coatH + 2;

        if ("yumipon".equals(u.type)) {
            // Blonde Elf: Emerald Woodland Ranger Tunic
            g.setColor(new Color(0x2d, 0x6a, 0x4f));
            g.fillRoundRect(coatX, coatY, coatW, coatH, 4, 4);
            g.setColor(new Color(0x4a, 0x35, 0x25));
            g.fillRect(coatX, coatY + coatH - 4, coatW, 3);
            g.setColor(CELESTE_GOLD);
            g.fillRect(x - 2, coatY + coatH - 5, 4, 4);
        } else if ("yaripon".equals(u.type)) {
            // Male Spearman: Cobalt Battle Coat & Pauldron
            g.setColor(new Color(0x2b, 0x52, 0x78));
            g.fillRoundRect(coatX, coatY, coatW, coatH, 4, 4);
            g.setColor(new Color(0xc0, 0xcc, 0xdc));
            g.fillRoundRect(coatX - 2, coatY - 1, 7, 6, 2, 2);
            g.setColor(new Color(0x4a, 0x35, 0x25));
            g.drawLine(coatX + 2, coatY + 2, coatX + coatW - 2, coatY + coatH - 3);
        } else if ("thrower".equals(u.type)) {
            // Skirmisher: Leather Vest & Axe Bandolier
            g.setColor(new Color(0x5a, 0x42, 0x30));
            g.fillRoundRect(coatX, coatY, coatW, coatH, 4, 4);
            g.setColor(new Color(0xd9, 0x25, 0x50));
            g.fillRect(coatX, coatY + coatH - 4, coatW, 3);
            g.setColor(new Color(0x2a, 0x1c, 0x14));
            g.fillRect(coatX + 2, coatY + 2, 4, coatH - 4);
            g.fillRect(coatX + 8, coatY + 3, 3, 3);
        } else {
            // Shieldbearer: Heavy Slate Plate Coat
            g.setColor(new Color(0x28, 0x38, 0x48));
            g.fillRoundRect(coatX, coatY, coatW, coatH, 4, 4);
            g.setColor(new Color(0x9a, 0xa8, 0xb8));
            g.drawRoundRect(coatX + 1, coatY + 1, coatW - 3, coatH - 3, 2, 2);
        }

        // Cozy Scarf around neck
        Color scarfColor = feverMode ? CELESTE_GOLD : CELESTE_MAGENTA;
        g.setColor(scarfColor);
        g.fillRect(x - 6, coatY + 1, 12, 4);
        int scarfWave = (int) (Math.sin(frameCount * 0.3 + x) * 3);
        g.fillRect(x - 9, coatY + 3 + scarfWave, 4, 7);

        // --- 3. Minimalist Retro Pixel Head (Faceless / Stylized) ---
        int headR = 7;
        int headX = x - headR;
        int headY = coatY - headR * 2 + 3;

        // Base head silhouette (shaded warm skin)
        g.setColor(new Color(0xef, 0xca, 0xa2));
        g.fillOval(headX, headY, headR * 2, headR * 2);

        // Sleek shadowed visor/eye slit (no anime eyes/cheeks)
        g.setColor(new Color(0x18, 0x1a, 0x2c));
        g.fillRect(headX + 4, headY + 5, 7, 2);

        // Class-specific Headwear, Hair & Ears
        if ("yumipon".equals(u.type)) {
            // --- BLONDE ELF WITH POINTED EARS ---
            Color elfHair = feverMode ? CELESTE_CYAN : new Color(0xff, 0xd9, 0x3d);
            g.setColor(elfHair);
            // Flowing golden bangs & hair crown
            g.fillArc(headX - 3, headY - 4, headR * 2 + 6, headR * 2, 0, 180);
            g.fillRect(headX - 4, headY + 1, 4, 10);
            g.fillRect(headX + 6, headY + 1, 4, 10);

            // Pointed Elven Ears protruding outwards
            g.setColor(new Color(0xef, 0xca, 0xa2));
            Polygon leftEar = new Polygon();
            leftEar.addPoint(headX - 1, headY + 4);
            leftEar.addPoint(headX - 7, headY + 1);
            leftEar.addPoint(headX - 1, headY + 8);
            g.fillPolygon(leftEar);

            Polygon rightEar = new Polygon();
            rightEar.addPoint(headX + headR * 2 + 1, headY + 4);
            rightEar.addPoint(headX + headR * 2 + 7, headY + 1);
            rightEar.addPoint(headX + headR * 2 + 1, headY + 8);
            g.fillPolygon(rightEar);

            // Flowing golden ponytail behind
            for (int i = 0; i < u.hairNodes.size(); i++) {
                Unit.ScarfNode node = u.hairNodes.get(i);
                int nx = (int) node.x - (int)(u.x - x);
                int ny = (int) node.y - cheerY;
                int nSize = Math.max(3, 8 - i);
                g.setColor(elfHair);
                g.fillOval(nx - nSize / 2, ny - nSize / 2, nSize, nSize);
            }
        } else if ("yaripon".equals(u.type)) {
            // --- MALE SPEARMAN: SPIKY DARK HAIR & HEADBAND ---
            Color maleHair = feverMode ? CELESTE_CYAN : new Color(0x1c, 0x28, 0x38);
            g.setColor(maleHair);
            g.fillArc(headX - 2, headY - 4, headR * 2 + 4, headR * 2, 0, 180);
            g.fillRect(headX - 1, headY - 6, 4, 4);
            g.fillRect(headX + 3, headY - 7, 4, 5);
            g.fillRect(headX + 7, headY - 5, 4, 4);

            // Silver warrior headband across forehead
            g.setColor(new Color(0xa0, 0xae, 0xc0));
            g.fillRect(headX + 1, headY + 2, headR * 2 - 2, 3);
            g.setColor(CELESTE_CYAN);
            g.fillRect(x - 1, headY + 2, 3, 3);
        } else if ("thrower".equals(u.type)) {
            // --- SKIRMISHER: CRIMSON BANDANA ---
            Color bandanaColor = feverMode ? CELESTE_GOLD : new Color(0xd9, 0x25, 0x50);
            g.setColor(bandanaColor);
            g.fillArc(headX - 2, headY - 4, headR * 2 + 4, headR * 2 + 2, 0, 180);
            g.fillRect(headX - 1, headY + 1, headR * 2 + 2, 3);
            int bWave = (int)(Math.sin(frameCount * 0.35 + x) * 3);
            g.fillRect(headX - 6, headY + 3 + bWave, 5, 4);
            g.fillRect(headX - 9, headY + 5 + bWave, 4, 3);
        } else {
            // --- SHIELDBEARER: CHAINMAIL COWL & VISOR ---
            g.setColor(new Color(0x4a, 0x55, 0x68));
            g.fillRoundRect(headX - 1, headY - 3, headR * 2 + 2, headR * 2 + 2, 4, 4);
            g.setColor(feverMode ? CELESTE_GOLD : CELESTE_CYAN);
            g.fillRect(headX + 4, headY + 5, 7, 2);
        }

        // --- 4. Weapons & Combat / Celebration Actions ---
        if ("yumipon".equals(u.type)) {
            // --- BLONDE ELF: CURVED BOW ---
            if (u.isCelebrating) {
                int bX = x + 10;
                int bY = headY - 14;
                g.setColor(new Color(0x8a, 0x5a, 0x28));
                g.drawArc(bX - 6, bY - 6, 12, 24, 0, 180);
                g.setColor(CELESTE_GOLD);
                g.fillRect(bX - 2, bY, 4, 4);
            } else {
                int bowX = x + 8;
                int bowY = coatY - 4;
                g.setColor(new Color(0x7c, 0x4e, 0x26));
                g.drawArc(bowX, bowY, 14, 28, -80, 160);
                g.setColor(CELESTE_CYAN);
                g.drawLine(bowX + 7, bowY, bowX + 7, bowY + 28);
                // Quiver on back
                g.setColor(new Color(0x5c, 0x38, 0x1e));
                g.fillRect(x - 9, coatY - 2, 4, 14);
                g.setColor(new Color(0xff, 0xd9, 0x3d));
                g.fillRect(x - 9, coatY - 5, 4, 3);
            }
        } else if ("yaripon".equals(u.type)) {
            // --- MALE SPEARMAN: TWO-HANDED BATTLE SPEAR ---
            if (u.isCelebrating) {
                int spearX = x + 8;
                int spearTop = headY - 32;
                g.setColor(new Color(0x8a, 0x68, 0x44));
                g.fillRect(spearX, spearTop + 14, 3, 38);
                Polygon tip = new Polygon();
                tip.addPoint(spearX + 1, spearTop);
                tip.addPoint(spearX - 5, spearTop + 14);
                tip.addPoint(spearX + 7, spearTop + 14);
                g.setColor(CELESTE_CYAN);
                g.fillPolygon(tip);
                g.setColor(Color.WHITE);
                g.fillRect(spearX, spearTop + 3, 3, 4);
            } else {
                int spearY = coatY + 5;
                int reach = u.isAttacking ? 28 : 14;
                int spearTipX = x + reach;

                g.setColor(new Color(0x8a, 0x68, 0x44));
                g.fillRect(x - 2, spearY, spearTipX - (x - 2), 3);

                Polygon tip = new Polygon();
                tip.addPoint(spearTipX + 14, spearY + 1);
                tip.addPoint(spearTipX, spearY - 5);
                tip.addPoint(spearTipX, spearY + 7);
                g.setColor(feverMode ? CELESTE_GOLD : CELESTE_CYAN);
                g.fillPolygon(tip);
                g.setColor(Color.WHITE);
                g.fillRect(spearTipX + 3, spearY, 4, 3);

                if (u.isAttacking) {
                    g.setColor(new Color(0x00, 0xf0, 0xff, 160));
                    g.drawArc(spearTipX - 8, spearY - 14, 28, 28, -60, 120);
                }
            }
        } else if ("thrower".equals(u.type)) {
            // --- SKIRMISHER: THROWABLE AXES ---
            if (u.isCelebrating) {
                int axeFlipY = headY - 16 - (int)(Math.sin(frameCount * 0.4) * 8);
                g.setColor(new Color(0x8c, 0x5a, 0x32));
                g.fillRect(x - 8, axeFlipY, 3, 12);
                g.setColor(new Color(0xd8, 0xe2, 0xec));
                g.fillRect(x - 12, axeFlipY - 3, 11, 4);

                g.setColor(new Color(0x8c, 0x5a, 0x32));
                g.fillRect(x + 6, axeFlipY + 4, 3, 12);
                g.setColor(new Color(0xd8, 0xe2, 0xec));
                g.fillRect(x + 2, axeFlipY + 1, 11, 4);
            } else {
                int armY = coatY + 3;
                g.setColor(new Color(0x8c, 0x5a, 0x32));
                g.fillRect(x + 8, armY - 2, 3, 14);
                g.setColor(new Color(0xd8, 0xe2, 0xec));
                g.fillRect(x + 6, armY - 5, 8, 4);
                g.setColor(CELESTE_CYAN);
                g.drawRect(x + 6, armY - 5, 8, 4);
            }
        } else {
            // --- SHIELDBEARER: KITE SHIELD & SWORD ---
            int sX = x + 8;
            int sY = coatY - 4;
            int sW = u.isDefending ? 16 : 12;
            int sH = u.isDefending ? 32 : 24;

            if (u.isCelebrating) {
                sY = headY - 10;
                g.setColor(new Color(0x2a, 0x3a, 0x4e));
                g.fillRoundRect(sX, sY, sW, sH, 4, 4);
                g.setColor(CELESTE_GOLD);
                g.drawRoundRect(sX, sY, sW, sH, 4, 4);
                g.setColor(new Color(0xcc, 0xd4, 0xe0));
                g.fillRect(x - 6, sY - 8, 3, 16);
            } else {
                g.setColor(new Color(0x2a, 0x3a, 0x4e));
                g.fillRoundRect(sX, sY, sW, sH, 4, 4);
                g.setColor(CELESTE_GOLD);
                g.drawRoundRect(sX, sY, sW, sH, 4, 4);
                g.setColor(u.isDefending ? CELESTE_CYAN : CELESTE_GOLD);
                g.fillRect(sX + sW / 2 - 2, sY + sH / 2 - 2, 4, 4);

                if (u.isDefending) {
                    g.setColor(new Color(0x00, 0xf0, 0xff, 90));
                    g.fillRect(sX + sW + 2, sY - 6, 6, sH + 12);
                    g.setColor(new Color(0x00, 0xf0, 0xff, 40));
                    g.fillOval(sX + sW - 10, sY - 10, 36, sH + 20);
                } else {
                    g.setColor(new Color(0xcc, 0xd4, 0xe0));
                    g.fillRect(x - 8, coatY + 3, 3, 14);
                    g.setColor(CELESTE_GOLD);
                    g.fillRect(x - 10, coatY + 6, 7, 2);
                }
            }
        }

        // Health bar (hidden while celebrating)
        if (!u.isCelebrating) {
            renderUnitHpBar(g, x, headY - 8, u);
        }
    }

    /**
     * Renders corrupted mountain shadow beasts, crag cyclopses, and towering bosses.
     */
    private void renderMonster(Graphics2D g, int x, int y, Unit u, float beatPulse, int frameCount) {
        if (!u.alive) {
            float fade = Math.max(0f, 1.0f - u.deathTimer / 30f);
            g.setColor(new Color(140, 20, 40, (int) (fade * 180)));
            g.fillRect(x - 14, y - 14, 28, 20);
            return;
        }

        // Shadow
        g.setColor(new Color(15, 5, 10, 110));
        g.fillOval(x - 22, y - 2, 44, 8);

        // Red telegraph flash
        if (u.telegraphTimer > 0) {
            g.setColor(new Color(0xff, 0x22, 0x22, 110 + (int)(Math.sin(frameCount * 0.45) * 60)));
            g.fillOval(x - 32, y - 55, 64, 64);
        }

        if (u.isBoss) {
            renderBoss(g, x, y, u, frameCount);
        } else if ("stone_thrower".equals(u.type)) {
            // Crag Cyclops
            int mY = y - 38;
            g.setColor(new Color(0x32, 0x38, 0x46));
            g.fillRoundRect(x - 16, mY, 32, 36, 8, 8);
            g.setColor(new Color(0x48, 0x54, 0x6a));
            g.fillRoundRect(x - 13, mY + 3, 26, 30, 6, 6);

            g.setColor(SNOW_WHITE);
            g.fillRect(x - 16, mY, 12, 3);
            g.setColor(new Color(0x38, 0x6a, 0x48));
            g.fillRect(x + 4, mY, 10, 3);

            // Magma Eye
            g.setColor(Color.RED);
            g.fillOval(x - 6, mY + 10, 12, 8);
            g.setColor(Color.YELLOW);
            g.fillOval(x - 3, mY + 12, 6, 4);

            if (u.telegraphTimer > 0 || u.isAttacking) {
                g.setColor(new Color(0x60, 0x50, 0x42));
                g.fillOval(x - 14, mY - 20, 28, 24);
                g.setColor(new Color(0x84, 0x72, 0x60));
                g.fillOval(x - 10, mY - 17, 18, 16);
            }
        } else if ("bramble".equals(u.type)) {
            // Thorn Barrier
            g.setColor(new Color(0x3e, 0x16, 0x22));
            g.fillRect(x - 18, y - 34, 36, 34);
            g.setColor(new Color(0x78, 0x24, 0x38));
            for (int i = 0; i < 4; i++) {
                g.drawLine(x - 16 + i * 9, y, x - 12 + i * 9, y - 36);
                g.drawLine(x - 12 + i * 9, y, x - 16 + i * 9, y - 36);
            }
        } else {
            // Shadow Stalker
            int bY = y - 28;
            g.setColor(new Color(0x18, 0x08, 0x22));
            g.fillRoundRect(x - 18, bY, 36, 26, 8, 8);

            g.setColor(new Color(0x42, 0x14, 0x54));
            for (int i = 0; i < 3; i++) {
                int wx = x - 14 + i * 10;
                int wy = bY - (int)(Math.sin(frameCount * 0.2 + i) * 4);
                g.fillRect(wx, wy - 4, 5, 5);
            }

            g.setColor(CELESTE_MAGENTA);
            g.fillRect(x - 10, bY - 3, 4, 5);
            g.fillRect(x - 2, bY - 4, 4, 6);
            g.fillRect(x + 6, bY - 3, 4, 5);

            g.setColor(Color.RED);
            g.fillRect(x - 12, bY + 8, 6, 4);
            g.fillRect(x - 2, bY + 8, 6, 4);
            g.setColor(Color.YELLOW);
            g.fillRect(x - 10, bY + 9, 2, 2);
            g.fillRect(x, bY + 9, 2, 2);

            g.setColor(new Color(0xda, 0xd4, 0xee));
            g.fillRect(x - 16, y - 4, 5, 4);
            g.fillRect(x + 10, y - 4, 5, 4);
        }

        renderUnitHpBar(g, x, u.isBoss ? y - 134 : y - 46, u);
    }

    private void renderBoss(Graphics2D g, int x, int y, Unit u, int frameCount) {
        drawCragCyclopsBoss(g, x, y, frameCount, u.telegraphTimer > 0, u.isAttacking, u.type);
    }

    /**
     * Renders the towering dark-purple Crag Cyclops boss with jagged rocky silhouette,
     * glowing magenta cyclops eye, rune cracks, and heavy slamming fists.
     */
    public void drawCragCyclopsBoss(Graphics2D g, int x, int y, int frameCount, boolean telegraphing, boolean attacking, String bossType) {
        int bob = (int) (Math.sin(frameCount * 0.08) * 3);
        int bY = y - 116 + bob;

        // Ground shadow
        g.setColor(new Color(12, 4, 22, 150));
        g.fillRect(x - 54, y - 4, 108, 8);

        // Palette tuned to dark-purple crag cyclops (with subtle tint per boss tier)
        boolean isChimera = "boss_chimera".equals(bossType);
        boolean isTitan = "boss_titan".equals(bossType);
        Color rockDark = isTitan ? new Color(0x16, 0x0a, 0x2a) : new Color(0x1e, 0x10, 0x34);
        Color rockMid  = isTitan ? new Color(0x2d, 0x16, 0x4e) : new Color(0x34, 0x1c, 0x56);
        Color rockEdge = isTitan ? new Color(0x4e, 0x26, 0x7a) : new Color(0x52, 0x2e, 0x7c);
        Color glowMain = isChimera ? CELESTE_CYAN : CELESTE_MAGENTA;

        // Back craggy shoulder/horn spikes
        g.setColor(rockDark);
        Polygon leftHorn = new Polygon();
        leftHorn.addPoint(x - 46, bY + 34);
        leftHorn.addPoint(x - 56, bY - 8);
        leftHorn.addPoint(x - 24, bY + 14);
        g.fillPolygon(leftHorn);

        Polygon rightHorn = new Polygon();
        rightHorn.addPoint(x + 46, bY + 34);
        rightHorn.addPoint(x + 56, bY - 12);
        rightHorn.addPoint(x + 24, bY + 14);
        g.fillPolygon(rightHorn);

        // Central jagged crown peak
        Polygon crown = new Polygon();
        crown.addPoint(x - 24, bY + 18);
        crown.addPoint(x - 4, bY - 18);
        crown.addPoint(x + 24, bY + 18);
        g.fillPolygon(crown);

        // Snow/crystal dust on upper crags
        g.setColor(MOUNTAIN_FAR_SNOW);
        g.fillRect(x - 52, bY - 6, 8, 6);
        g.fillRect(x + 48, bY - 10, 8, 6);
        g.fillRect(x - 8, bY - 14, 10, 6);

        // Massive rocky torso (stepped pixel silhouette)
        g.setColor(rockDark);
        g.fillRect(x - 44, bY + 14, 88, 92);
        g.fillRect(x - 52, bY + 26, 104, 58);

        g.setColor(rockMid);
        g.fillRect(x - 38, bY + 20, 76, 80);
        g.fillRect(x - 46, bY + 32, 92, 46);

        // Highlighted rocky brow & chest plates
        g.setColor(rockEdge);
        g.fillRect(x - 32, bY + 22, 64, 12);
        g.fillRect(x - 28, bY + 58, 56, 8);
        g.fillRect(x - 36, bY + 72, 22, 26);
        g.fillRect(x + 14, bY + 72, 22, 26);

        // Heavy stomping legs
        g.setColor(rockDark);
        g.fillRect(x - 38, y - 18, 26, 18);
        g.fillRect(x + 12, y - 18, 26, 18);

        // Glowing rune cracks on body
        g.setColor(glowMain);
        g.fillRect(x - 26, bY + 66, 6, 14);
        g.fillRect(x - 20, bY + 76, 8, 4);
        g.fillRect(x + 20, bY + 66, 6, 14);
        g.fillRect(x + 12, bY + 76, 8, 4);
        if (isTitan || isChimera) {
            g.setColor(CELESTE_GOLD);
            g.fillRect(x - 4, bY + 74, 8, 12);
        }

        // Giant Single Glowing Magenta Cyclops Eye!
        int eyePulse = (int) (Math.sin(frameCount * 0.22) * 3);
        int eyeY = bY + 36;
        // Outer eye socket shadow
        g.setColor(new Color(0x0c, 0x04, 0x14));
        g.fillRect(x - 22, eyeY - 4, 44, 24);
        // Glowing magenta aura
        g.setColor(new Color(0xff, 0x2a, 0x6d, 140));
        g.fillRect(x - 24 - eyePulse / 2, eyeY - 4, 48 + eyePulse, 24);
        // Eye sclera / core
        g.setColor(telegraphing ? Color.RED : glowMain);
        g.fillRect(x - 16, eyeY, 32, 16);
        // Inner bright white/gold slit pupil
        g.setColor(telegraphing ? CELESTE_GOLD : Color.WHITE);
        g.fillRect(x - 6, eyeY + 2, 12, 12);
        g.setColor(new Color(0xff, 0xd1, 0x66));
        g.fillRect(x - 2, eyeY + 4, 4, 8);

        // Heavy Floating / Slamming Crag Fists
        int fistLift = telegraphing ? -28 : (attacking ? 18 : (int) (Math.sin(frameCount * 0.12) * 4));
        // Left fist (facing heroes)
        g.setColor(rockDark);
        g.fillRect(x - 66, bY + 56 + fistLift, 24, 28);
        g.setColor(rockEdge);
        g.fillRect(x - 62, bY + 60 + fistLift, 16, 12);
        g.setColor(glowMain);
        g.fillRect(x - 60, bY + 76 + fistLift, 12, 4);

        // Right fist
        g.setColor(rockDark);
        g.fillRect(x + 42, bY + 56 + fistLift, 24, 28);
        g.setColor(rockEdge);
        g.fillRect(x + 46, bY + 60 + fistLift, 16, 12);
        g.setColor(glowMain);
        g.fillRect(x + 48, bY + 76 + fistLift, 12, 4);
    }

    private void renderUnitHpBar(Graphics2D g, int x, int y, Unit u) {
        int barW = u.isBoss ? 56 : (u.isPlayer ? 24 : 26);
        int barH = u.isBoss ? 6 : 4;
        int bx = x - barW / 2;
        int by = y;

        // Background
        g.setColor(new Color(0x0c, 0x08, 0x18, 200));
        g.fillRect(bx - 1, by - 1, barW + 2, barH + 2);

        // Fill
        float pct = Math.max(0f, (float) u.hp / (float) u.maxHp);
        Color fillCol = u.isPlayer ? CELESTE_CYAN : (u.isBoss ? CELESTE_MAGENTA : new Color(0xff, 0x44, 0x55));
        g.setColor(fillCol);
        g.fillRect(bx, by, (int) (barW * pct), barH);

        // Border
        g.setColor(new Color(0x38, 0x24, 0x50));
        g.drawRect(bx - 1, by - 1, barW + 2, barH + 2);
    }

    public void renderCelebrationBanner(Graphics2D g, int timer, int maxTimer, int frameCount) {
        float alpha = Math.min(1.0f, (float) (maxTimer - timer) / 25.0f);
        int bannerY = 125 + (int)(Math.sin(frameCount * 0.1) * 4);

        g.setFont(new Font("Monospaced", Font.BOLD, 46));
        String text = "★ EXPEDITION TRIUMPH! ★";
        int tW = g.getFontMetrics().stringWidth(text);
        int bx = WIDTH / 2 - tW / 2;

        g.setColor(new Color(0x0a, 0x06, 0x18, (int)(180 * alpha)));
        g.fillRoundRect(bx - 30, bannerY - 42, tW + 60, 60, 16, 16);
        g.setColor(new Color(0xff, 0xd1, 0x66, (int)(220 * alpha)));
        g.drawRoundRect(bx - 30, bannerY - 42, tW + 60, 60, 16, 16);

        g.setColor(new Color(0x0a, 0x06, 0x18, (int)(240 * alpha)));
        g.drawString(text, bx + 3, bannerY + 3);
        g.setColor(new Color(0xff, 0x2a, 0x6d, (int)(255 * alpha)));
        g.drawString(text, bx + 1, bannerY + 1);
        g.setColor(new Color(0xff, 0xd1, 0x66, (int)(255 * alpha)));
        g.drawString(text, bx, bannerY);

        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        String sub = "STAGE CLEARED! CELEBRATING WITH SQUAD...";
        int sW = g.getFontMetrics().stringWidth(sub);
        g.setColor(Color.WHITE);
        g.drawString(sub, WIDTH / 2 - sW / 2, bannerY + 35);
    }

    public void renderProjectiles(Graphics2D g, List<Projectile> projs, int cameraX) {
        for (Projectile p : projs) {
            int sx = (int) p.x - cameraX;
            if (sx < -30 || sx > WIDTH + 30) continue;

            if ("arrow".equals(p.type)) {
                g.setColor(CELESTE_CYAN);
                g.fillRect(sx - 8, (int) p.y - 1, 16, 3);
                g.setColor(Color.WHITE);
                g.fillRect(sx + 6, (int) p.y - 1, 4, 3);
            } else if ("throwing_axe".equals(p.type)) {
                Graphics2D gRot = (Graphics2D) g.create();
                gRot.translate(sx, (int) p.y);
                gRot.rotate(p.rotation);
                // Wood handle
                gRot.setColor(new Color(0x8c, 0x5a, 0x32));
                gRot.fillRect(-2, -9, 4, 18);
                // Steel double axe head
                gRot.setColor(new Color(0xd8, 0xe2, 0xec));
                Polygon axeBlade = new Polygon();
                axeBlade.addPoint(-10, -11);
                axeBlade.addPoint(10, -11);
                axeBlade.addPoint(12, -3);
                axeBlade.addPoint(0, -5);
                axeBlade.addPoint(-12, -3);
                gRot.fillPolygon(axeBlade);
                gRot.setColor(CELESTE_CYAN);
                gRot.drawPolygon(axeBlade);
                gRot.dispose();
            } else if ("boulder".equals(p.type)) {
                g.setColor(new Color(0x5a, 0x48, 0x62));
                g.fillOval(sx - 10, (int) p.y - 10, 20, 20);
                g.setColor(new Color(0x7c, 0x68, 0x86));
                g.fillOval(sx - 7, (int) p.y - 7, 12, 12);
            }
        }
    }

    // ---------------------------------------------------------------------------------
    // HUD & Rhythm Metronome (Clean Screen - Top Right Shift Box Removed!)
    // ---------------------------------------------------------------------------------

    public void renderHUD(Graphics2D g, RhythmEngine rhythm, Level level, int cameraX, int score) {
        // --- 1. Diamond Beat Metronome (Top Center) ---
        int metroX = WIDTH / 2;
        int metroY = 48;

        // Container frame
        g.setColor(new Color(0x10, 0x0c, 0x24, 210));
        g.fillRoundRect(metroX - 110, metroY - 32, 220, 64, 12, 12);
        g.setColor(new Color(0x38, 0x28, 0x58));
        g.drawRoundRect(metroX - 110, metroY - 32, 220, 64, 12, 12);

        // Center Pulsing Hit Ring
        float pulse = rhythm.getBeatPulse();
        int ringSize = (int) (28 + pulse * 14);
        g.setColor(new Color(0x00, 0xf0, 0xff, 60 + (int)(pulse * 120)));
        g.fillOval(metroX - ringSize / 2, metroY - ringSize / 2, ringSize, ringSize);

        // Golden Center Diamond
        Polygon centerD = new Polygon();
        centerD.addPoint(metroX, metroY - 10);
        centerD.addPoint(metroX + 10, metroY);
        centerD.addPoint(metroX, metroY + 10);
        centerD.addPoint(metroX - 10, metroY);
        g.setColor(rhythm.isFeverMode() ? CELESTE_GOLD : CELESTE_CYAN);
        g.fillPolygon(centerD);
        g.setColor(Color.WHITE);
        g.drawPolygon(centerD);

        // Moving beat diamond indicators gliding towards center
        float prog = rhythm.getBeatProgress();
        int markerDist = (int) ((1.0f - prog) * 80);
        drawMiniDiamond(g, metroX - markerDist, metroY, CELESTE_CYAN);
        drawMiniDiamond(g, metroX + markerDist, metroY, CELESTE_CYAN);

        // BPM label
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(CELESTE_GOLD);
        String bpmStr = level.bpm + " BPM";
        g.drawString(bpmStr, metroX - g.getFontMetrics().stringWidth(bpmStr) / 2, metroY + 24);

        // --- 2. Command Drum Slot Buffer (Below Metronome) ---
        int bufX = metroX - 90;
        int bufY = metroY + 40;
        for (int i = 0; i < 4; i++) {
            int slotX = bufX + i * 46;
            g.setColor(new Color(0x18, 0x14, 0x30, 220));
            g.fillRoundRect(slotX, bufY, 40, 28, 6, 6);
            g.setColor(new Color(0x40, 0x32, 0x62));
            g.drawRoundRect(slotX, bufY, 40, 28, 6, 6);

            List<RhythmEngine.InputBeat> buf = rhythm.getCommandBuffer();
            if (i < buf.size()) {
                RhythmEngine.InputBeat beat = buf.get(i);
                Color c = (beat == RhythmEngine.InputBeat.LEFT) ? CELESTE_CYAN : CELESTE_MAGENTA;
                String txt = (beat == RhythmEngine.InputBeat.LEFT) ? "SHI" : "PON";
                g.setColor(c);
                g.fillRoundRect(slotX + 3, bufY + 3, 34, 22, 4, 4);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Monospaced", Font.BOLD, 11));
                g.drawString(txt, slotX + 8, bufY + 18);
            }
        }

        // --- 3. Combo & Fever Meter (Top Left) ---
        int comboX = 24;
        int comboY = 40;
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(CELESTE_GOLD);
        g.drawString("COMBO " + rhythm.getCombo(), comboX, comboY);

        int barW = 140;
        int barH = 10;
        g.setColor(new Color(0x15, 0x10, 0x28));
        g.fillRect(comboX, comboY + 8, barW, barH);
        float feverPct = rhythm.getFeverMeter() / 100f;
        Color feverBarColor = rhythm.isFeverMode() ? CELESTE_GOLD : CELESTE_CYAN;
        g.setColor(feverBarColor);
        g.fillRect(comboX, comboY + 8, (int) (barW * feverPct), barH);
        g.setColor(new Color(0x5a, 0x48, 0x7a));
        g.drawRect(comboX, comboY + 8, barW, barH);

        if (rhythm.isFeverMode()) {
            g.setFont(new Font("Monospaced", Font.BOLD, 14));
            g.setColor(CELESTE_MAGENTA);
            g.drawString("FEVER!", comboX + barW + 10, comboY + 18);
        }

        // --- 4. Timing Feedback Popup ---
        RhythmEngine.TimingRating rating = rhythm.getLastRating();
        if (rating != RhythmEngine.TimingRating.NONE) {
            g.setFont(new Font("Monospaced", Font.BOLD, 18));
            Color rCol = (rating == RhythmEngine.TimingRating.PERFECT) ? CELESTE_GOLD :
                         (rating == RhythmEngine.TimingRating.GOOD) ? CELESTE_CYAN : new Color(0xff, 0x55, 0x55);
            String rTxt = rating.toString();
            int rX = metroX - g.getFontMetrics().stringWidth(rTxt) / 2;
            g.setColor(Color.BLACK);
            g.drawString(rTxt, rX + 2, metroY - 38);
            g.setColor(rCol);
            g.drawString(rTxt, rX, metroY - 40);
        }

        // --- 5. Fever Screen Vignette ---
        if (rhythm.isFeverMode()) {
            g.setColor(new Color(0x00, 0xf0, 0xff, 40));
            g.drawRect(0, 0, WIDTH - 1, HEIGHT - 1);
            g.drawRect(1, 1, WIDTH - 3, HEIGHT - 3);
            g.setColor(new Color(0xff, 0x2a, 0x6d, 30));
            g.drawRect(2, 2, WIDTH - 5, HEIGHT - 5);
        }
    }

    private void drawMiniDiamond(Graphics2D g, int cx, int cy, Color c) {
        Polygon d = new Polygon();
        d.addPoint(cx, cy - 6);
        d.addPoint(cx + 6, cy);
        d.addPoint(cx, cy + 6);
        d.addPoint(cx - 6, cy);
        g.setColor(c);
        g.fillPolygon(d);
    }

    // ---------------------------------------------------------------------------------
    // Dialogue & Step-by-Step Tutorial Box
    // ---------------------------------------------------------------------------------

    public void renderTutorialBox(Graphics2D g, String[] dialogue, int currentStep, RhythmEngine.CommandType taughtCmd) {
        if (dialogue == null || currentStep >= dialogue.length) return;

        int boxX = 35;
        int boxY = HEIGHT - 165;
        int boxW = WIDTH - 70;
        int boxH = 135;

        // Frame
        g.setColor(new Color(0x0e, 0x0a, 0x22, 240));
        g.fillRoundRect(boxX, boxY, boxW, boxH, 12, 12);
        g.setColor(new Color(0x42, 0x30, 0x62));
        g.drawRoundRect(boxX, boxY, boxW, boxH, 12, 12);
        g.setColor(CELESTE_CYAN);
        g.drawRoundRect(boxX + 2, boxY + 2, boxW - 4, boxH - 4, 10, 10);

        // Elder Guide Avatar Portrait (Human Mountaineer Elder with winter cowl)
        int portX = boxX + 16;
        int portY = boxY + 16;
        g.setColor(new Color(0x1a, 0x14, 0x36));
        g.fillRoundRect(portX, portY, 56, 56, 8, 8);

        // Elder face
        g.setColor(SKIN_TONE);
        g.fillOval(portX + 14, portY + 14, 28, 28);
        // Elder white beard & hood
        g.setColor(new Color(0x2a, 0x38, 0x4e));
        g.fillArc(portX + 10, portY + 8, 36, 32, 0, 180);
        g.setColor(Color.WHITE);
        g.fillOval(portX + 16, portY + 28, 24, 16); // Beard
        // Eyes
        g.setColor(new Color(0x18, 0x22, 0x3a));
        g.fillRect(portX + 20, portY + 22, 3, 3);
        g.fillRect(portX + 31, portY + 22, 3, 3);

        // Header name
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(CELESTE_GOLD);
        g.drawString("MOUNTAIN EXPEDITION GUIDE", boxX + 86, boxY + 28);

        // Message text
        g.setFont(new Font("Monospaced", Font.PLAIN, 15));
        g.setColor(Color.WHITE);
        String text = dialogue[currentStep];
        g.drawString(text, boxX + 86, boxY + 54);

        if (taughtCmd != null) {
            g.setFont(new Font("Monospaced", Font.BOLD, 14));
            g.setColor(CELESTE_CYAN);
            g.drawString("COMMAND: " + taughtCmd.chant, boxX + 86, boxY + 80);
        }

        // Prompt to advance dialogue using Right Shift
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(CELESTE_MAGENTA);
        String prompt = "[RIGHT SHIFT] Next / Got it! (" + (currentStep + 1) + "/" + dialogue.length + ")";
        g.drawString(prompt, boxW - g.getFontMetrics().stringWidth(prompt), boxY + boxH - 14);
    }

    // ---------------------------------------------------------------------------------
    // Level Selector Screen (Celeste Mountain Route Map)
    // ---------------------------------------------------------------------------------

    public void renderLevelSelector(Graphics2D g, LevelManager levelMgr, int frameCount) {
        GradientPaint bg = new GradientPaint(0, 0, new Color(0x0c, 0x08, 0x1e), 0, HEIGHT, new Color(0x28, 0x16, 0x40));
        g.setPaint(bg);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        renderStars(g, frameCount);

        // Title
        g.setFont(new Font("Monospaced", Font.BOLD, 36));
        g.setColor(Color.BLACK);
        g.drawString("MOUNT CELESTE EXPEDITION", WIDTH / 2 - 258, 56);
        g.setColor(CELESTE_GOLD);
        g.drawString("MOUNT CELESTE EXPEDITION", WIDTH / 2 - 260, 54);

        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(CELESTE_CYAN);
        String sub = "SELECT EXPEDITION ROUTE";
        g.drawString(sub, WIDTH / 2 - g.getFontMetrics().stringWidth(sub) / 2, 80);

        List<Level> list = levelMgr.getLevels();
        int sel = levelMgr.getSelectedIndex();

        int cols = 2;
        int cardW = 420;
        int cardH = 75;
        int startX = 45;
        int startY = 105;

        for (int i = 0; i < list.size(); i++) {
            Level lvl = list.get(i);
            int col = i % cols;
            int row = i / cols;
            int cx = startX + col * (cardW + 30);
            int cy = startY + row * (cardH + 12);

            boolean isCurrent = (i == sel);

            if (isCurrent) {
                g.setColor(new Color(0x35, 0x22, 0x58));
                g.fillRoundRect(cx - 3, cy - 3, cardW + 6, cardH + 6, 10, 10);
                g.setColor(CELESTE_CYAN);
                g.drawRoundRect(cx - 3, cy - 3, cardW + 6, cardH + 6, 10, 10);
            } else {
                g.setColor(new Color(0x18, 0x12, 0x30, 220));
                g.fillRoundRect(cx, cy, cardW, cardH, 8, 8);
                g.setColor(new Color(0x38, 0x2a, 0x54));
                g.drawRoundRect(cx, cy, cardW, cardH, 8, 8);
            }

            if (lvl.unlocked) {
                g.setFont(new Font("Monospaced", Font.BOLD, 12));
                g.setColor(lvl.isBoss ? CELESTE_MAGENTA : CELESTE_GOLD);
                g.drawString(lvl.chapter + (lvl.isBoss ? " [BOSS]" : ""), cx + 16, cy + 22);

                g.setFont(new Font("Monospaced", Font.BOLD, 16));
                g.setColor(Color.WHITE);
                g.drawString(lvl.title, cx + 16, cy + 44);

                g.setFont(new Font("Monospaced", Font.PLAIN, 11));
                g.setColor(new Color(0xa0, 0xa8, 0xc8));
                g.drawString(lvl.bpm + " BPM | " + lvl.description, cx + 16, cy + 62);

                g.setColor(CELESTE_GOLD);
                String stars = (lvl.starsEarned > 0) ? "★".repeat(lvl.starsEarned) : "☆☆☆";
                g.drawString(stars, cx + cardW - 65, cy + 24);
            } else {
                g.setFont(new Font("Monospaced", Font.BOLD, 14));
                g.setColor(new Color(0x60, 0x55, 0x75));
                g.drawString("LOCKED (Complete previous level)", cx + 16, cy + 42);
            }
        }

        // Return to Title Menu Card
        int backY = startY + 5 * (cardH + 12) + 10;
        int backX = WIDTH / 2 - 160;
        boolean backSelected = levelMgr.isBackSelected();
        g.setColor(backSelected ? new Color(0x45, 0x18, 0x38) : new Color(0x18, 0x12, 0x30));
        g.fillRoundRect(backX, backY, 320, 36, 8, 8);
        g.setColor(backSelected ? CELESTE_MAGENTA : new Color(0x38, 0x2a, 0x54));
        g.drawRoundRect(backX, backY, 320, 36, 8, 8);
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(backSelected ? Color.WHITE : new Color(0xba, 0xa0, 0xc8));
        String backTxt = backSelected ? ">> RETURN TO TITLE MENU <<" : "RETURN TO TITLE MENU";
        g.drawString(backTxt, backX + 160 - g.getFontMetrics().stringWidth(backTxt) / 2, backY + 23);

        // Bottom Navigation Bar
        int barY = HEIGHT - 35;
        g.setColor(new Color(0x08, 0x06, 0x14));
        g.fillRect(0, barY - 10, WIDTH, 45);
        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        g.setColor(CELESTE_CYAN);
        g.drawString("[LEFT SHIFT] Next Level", 80, barY + 12);
        g.setColor(CELESTE_GOLD);
        g.drawString("[RIGHT SHIFT] Launch Level / Select", WIDTH / 2 - 70, barY + 12);
        g.setColor(CELESTE_MAGENTA);
        g.drawString("[BOTH SHIFT] Menu", WIDTH - 180, barY + 12);
    }
}
