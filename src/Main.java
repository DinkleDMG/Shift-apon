import game.*;
import music.AudioManager;
import render.CelesteRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Shift-apon - A Patapon-inspired rhythm adventure with a Celeste visual aesthetic.
 * Controls are strictly operated using ONLY Left Shift and Right Shift!
 * - Left Shift:  Drum 1 ("SHIFT") / Cycle menu selections
 * - Right Shift: Drum 2 ("APON")  / Confirm selections / Attack
 * - Both Shift:  Drum 3 ("CHAKA") / Defend / Hold for 1.2s to Pause
 */
public class Main extends JPanel implements KeyListener, Runnable {
    public static final int WINDOW_WIDTH = 960;
    public static final int WINDOW_HEIGHT = 640;
    public static final int FPS = 60;

    // Subsystems
    private final AudioManager audio = AudioManager.getInstance();
    private final LevelManager levelMgr = new LevelManager();
    private final CelesteRenderer renderer = new CelesteRenderer();
    private final ParticleSystem particles = new ParticleSystem(WINDOW_WIDTH, WINDOW_HEIGHT);
    private final BufferedImage pixelCanvas = new BufferedImage(WINDOW_WIDTH / 2, WINDOW_HEIGHT / 2, BufferedImage.TYPE_INT_ARGB);
    private RhythmEngine rhythm;

    // Game lifecycle
    private GameState state = GameState.MENU;
    private Thread gameThread;
    private volatile boolean running = false;
    private int frameCount = 0;

    // Input tracking (Strictly Left Shift and Right Shift)
    private boolean leftShiftDown = false;
    private boolean rightShiftDown = false;
    private boolean leftShiftWasDown = false;
    private boolean rightShiftWasDown = false;
    private int bothShiftsHeldFrames = 0;

    // Active gameplay state
    private Level currentLevel;
    private final List<Unit> playerUnits = new ArrayList<>();
    private final List<Unit> enemyUnits = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private int cameraX = 0;
    private int score = 0;
    private int tutorialStep = 0;
    private int screenShake = 0;

    // Level clear celebration animation state
    private boolean inCelebration = false;
    private int celebrationTimer = 0;
    private static final int CELEBRATION_DURATION = 210; // ~3.5 seconds

    // Menu selections (All navigated via Left Shift to cycle, Right Shift to confirm)
    private int titleMenuIndex = 0; // 0 = Start Expedition, 1 = Level Select, 2 = How To Play
    private int pauseMenuIndex = 0; // 0 = Resume, 1 = Restart, 2 = Level Select, 3 = Title Menu
    private int resultMenuIndex = 0; // 0 = Next/Retry, 1 = Level Select, 2 = Title Menu

    public Main() {
        setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        setBackground(CelesteRenderer.SKY_TOP);
        setFocusable(true);
        addKeyListener(this);
        requestFocusInWindow();

        rhythm = new RhythmEngine(120);
        audio.playTitleMusic();
    }

