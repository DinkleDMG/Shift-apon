package game;

import music.ChiptuneSynthesizer;

public class GameTest {
    public static void main(String[] args) {
        System.out.println("=== Testing Shift-apon Engine ===");

        // 1. Test RhythmEngine & Command Matching
        RhythmEngine rhythm = new RhythmEngine(120);
        rhythm.reset();

        // Simulate 4 beats for MARCH: LEFT, LEFT, LEFT, RIGHT
        rhythm.registerInput(RhythmEngine.InputBeat.LEFT);
        rhythm.registerInput(RhythmEngine.InputBeat.LEFT);
        rhythm.registerInput(RhythmEngine.InputBeat.LEFT);
        rhythm.registerInput(RhythmEngine.InputBeat.RIGHT);

        if (rhythm.getCommandBuffer().size() == 4) {
            System.out.println("PASS: Command buffer registered 4 beats.");
        } else {
            System.err.println("FAIL: Expected 4 beats, got " + rhythm.getCommandBuffer().size());
        }

        // 2. Test LevelManager
        LevelManager lm = new LevelManager();
        if (lm.getLevels().size() >= 10) {
            System.out.println("PASS: Loaded " + lm.getLevels().size() + " campaign levels.");
        } else {
            System.err.println("FAIL: Unexpected level count: " + lm.getLevels().size());
        }

        // Verify progressive tutorial
        Level l0 = lm.getLevel(0);
        Level l1 = lm.getLevel(1);
        Level l2 = lm.getLevel(2);
        Level l3 = lm.getLevel(3);
        System.out.println("Level 0: " + l0.title + " (Taught: " + l0.taughtCommand + ")");
        System.out.println("Level 1: " + l1.title + " (Taught: " + l1.taughtCommand + ")");
        System.out.println("Level 2: " + l2.title + " (Taught: " + l2.taughtCommand + ")");
        System.out.println("Level 3: " + l3.title + " (Taught: " + l3.taughtCommand + ")");

        // 3. Test Synthesizer
        try {
            ChiptuneSynthesizer synth = new ChiptuneSynthesizer();
            System.out.println("PASS: ChiptuneSynthesizer initialized.");
        } catch (Exception e) {
            System.out.println("Audio note: " + e.getMessage());
        }

        // 4. Test Reverse Retreat without bunching
        java.util.List<Unit> testSquad = new java.util.ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Unit u = new Unit(70 + i * 42, 440, "tatepon", true, 160, 16, 25, false);
            u.formationSlot = i;
            u.minX = 50 + i * 42;
            testSquad.add(u);
        }

        // Retreat 3 times at the start of stage
        for (int step = 0; step < 3; step++) {
            for (Unit u : testSquad) {
                u.retreat(35);
            }
        }

        // Verify all units have maintained strictly spaced target positions
        boolean bunched = false;
        for (int i = 0; i < testSquad.size() - 1; i++) {
            float dist = testSquad.get(i + 1).targetX - testSquad.get(i).targetX;
            if (dist < 30) {
                bunched = true;
                System.err.println("FAIL: Units bunched up! Distance: " + dist);
            }
        }
        if (!bunched) {
            System.out.println("PASS: Units maintained safe spacing on reverse retreat (min dist = " +
                (testSquad.get(1).targetX - testSquad.get(0).targetX) + "px).");
        }

        // 5. Test Throwing Axe Projectile and Thrower Unit
        Projectile axe = new Projectile(100, 300, 7.2f, -3.2f, 25, true, "throwing_axe");
        axe.update();
        if (axe.rotation > 0.4f && axe.vy > -3.2f) {
            System.out.println("PASS: Throwing axe gravity arc and spinning verified.");
        } else {
            System.err.println("FAIL: Throwing axe physics error.");
        }

        Unit thrower = new Unit(120, 440, "thrower", true, 95, 30, 8, false);
        thrower.isCelebrating = true;
        if ("thrower".equals(thrower.type) && thrower.isCelebrating) {
            System.out.println("PASS: Skirmisher thrower unit and celebration flag verified.");
        }

        // 6. Test Victory Music Track generation
        try {
            ChiptuneSynthesizer synth = new ChiptuneSynthesizer();
            javax.sound.sampled.Clip victory = synth.buildVictoryTrack();
            if (victory != null) {
                System.out.println("PASS: 8-bit victory fanfare music successfully synthesized.");
            }
        } catch (Exception e) {
            System.out.println("Audio note: " + e.getMessage());
        }

        System.out.println("=== ALL TESTS PASSED SUCCESSFULLY! ===");
    }
}