    public void start() {
        if (!running) {
            running = true;
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        final double nsPerFrame = 1_000_000_000.0 / FPS;
        double delta = 0;

        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerFrame;
            lastTime = now;

            while (delta >= 1.0) {
                frameCount++;
                updateGame();
                delta -= 1.0;
            }

            repaint();

            try {
                Thread.sleep(2);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    // ---------------------------------------------------------------------------------
    // Core Game Update Loop
    // ---------------------------------------------------------------------------------

    private void updateGame() {
        // Detect fresh presses
        boolean leftJustPressed = leftShiftDown && !leftShiftWasDown;
        boolean rightJustPressed = rightShiftDown && !rightShiftWasDown;

        // Both shift hold timer (1.2 seconds = ~72 frames)
        if (leftShiftDown && rightShiftDown) {
            bothShiftsHeldFrames++;
            if (bothShiftsHeldFrames == 70) {
                handleBothShiftsHeld();
            }
        } else {
            bothShiftsHeldFrames = 0;
        }

        particles.update(WINDOW_WIDTH, WINDOW_HEIGHT);
        if (screenShake > 0) screenShake--;

        switch (state) {
            case MENU:
                updateMenu(leftJustPressed, rightJustPressed);
                break;
            case LEVEL_SELECT:
                updateLevelSelect(leftJustPressed, rightJustPressed);
                break;
            case PLAYING:
                updatePlaying(leftJustPressed, rightJustPressed);
                break;
            case PAUSED:
                updatePaused(leftJustPressed, rightJustPressed);
                break;
            case VICTORY:
            case DEFEAT:
                updateResults(leftJustPressed, rightJustPressed);
                break;
            case HOW_TO_PLAY:
                if (rightJustPressed || leftJustPressed) {
                    audio.playMenuConfirm();
                    state = GameState.MENU;
                }
                break;
        }

        leftShiftWasDown = leftShiftDown;
        rightShiftWasDown = rightShiftDown;
    }

    private void handleBothShiftsHeld() {
        if (state == GameState.PLAYING) {
            audio.playMenuConfirm();
            state = GameState.PAUSED;
            pauseMenuIndex = 0;
        } else if (state == GameState.LEVEL_SELECT) {
            audio.playMenuConfirm();
            state = GameState.MENU;
            audio.playTitleMusic();
        }
    }

    // ---------------------------------------------------------------------------------
    // Menu States (Controlled ONLY by Left Shift & Right Shift)
    // ---------------------------------------------------------------------------------

    private void updateMenu(boolean leftJustPressed, boolean rightJustPressed) {
        if (leftJustPressed) {
            titleMenuIndex = (titleMenuIndex + 1) % 3;
            audio.playMenuTick();
        }
        if (rightJustPressed) {
            audio.playMenuConfirm();
            if (titleMenuIndex == 0) {
                // Start campaign from first unlocked level
                startLevel(0);
            } else if (titleMenuIndex == 1) {
                state = GameState.LEVEL_SELECT;
            } else if (titleMenuIndex == 2) {
                state = GameState.HOW_TO_PLAY;
            }
        }
    }

    private void updateLevelSelect(boolean leftJustPressed, boolean rightJustPressed) {
        if (leftJustPressed) {
            levelMgr.cycleNext();
            audio.playMenuTick();
        }
        if (rightJustPressed) {
            if (levelMgr.isBackSelected()) {
                audio.playMenuConfirm();
                state = GameState.MENU;
                audio.playTitleMusic();
            } else {
                Level lvl = levelMgr.getSelectedLevel();
                if (lvl != null && lvl.unlocked) {
                    audio.playMenuConfirm();
                    startLevel(lvl.id);
                } else {
                    audio.playBlock(); // Buzzer for locked level
                }
            }
        }
    }

    private void updatePaused(boolean leftJustPressed, boolean rightJustPressed) {
        if (leftJustPressed) {
            pauseMenuIndex = (pauseMenuIndex + 1) % 4;
            audio.playMenuTick();
        }
        if (rightJustPressed) {
            audio.playMenuConfirm();
            if (pauseMenuIndex == 0) {
                state = GameState.PLAYING;
            } else if (pauseMenuIndex == 1) {
                startLevel(currentLevel.id);
            } else if (pauseMenuIndex == 2) {
                state = GameState.LEVEL_SELECT;
                audio.playTitleMusic();
            } else if (pauseMenuIndex == 3) {
                state = GameState.MENU;
                audio.playTitleMusic();
            }
        }
    }

    private void updateResults(boolean leftJustPressed, boolean rightJustPressed) {
        if (leftJustPressed) {
            resultMenuIndex = (resultMenuIndex + 1) % 3;
            audio.playMenuTick();
        }
        if (rightJustPressed) {
            audio.playMenuConfirm();
            if (resultMenuIndex == 0) {
                if (state == GameState.VICTORY && currentLevel.id + 1 < levelMgr.getLevels().size()) {
                    startLevel(currentLevel.id + 1);
                } else {
                    startLevel(currentLevel.id); // Retry
                }
            } else if (resultMenuIndex == 1) {
                state = GameState.LEVEL_SELECT;
                audio.playTitleMusic();
            } else {
                state = GameState.MENU;
                audio.playTitleMusic();
            }
        }
    }

    // ---------------------------------------------------------------------------------
    // In-Game Rhythm & Combat Update
    // ---------------------------------------------------------------------------------

    private void startLevel(int levelId) {
        currentLevel = levelMgr.getLevel(levelId);
        playerUnits.clear();
        enemyUnits.clear();
        projectiles.clear();
        cameraX = 0;
        score = 0;
        tutorialStep = 0;
        screenShake = 0;
        inCelebration = false;
        celebrationTimer = 0;

        rhythm.setBpm(currentLevel.bpm);
        rhythm.reset();

        // Music track setup (120 BPM vs 138-150 BPM Boss)
        if (currentLevel.isBoss) {
            audio.playBossMusic();
        } else {
            audio.playOverworldMusic();
        }

        // Spawn player units in clear squad formation (Archers -> Skirmishers -> Spearmen -> Shieldbearers)
        int groundY = 440;
        int startX = 70;
        int slotSpacing = 42;
        int slot = 0;

        // 1. Blonde Elf Archers (Back line)
        for (int i = 0; i < currentLevel.yumiponCount; i++) {
            float uX = startX + slot * slotSpacing;
            Unit u = new Unit(uX, groundY, "yumipon", true, 85, 28, 6, false);
            u.formationSlot = slot;
            u.minX = 50 + slot * slotSpacing;
            playerUnits.add(u);
            slot++;
        }
        // 2. Axe Thrower Skirmishers (Mid-back line)
        for (int i = 0; i < currentLevel.throwerCount; i++) {
            float uX = startX + slot * slotSpacing;
            Unit u = new Unit(uX, groundY, "thrower", true, 95, 30, 8, false);
            u.formationSlot = slot;
            u.minX = 50 + slot * slotSpacing;
            playerUnits.add(u);
            slot++;
        }
        // 3. Male Spearmen (Mid-front line)
        for (int i = 0; i < currentLevel.yariponCount; i++) {
            float uX = startX + slot * slotSpacing;
            Unit u = new Unit(uX, groundY, "yaripon", true, 110, 32, 10, false);
            u.formationSlot = slot;
            u.minX = 50 + slot * slotSpacing;
            playerUnits.add(u);
            slot++;
        }
        // 4. Shieldbearers (Front line)
        for (int i = 0; i < currentLevel.tateponCount; i++) {
            float uX = startX + slot * slotSpacing;
            Unit u = new Unit(uX, groundY, "tatepon", true, 160, 16, 25, false);
            u.formationSlot = slot;
            u.minX = 50 + slot * slotSpacing;
            playerUnits.add(u);
            slot++;
        }

        // Spawn enemies
        for (Level.EnemySpawn spawn : currentLevel.enemySpawns) {
            enemyUnits.add(new Unit(spawn.x, groundY, spawn.type, false, spawn.hp, spawn.attack, spawn.defense, spawn.isBoss));
        }

        state = GameState.PLAYING;
    }

    private void updatePlaying(boolean leftJustPressed, boolean rightJustPressed) {
        // If in celebratory level-clear sequence, animate squad jumping, play victory theme, and countdown
        if (inCelebration) {
            celebrationTimer--;
            // Ambient celebratory sparks and confetti
            if (frameCount % 6 == 0) {
                float sparkX = cameraX + 80 + (float)(Math.random() * (WINDOW_WIDTH - 160));
                float sparkY = 160 + (float)(Math.random() * 220);
                particles.spawnFeverSparks(sparkX, sparkY);
            }
            for (Unit u : playerUnits) u.update(rhythm.getBeatProgress(), false);
            updateProjectiles();
            updateCamera();

            if (celebrationTimer <= 0) {
                inCelebration = false;
                state = GameState.VICTORY;
                resultMenuIndex = 0;
                int stars = (rhythm.getMaxCombo() >= 8) ? 3 : (rhythm.getMaxCombo() >= 4 ? 2 : 1);
                float frontX = 0;
                for (Unit u : playerUnits) {
                    if (u.alive && u.x > frontX) frontX = u.x;
                }
                score = rhythm.getMaxCombo() * 250 + (int) frontX;
                levelMgr.unlockNextLevel(currentLevel.id, stars, score);
            }
            return;
        }

        // Handle tutorial dialogue dismissal with Right Shift
        if (currentLevel.tutorialDialogue != null && tutorialStep < currentLevel.tutorialDialogue.length) {
            if (rightJustPressed) {
                tutorialStep++;
                audio.playMenuConfirm();
                return;
            }
        }

        // Drum input registration
        if (leftJustPressed && rightJustPressed) {
            audio.playChaka();
            rhythm.registerInput(RhythmEngine.InputBeat.BOTH);
            particles.spawnDustPuff(cameraX + WINDOW_WIDTH / 2, 440);
        } else if (leftJustPressed) {
            audio.playShift();
            rhythm.registerInput(RhythmEngine.InputBeat.LEFT);
            particles.addPopup(cameraX + WINDOW_WIDTH / 2 - 40, 140, "SHIFT!", CelesteRenderer.CELESTE_CYAN, 18);
        } else if (rightJustPressed) {
            audio.playApon();
            rhythm.registerInput(RhythmEngine.InputBeat.RIGHT);
            particles.addPopup(cameraX + WINDOW_WIDTH / 2 + 40, 140, "APON!", CelesteRenderer.CELESTE_MAGENTA, 18);
        }

        // Update rhythm clock
        boolean newBeat = rhythm.update();
        if (newBeat) {
            // Check if Shift-apons are executing an action during the response measure
            RhythmEngine.CommandType executed = rhythm.getLastExecutedCommand();
            if (executed != RhythmEngine.CommandType.NONE) {
                executePlayerCommand(executed, rhythm.getExecutionBeat());
            }
        }

        // Update units
        for (Unit u : playerUnits) u.update(rhythm.getBeatProgress(), rhythm.isFeverMode());
        for (Unit u : enemyUnits) u.update(rhythm.getBeatProgress(), false);

        // Maintain formation spacing so heroes never bunch up when retreating
        for (int i = 0; i < playerUnits.size() - 1; i++) {
            Unit u1 = playerUnits.get(i);
            Unit u2 = playerUnits.get(i + 1);
            if (u1.alive && u2.alive) {
                float spacing = u2.targetX - u1.targetX;
                if (spacing < 36) {
                    float push = (36 - spacing) * 0.5f;
                    u1.targetX = Math.max(u1.minX, u1.targetX - push);
                    u2.targetX += push;
                }
            }
        }

        // Update projectiles
        updateProjectiles();

        // Update enemy AI & telegraphed combat
        updateEnemyAI();

        // Update camera position to follow player army
        updateCamera();

        // Check victory / defeat conditions
        checkGameEndConditions();
    }

    private void executePlayerCommand(RhythmEngine.CommandType cmd, int beatStep) {
        if (beatStep == 0) {
            audio.playChant(cmd == RhythmEngine.CommandType.MARCH ? "march" :
                            cmd == RhythmEngine.CommandType.ATTACK ? "attack" :
                            cmd == RhythmEngine.CommandType.DEFEND ? "defend" : "retreat");
            particles.addPopup(cameraX + WINDOW_WIDTH / 2, 200, cmd.chant, CelesteRenderer.CELESTE_GOLD, 24);
            if (rhythm.isFeverMode()) {
                audio.playFever();
                particles.spawnFeverSparks(cameraX + WINDOW_WIDTH / 2, 220);
            }
        }

        switch (cmd) {
            case MARCH:
                for (Unit u : playerUnits) {
                    if (u.alive) {
                        int marchDist = rhythm.isFeverMode() ? 35 : 22;
                        u.march(marchDist);
                        particles.spawnDustPuff(u.x, u.y);
                    }
                }
                break;
            case ATTACK:
                for (Unit u : playerUnits) {
                    if (u.alive) {
                        u.attackAction();
                        if ("yumipon".equals(u.type)) {
                            // Shoot arrow
                            projectiles.add(new Projectile(u.x + 10, u.y - 15, 8.5f, -1.5f,
                                                           u.attack * (rhythm.isFeverMode() ? 2 : 1), true, "arrow"));
                        } else if ("thrower".equals(u.type)) {
                            // Throw spinning hand axe with gravitational arc
                            projectiles.add(new Projectile(u.x + 10, u.y - 18, 7.2f, -3.2f,
                                                           u.attack * (rhythm.isFeverMode() ? 2 : 1), true, "throwing_axe"));
                        } else {
                            // Melee thrust
                            Unit nearest = findNearestEnemy(u, 140);
                            if (nearest != null) {
                                int dmg = nearest.takeDamage(u.attack * (rhythm.isFeverMode() ? 2 : 1));
                                audio.playHit();
                                screenShake = 4;
                                particles.spawnHitSparks(nearest.x, nearest.y - 15, CelesteRenderer.CELESTE_CYAN, 12);
                                particles.addPopup(nearest.x, nearest.y - 40, "-" + dmg, CelesteRenderer.CELESTE_CYAN, 18);
                            }
                        }
                    }
                }
                break;
            case DEFEND:
                for (Unit u : playerUnits) {
                    if (u.alive) {
                        u.defendAction();
                    }
                }
                audio.playBlock();
                break;
            case RETREAT:
                for (Unit u : playerUnits) {
                    if (u.alive) {
                        u.retreat(35);
                        particles.spawnDustPuff(u.x, u.y);
                    }
                }
                break;
        }
    }

    private Unit findNearestEnemy(Unit player, int maxDist) {
        Unit target = null;
        float minDist = maxDist;
        for (Unit e : enemyUnits) {
            if (e.alive) {
                float dist = Math.abs(e.x - player.x);
                if (dist < minDist) {
                    minDist = dist;
                    target = e;
                }
            }
        }
        return target;
    }

    private void updateProjectiles() {
        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile p = it.next();
            p.update();

            // Check collision
            if (p.isPlayer) {
                for (Unit e : enemyUnits) {
                    if (e.alive && Math.abs(p.x - e.x) < 25 && Math.abs(p.y - (e.y - 20)) < 35) {
                        int dmg = e.takeDamage(p.damage);
                        audio.playHit();
                        screenShake = 3;
                        particles.spawnHitSparks(e.x, e.y - 20, CelesteRenderer.CELESTE_CYAN, 10);
                        particles.addPopup(e.x, e.y - 40, "-" + dmg, CelesteRenderer.CELESTE_CYAN, 16);
                        p.active = false;
                        break;
                    }
                }
            } else {
                for (Unit pl : playerUnits) {
                    if (pl.alive && Math.abs(p.x - pl.x) < 25 && Math.abs(p.y - (pl.y - 20)) < 35) {
                        int dmg = pl.takeDamage(p.damage);
                        if (pl.isDefending) {
                            audio.playBlock();
                        } else {
                            audio.playHit();
                            screenShake = 5;
                        }
                        particles.spawnHitSparks(pl.x, pl.y - 20, CelesteRenderer.CELESTE_MAGENTA, 10);
                        particles.addPopup(pl.x, pl.y - 40, "-" + dmg, CelesteRenderer.CELESTE_MAGENTA, 16);
                        p.active = false;
                        break;
                    }
                }
            }

            if (!p.active || p.y > 450 || p.x > currentLevel.targetDistance + 200 || p.x < -100) {
                it.remove();
            }
        }
    }

    private void updateEnemyAI() {
        for (Unit e : enemyUnits) {
            if (!e.alive) continue;

            // Find closest player unit
            Unit target = null;
            float minDist = 180;
            for (Unit p : playerUnits) {
                if (p.alive) {
                    float dist = Math.abs(p.x - e.x);
                    if (dist < minDist) {
                        minDist = dist;
                        target = p;
                    }
                }
            }

            if (target != null && e.attackCooldown == 0) {
                if ("stone_thrower".equals(e.type) || e.isBoss) {
                    // Heavy telegraphed attack
                    if (e.telegraphTimer == 0) {
                        e.telegraphTimer = 45; // Telegraph red warning
                        particles.addPopup(e.x, e.y - 55, "!", Color.RED, 22);
                    } else if (e.telegraphTimer == 1) {
                        // Launch boulder / shockwave
                        projectiles.add(new Projectile(e.x - 15, e.y - 30, -5.5f, -3.5f, e.attack, false, "boulder"));
                        e.attackCooldown = 120;
                        e.attackAction();
                    }
                } else if (!"bramble".equals(e.type)) {
                    // Melee enemy attack
                    if (minDist < 60) {
                        e.attackAction();
                        int dmg = target.takeDamage(e.attack);
                        if (target.isDefending) {
                            audio.playBlock();
                        } else {
                            audio.playHit();
                            screenShake = 3;
                        }
                        particles.addPopup(target.x, target.y - 40, "-" + dmg, CelesteRenderer.CELESTE_MAGENTA, 16);
                        e.attackCooldown = 75;
                    }
                }
            }
        }
    }

    private void updateCamera() {
        float frontX = 0;
        for (Unit u : playerUnits) {
            if (u.alive && u.x > frontX) frontX = u.x;
        }
        int desiredCam = Math.max(0, (int) frontX - 280);
        desiredCam = Math.min(desiredCam, currentLevel.targetDistance - WINDOW_WIDTH + 200);
        cameraX += (desiredCam - cameraX) * 0.12f;
    }

    private void checkGameEndConditions() {
        if (inCelebration) return;

        boolean anyPlayerAlive = false;
        for (Unit p : playerUnits) {
            if (p.alive) {
                anyPlayerAlive = true;
                break;
            }
        }

        if (!anyPlayerAlive) {
            state = GameState.DEFEAT;
            resultMenuIndex = 0;
            return;
        }

        // Check if all enemies defeated or waystone reached
        boolean allEnemiesDead = true;
        for (Unit e : enemyUnits) {
            if (e.alive) {
                allEnemiesDead = false;
                break;
            }
        }

        float frontX = 0;
        for (Unit u : playerUnits) {
            if (u.alive && u.x > frontX) frontX = u.x;
        }

        if (allEnemiesDead || frontX >= currentLevel.targetDistance - 150) {
            inCelebration = true;
            celebrationTimer = CELEBRATION_DURATION;
            audio.playVictoryMusic();
            for (Unit u : playerUnits) {
                if (u.alive) {
                    u.isCelebrating = true;
                }
            }
            particles.addPopup(cameraX + WINDOW_WIDTH / 2, 210, "STAGE CLEARED!", CelesteRenderer.CELESTE_GOLD, 30);
            for (int i = 0; i < 16; i++) {
                particles.spawnFeverSparks(cameraX + WINDOW_WIDTH / 2 - 120 + i * 16, 240);
            }
        }
    }

    // ---------------------------------------------------------------------------------
    // Rendering Dispatch
    // ---------------------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Apply screen shake
        int sx = 0, sy = 0;
        if (screenShake > 0) {
            sx = (int) ((Math.random() * 2 - 1) * screenShake);
            sy = (int) ((Math.random() * 2 - 1) * screenShake);
            g2d.translate(sx, sy);
        }

        switch (state) {
            case MENU:
                renderMenu(g2d);
                break;
            case LEVEL_SELECT:
                renderer.renderLevelSelector(g2d, levelMgr, frameCount);
                break;
            case PLAYING:
            case PAUSED:
                renderPlaying(g2d);
                if (state == GameState.PAUSED) {
                    renderPauseOverlay(g2d);
                }
                break;
            case VICTORY:
                renderPlaying(g2d);
                renderVictoryOverlay(g2d);
                break;
            case DEFEAT:
                renderPlaying(g2d);
                renderDefeatOverlay(g2d);
                break;
            case HOW_TO_PLAY:
                renderHowToPlay(g2d);
                break;
        }

        if (screenShake > 0) {
            g2d.translate(-sx, -sy);
        }
    }

    private void renderPixelWorld(Graphics2D target, Consumer<Graphics2D> drawer) {
        Graphics2D gp = pixelCanvas.createGraphics();
        gp.setComposite(AlphaComposite.Src);
        gp.setColor(new Color(0, 0, 0, 0));
        gp.fillRect(0, 0, pixelCanvas.getWidth(), pixelCanvas.getHeight());
        gp.setComposite(AlphaComposite.SrcOver);

        gp.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        gp.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        gp.scale(0.5, 0.5);

        drawer.accept(gp);
        gp.dispose();

        Object prevInterp = target.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        target.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        target.drawImage(pixelCanvas, 0, 0, WINDOW_WIDTH, WINDOW_HEIGHT, null);
        if (prevInterp != null) {
            target.setRenderingHint(RenderingHints.KEY_INTERPOLATION, prevInterp);
        }
    }

    private void renderMenu(Graphics2D g) {
        // Pixel-art Celeste mountain backdrop + marching heroes + looming Crag Cyclops boss
        renderPixelWorld(g, gp -> {
            renderer.renderBackground(gp, "SNOW_MOUNTAIN", (int) (frameCount * 0.4), frameCount, false);
            renderer.renderTerrain(gp, 0, WINDOW_WIDTH, frameCount, false);
            particles.renderAmbient(gp);

            // Pulsing cyan & gold diamond rhythm shockwaves between heroes and boss
            float menuBeat = (float) (0.5 + 0.5 * Math.sin(frameCount * 0.10));
            renderer.renderBeatShockwaves(gp, 470, 428, menuBeat, true, frameCount);

            // Marching mini human mountaineers on the left
            for (int i = 0; i < 4; i++) {
                int ux = 140 + i * 52 + (int)(Math.sin(frameCount * 0.05 + i) * 6);
                int uy = 438;
                int bob = (int)(Math.abs(Math.sin(frameCount * 0.12 + i)) * 5);
                // Shadow
                gp.setColor(new Color(10, 10, 25, 90));
                gp.fillOval(ux - 10, uy - 1, 20, 6);
                // Boots & legs
                gp.setColor(CelesteRenderer.BOOT_BROWN);
                gp.fillRect(ux - 5, uy - 6 - bob, 4, 6);
                gp.fillRect(ux + 1, uy - 6 - bob, 4, 6);
                // Parka coat
                Color pColor = (i % 2 == 0) ? new Color(0x2b, 0x6c, 0xb0) : new Color(0x23, 0x4e, 0x52);
                gp.setColor(pColor);
                gp.fillRoundRect(ux - 7, uy - 20 - bob, 14, 14, 4, 4);
                // Scarf
                gp.setColor(CelesteRenderer.CELESTE_MAGENTA);
                gp.fillRect(ux - 6, uy - 21 - bob, 12, 3);
                // Human Head
                gp.setColor(CelesteRenderer.SKIN_TONE);
                gp.fillOval(ux - 5, uy - 29 - bob, 10, 10);
                // Madeline hair
                Color hColor = (i == 0) ? new Color(0xd9, 0x38, 0x3a) : (i == 1) ? new Color(0x5c, 0x38, 0x24) : new Color(0xe2, 0xa0, 0x3f);
                gp.setColor(hColor);
                gp.fillArc(ux - 6, uy - 31 - bob, 12, 10, 0, 180);
                // Flowing hair tail
                int hTail = (int)(Math.sin(frameCount * 0.2 + i) * 3);
                gp.fillOval(ux - 11, uy - 27 - bob + hTail, 6, 6);
                // Eye
                gp.setColor(new Color(0x18, 0x22, 0x3a));
                gp.fillRect(ux + 1, uy - 25 - bob, 2, 2);
            }

            // Looming Crag Cyclops Boss on the right
            renderer.drawCragCyclopsBoss(gp, 790, 440, frameCount, false, false, "boss_golem");
        });

        // Title: Shift-apon
        g.setFont(new Font("Monospaced", Font.BOLD, 74));
        int tx = WINDOW_WIDTH / 2 - 250;
        int ty = 190;
        // Shadow & Glow
        g.setColor(new Color(0x0a, 0x06, 0x18));
        g.drawString("Shift-apon", tx + 4, ty + 4);
        g.setColor(CelesteRenderer.CELESTE_MAGENTA);
        g.drawString("Shift-apon", tx + 2, ty + 2);
        g.setColor(CelesteRenderer.CELESTE_CYAN);
        g.drawString("Shift-apon", tx, ty);

        // Subtitle
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        g.setColor(CelesteRenderer.CELESTE_GOLD);
        String sub = "CELESTIAL RHYTHM ODYSSEY";
        g.drawString(sub, WINDOW_WIDTH / 2 - g.getFontMetrics().stringWidth(sub) / 2, 226);

        // Menu Choices (Left Shift cycles, Right Shift selects)
        String[] options = { "START EXPEDITION", "LEVEL SELECTOR", "HOW TO PLAY" };
        int startY = 290;
        for (int i = 0; i < options.length; i++) {
            boolean isSel = (i == titleMenuIndex);
            int by = startY + i * 50;
            int bx = WINDOW_WIDTH / 2 - 160;

            g.setColor(isSel ? new Color(0x28, 0x1a, 0x48) : new Color(0x14, 0x10, 0x28, 200));
            g.fillRoundRect(bx, by, 320, 38, 8, 8);
            g.setColor(isSel ? CelesteRenderer.CELESTE_CYAN : new Color(0x40, 0x30, 0x5a));
            g.drawRoundRect(bx, by, 320, 38, 8, 8);

            g.setFont(new Font("Monospaced", Font.BOLD, 16));
            g.setColor(isSel ? Color.WHITE : new Color(0xa0, 0x90, 0xc0));
            String label = isSel ? ">> " + options[i] + " <<" : options[i];
            g.drawString(label, bx + 160 - g.getFontMetrics().stringWidth(label) / 2, by + 25);
        }

        // On-Screen Controls Hint Bar
        int barY = WINDOW_HEIGHT - 45;
        g.setColor(new Color(0x0c, 0x08, 0x1c, 240));
        g.fillRect(0, barY - 10, WINDOW_WIDTH, 55);
        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        g.setColor(CelesteRenderer.CELESTE_CYAN);
        g.drawString("[LEFT SHIFT]  Cycle Options", 120, barY + 14);
        g.setColor(CelesteRenderer.CELESTE_GOLD);
        g.drawString("[RIGHT SHIFT] Confirm Selection", WIDTH / 2 + 60, barY + 14);
    }

    private void renderPlaying(Graphics2D g) {
        boolean isBoss = (currentLevel != null && currentLevel.isBoss);
        String theme = (currentLevel != null) ? currentLevel.bgTheme : "SNOW_MOUNTAIN";
        int levelW = (currentLevel != null) ? currentLevel.targetDistance : 1200;

        renderPixelWorld(g, gp -> {
            renderer.renderBackground(gp, theme, cameraX, frameCount, isBoss);
            particles.renderAmbient(gp);
            renderer.renderTerrain(gp, cameraX, levelW, frameCount, isBoss);

            // Rhythm diamond shockwaves pulsing from the frontmost hero
            int waveX = 240;
            for (Unit u : playerUnits) {
                if (u.alive) {
                    waveX = Math.max(waveX, (int) u.x - cameraX + 60);
                }
            }
            renderer.renderBeatShockwaves(gp, waveX, 428, rhythm.getBeatPulse(), rhythm.isFeverMode(), frameCount);

            renderer.renderUnits(gp, playerUnits, cameraX, rhythm.getBeatPulse(), rhythm.isFeverMode(), frameCount);
            renderer.renderUnits(gp, enemyUnits, cameraX, rhythm.getBeatPulse(), false, frameCount);
            renderer.renderProjectiles(gp, projectiles, cameraX);
            particles.renderParticles(gp, cameraX);
        });

        particles.renderPopups(g, cameraX);

        if (currentLevel != null) {
            renderer.renderHUD(g, rhythm, currentLevel, cameraX, score);
            if (currentLevel.tutorialDialogue != null && tutorialStep < currentLevel.tutorialDialogue.length) {
                renderer.renderTutorialBox(g, currentLevel.tutorialDialogue, tutorialStep, currentLevel.taughtCommand);
            }
        }

        if (inCelebration) {
            renderer.renderCelebrationBanner(g, celebrationTimer, CELEBRATION_DURATION, frameCount);
        }
    }

    private void renderPauseOverlay(Graphics2D g) {
        g.setColor(new Color(0x08, 0x06, 0x14, 210));
        g.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        g.setFont(new Font("Monospaced", Font.BOLD, 42));
        g.setColor(CelesteRenderer.CELESTE_GOLD);
        String pTitle = "EXPEDITION PAUSED";
        g.drawString(pTitle, WINDOW_WIDTH / 2 - g.getFontMetrics().stringWidth(pTitle) / 2, 170);

        String[] options = { "RESUME EXPEDITION", "RESTART LEVEL", "LEVEL SELECTOR", "TITLE MENU" };
        int startY = 230;
        for (int i = 0; i < options.length; i++) {
            boolean isSel = (i == pauseMenuIndex);
            int by = startY + i * 50;
            int bx = WINDOW_WIDTH / 2 - 160;

            g.setColor(isSel ? new Color(0x35, 0x22, 0x58) : new Color(0x18, 0x12, 0x30));
            g.fillRoundRect(bx, by, 320, 38, 8, 8);
            g.setColor(isSel ? CelesteRenderer.CELESTE_CYAN : new Color(0x44, 0x34, 0x62));
            g.drawRoundRect(bx, by, 320, 38, 8, 8);

            g.setFont(new Font("Monospaced", Font.BOLD, 15));
            g.setColor(isSel ? Color.WHITE : new Color(0xa0, 0x90, 0xc0));
            String label = isSel ? ">> " + options[i] + " <<" : options[i];
            g.drawString(label, bx + 160 - g.getFontMetrics().stringWidth(label) / 2, by + 25);
        }

        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        g.setColor(CelesteRenderer.CELESTE_CYAN);
        g.drawString("[LEFT SHIFT] Cycle   |   [RIGHT SHIFT] Select", WINDOW_WIDTH / 2 - 145, 460);
    }

    private void renderVictoryOverlay(Graphics2D g) {
        g.setColor(new Color(0x0a, 0x08, 0x18, 220));
        g.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        g.setFont(new Font("Monospaced", Font.BOLD, 54));
        g.setColor(CelesteRenderer.CELESTE_GOLD);
        String vTitle = "SUMMIT VICTORY!";
        g.drawString(vTitle, WINDOW_WIDTH / 2 - g.getFontMetrics().stringWidth(vTitle) / 2, 160);

        g.setFont(new Font("Monospaced", Font.BOLD, 20));
        g.setColor(Color.WHITE);
        String stars = "RATING: " + (rhythm.getMaxCombo() >= 8 ? "★★★" : (rhythm.getMaxCombo() >= 4 ? "★★☆" : "★☆☆"));
        g.drawString(stars, WINDOW_WIDTH / 2 - g.getFontMetrics().stringWidth(stars) / 2, 210);

        g.setColor(CelesteRenderer.CELESTE_CYAN);
        String comboStr = "MAX RHYTHM COMBO: " + rhythm.getMaxCombo();
        g.drawString(comboStr, WINDOW_WIDTH / 2 - g.getFontMetrics().stringWidth(comboStr) / 2, 245);

        String[] options = { "NEXT EXPEDITION", "LEVEL SELECTOR", "MAIN MENU" };
        int startY = 290;
        for (int i = 0; i < options.length; i++) {
            boolean isSel = (i == resultMenuIndex);
            int by = startY + i * 50;
            int bx = WINDOW_WIDTH / 2 - 160;

            g.setColor(isSel ? new Color(0x35, 0x22, 0x58) : new Color(0x18, 0x12, 0x30));
            g.fillRoundRect(bx, by, 320, 38, 8, 8);
            g.setColor(isSel ? CelesteRenderer.CELESTE_GOLD : new Color(0x44, 0x34, 0x62));
            g.drawRoundRect(bx, by, 320, 38, 8, 8);

            g.setFont(new Font("Monospaced", Font.BOLD, 15));
            g.setColor(isSel ? Color.WHITE : new Color(0xa0, 0x90, 0xc0));
            String label = isSel ? ">> " + options[i] + " <<" : options[i];
            g.drawString(label, bx + 160 - g.getFontMetrics().stringWidth(label) / 2, by + 25);
        }

        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        g.setColor(CelesteRenderer.CELESTE_CYAN);
        g.drawString("[LEFT SHIFT] Cycle   |   [RIGHT SHIFT] Select", WINDOW_WIDTH / 2 - 145, 480);
    }

    private void renderDefeatOverlay(Graphics2D g) {
        g.setColor(new Color(0x14, 0x06, 0x12, 230));
        g.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        g.setFont(new Font("Monospaced", Font.BOLD, 54));
        g.setColor(CelesteRenderer.CELESTE_MAGENTA);
        String dTitle = "FALLEN SHIFT-APONS";
        g.drawString(dTitle, WINDOW_WIDTH / 2 - g.getFontMetrics().stringWidth(dTitle) / 2, 170);

        g.setFont(new Font("Monospaced", Font.BOLD, 16));
        g.setColor(new Color(0xda, 0xc0, 0xd0));
        String tip = "Listen to the 120 BPM tempo and maintain rhythm!";
        g.drawString(tip, WINDOW_WIDTH / 2 - g.getFontMetrics().stringWidth(tip) / 2, 220);

        String[] options = { "RETRY EXPEDITION", "LEVEL SELECTOR", "MAIN MENU" };
        int startY = 270;
        for (int i = 0; i < options.length; i++) {
            boolean isSel = (i == resultMenuIndex);
            int by = startY + i * 50;
            int bx = WINDOW_WIDTH / 2 - 160;

            g.setColor(isSel ? new Color(0x45, 0x18, 0x32) : new Color(0x20, 0x0c, 0x1a));
            g.fillRoundRect(bx, by, 320, 38, 8, 8);
            g.setColor(isSel ? CelesteRenderer.CELESTE_MAGENTA : new Color(0x5a, 0x22, 0x40));
            g.drawRoundRect(bx, by, 320, 38, 8, 8);

            g.setFont(new Font("Monospaced", Font.BOLD, 15));
            g.setColor(isSel ? Color.WHITE : new Color(0xd0, 0xa0, 0xb0));
            String label = isSel ? ">> " + options[i] + " <<" : options[i];
            g.drawString(label, bx + 160 - g.getFontMetrics().stringWidth(label) / 2, by + 25);
        }

        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        g.setColor(CelesteRenderer.CELESTE_CYAN);
        g.drawString("[LEFT SHIFT] Cycle   |   [RIGHT SHIFT] Select", WINDOW_WIDTH / 2 - 145, 460);
    }

    private void renderHowToPlay(Graphics2D g) {
        g.setColor(new Color(0x0c, 0x08, 0x1e));
        g.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        g.setFont(new Font("Monospaced", Font.BOLD, 36));
        g.setColor(CelesteRenderer.CELESTE_GOLD);
        String hTitle = "HOW TO PLAY SHIFT-APON";
        g.drawString(hTitle, WINDOW_WIDTH / 2 - g.getFontMetrics().stringWidth(hTitle) / 2, 65);

        int panelW = 740;
        int panelH = 430;
        int px = WINDOW_WIDTH / 2 - panelW / 2;
        int py = 95;
        g.setColor(new Color(0x18, 0x12, 0x30));
        g.fillRoundRect(px, py, panelW, panelH, 12, 12);
        g.setColor(CelesteRenderer.CELESTE_CYAN);
        g.drawRoundRect(px, py, panelW, panelH, 12, 12);

        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        int ty = py + 36;
        g.setColor(CelesteRenderer.CELESTE_CYAN);
        g.drawString("1. CONTROLS: STRICTLY LEFT SHIFT AND RIGHT SHIFT!", px + 24, ty);
        g.setFont(new Font("Monospaced", Font.PLAIN, 13));
        g.setColor(Color.WHITE);
        g.drawString("• LEFT SHIFT  = Drum 'SHIFT' (Tap on beat) / Cycle menu options", px + 36, ty += 24);
        g.drawString("• RIGHT SHIFT = Drum 'APON'  (Tap on beat) / Confirm selection / Attack", px + 36, ty += 20);
        g.drawString("• BOTH SHIFTS = Drum 'CHAKA' (Defend) / Hold 1.2s to Pause or Exit", px + 36, ty += 20);

        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.setColor(CelesteRenderer.CELESTE_GOLD);
        g.drawString("2. SACRED 4-BEAT RHYTHM COMMANDS:", px + 24, ty += 36);
        g.setFont(new Font("Monospaced", Font.PLAIN, 13));
        g.setColor(Color.WHITE);
        g.drawString("• MARCH:   [LEFT] [LEFT] [LEFT] [RIGHT] (SHIFT SHIFT SHIFT APON!)", px + 36, ty += 24);
        g.drawString("• ATTACK:  [RIGHT] [RIGHT] [LEFT] [RIGHT] (APON APON SHIFT APON!)", px + 36, ty += 20);
        g.drawString("• DEFEND:  [LEFT] [RIGHT] [LEFT] [RIGHT] (SHIFT APON SHIFT APON!)", px + 36, ty += 20);
        g.drawString("• RETREAT: [RIGHT] [LEFT] [RIGHT] [LEFT] (APON SHIFT APON SHIFT!)", px + 36, ty += 20);

        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.setColor(CelesteRenderer.CELESTE_MAGENTA);
        g.drawString("3. CELESTIAL FEVER & BOSS FIGHTS:", px + 24, ty += 36);
        g.setFont(new Font("Monospaced", Font.PLAIN, 13));
        g.setColor(Color.WHITE);
        g.drawString("• Chain 3+ successful commands to trigger FEVER MODE (Double Attack & Speed!)", px + 36, ty += 24);
        g.drawString("• Normal levels run at 120 BPM; Boss Fights accelerate up to 150 BPM!", px + 36, ty += 20);
        g.drawString("• Play step-by-step tutorials to master each command without overwhelm!", px + 36, ty += 20);

        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(CelesteRenderer.CELESTE_GOLD);
        String ret = "[RIGHT SHIFT] Return to Main Menu";
        g.drawString(ret, WINDOW_WIDTH / 2 - g.getFontMetrics().stringWidth(ret) / 2, py + panelH + 35);
    }

    // ---------------------------------------------------------------------------------
    // Keyboard Event Handling (Left Shift & Right Shift via KeyLocation)
    // ---------------------------------------------------------------------------------

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_SHIFT) {
            if (e.getKeyLocation() == KeyEvent.KEY_LOCATION_LEFT) {
                leftShiftDown = true;
            } else if (e.getKeyLocation() == KeyEvent.KEY_LOCATION_RIGHT) {
                rightShiftDown = true;
            } else {
                // If location is unknown on obscure hardware, treat as left shift
                leftShiftDown = true;
            }
            e.consume();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_SHIFT) {
            if (e.getKeyLocation() == KeyEvent.KEY_LOCATION_LEFT) {
                leftShiftDown = false;
            } else if (e.getKeyLocation() == KeyEvent.KEY_LOCATION_RIGHT) {
                rightShiftDown = false;
            } else {
                leftShiftDown = false;
                rightShiftDown = false;
            }
            e.consume();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    // ---------------------------------------------------------------------------------
    // Application Entry Point
    // ---------------------------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Shift-apon");
            Main game = new Main();
            frame.add(game);
            frame.pack();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            game.start();
        });
    }
}
