package game;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages all campaign levels, progressive unlocking, and star ratings in Shift-apon.
 */
public class LevelManager {
    private final List<Level> levels = new ArrayList<>();
    private int selectedIndex = 0;

    public LevelManager() {
        initLevels();
    }

    private void initLevels() {
        // --- LEVEL 0: TUTORIAL 1 (Movement) ---
        Level lvl0 = new Level(
            0, "TUTORIAL 1", "The Sacred March",
            "Learn the sacred rhythm of movement to begin your ascent.",
            new String[]{
                "Welcome, Commander of the Shift-apons!",
                "Mount Celeste's ancient spirits have awakened.",
                "Listen to the 120 BPM drumbeat and watch the glowing Diamond Beat Meter.",
                "Press [LEFT SHIFT] 3 times, then [RIGHT SHIFT] on beat 4:",
                ">> SHIFT SHIFT SHIFT APON! <<",
                "March across the snowy ridge to reach the Waystone Shrine!"
            },
            RhythmEngine.CommandType.MARCH,
            750, 3, 0, 0, false, 120, "SNOW_MOUNTAIN"
        );
        lvl0.unlocked = true; // First level unlocked by default
        lvl0.addEnemy("bramble", 450, 60, 0, 0, false);
        levels.add(lvl0);

        // --- LEVEL 1: TUTORIAL 2 (Attack) ---
        Level lvl1 = new Level(
            1, "TUTORIAL 2", "Spear & Strike",
            "Learn to command your warriors into battle with precision attacks.",
            new String[]{
                "Superb marching! Now learn the way of the spear.",
                "Shadow Imps and thorn walls block the mountain pass ahead.",
                "First March close to the enemy, then strike with:",
                ">> APON APON SHIFT APON! <<",
                "([RIGHT SHIFT] [RIGHT SHIFT] [LEFT SHIFT] [RIGHT SHIFT])",
                "Slay the beasts to clear your ascent!"
            },
            RhythmEngine.CommandType.ATTACK,
            900, 3, 0, 1, false, 120, "SNOW_MOUNTAIN"
        );
        lvl1.addEnemy("shadow_imp", 420, 80, 18, 4, false);
        lvl1.addEnemy("shadow_imp", 580, 90, 18, 4, false);
        lvl1.addEnemy("shadow_imp", 740, 110, 22, 6, false);
        levels.add(lvl1);

        // --- LEVEL 2: TUTORIAL 3 (Defense) ---
        Level lvl2 = new Level(
            2, "TUTORIAL 3", "The Runic Bulwark",
            "Master the shield guard to absorb telegraphed heavy blows.",
            new String[]{
                "Attacking is powerful, but enemies strike back hard!",
                "The Stone Thrower will telegraph a boulder toss (watch its flashing red aura!).",
                "Raise your celestial shields on beat with:",
                ">> SHIFT APON SHIFT APON! <<",
                "([LEFT SHIFT] [RIGHT SHIFT] [LEFT SHIFT] [RIGHT SHIFT])",
                "Defending absorbs 80% damage and negates knockback!"
            },
            RhythmEngine.CommandType.DEFEND,
            950, 2, 2, 0, false, 120, "TWILIGHT_RIDGE"
        );
        lvl2.addEnemy("shadow_imp", 420, 90, 20, 5, false);
        lvl2.addEnemy("stone_thrower", 680, 260, 38, 12, false);
        levels.add(lvl2);

        // --- LEVEL 3: TUTORIAL 4 (Fever & Retreat) ---
        Level lvl3 = new Level(
            3, "TUTORIAL 4", "Celestial Fever & Evasion",
            "Unleash your tribe's true power and master tactical retreats.",
            new String[]{
                "Keep a consistent rhythm to build your FEVER METER!",
                "At 3+ combo, FEVER ignites: double damage and blazing spirit auras!",
                "When the Spiky Behemoth readies an unavoidable ground quake,",
                "Leap backward safely with RETREAT:",
                ">> APON SHIFT APON SHIFT! <<",
                "([RIGHT SHIFT] [LEFT SHIFT] [RIGHT SHIFT] [LEFT SHIFT])"
            },
            RhythmEngine.CommandType.RETREAT,
            1000, 3, 2, 1, false, 120, "TWILIGHT_RIDGE"
        );
        lvl3.addEnemy("shadow_imp", 450, 100, 22, 6, false);
        lvl3.addEnemy("spiky_behemoth", 750, 350, 42, 14, false);
        levels.add(lvl3);

        // --- LEVEL 4: TRIAL BOSS (First Boss) ---
        Level lvl4 = new Level(
            4, "TRIAL BOSS", "The Granite Guardian",
            "Put all your training together against the mountain's ancient watcher! Fast 138 BPM!",
            new String[]{
                "The trial culminates here! The Granite Guardian awakes!",
                "The tempo quickens to 138 BPM - feel the heightened heartbeat!",
                "March close, shield against its stone fists, and unleash FEVER strikes!",
                "Prove your worthiness to ascend Mount Celeste!"
            },
            null,
            1100, 3, 2, 2, true, 138, "TWILIGHT_RIDGE"
        );
        lvl4.addEnemy("shadow_imp", 400, 80, 20, 5, false);
        lvl4.addEnemy("boss_golem", 800, 750, 48, 18, true);
        levels.add(lvl4);

        // --- LEVEL 5: CHAPTER 1 ---
        Level lvl5 = new Level(
            5, "CHAPTER 1", "Crystal Caverns",
            "Gleaming crystalline caves echo with strange, rhythmic chimes.",
            null, null,
            1150, 3, 2, 2, false, 120, "CRYSTAL_CAVE"
        );
        lvl5.addEnemy("crystal_crawler", 420, 120, 24, 15, false);
        lvl5.addEnemy("crystal_crawler", 650, 140, 26, 16, false);
        lvl5.addEnemy("shadow_imp", 850, 130, 28, 8, false);
        levels.add(lvl5);

        // --- LEVEL 6: CHAPTER 2 ---
        Level lvl6 = new Level(
            6, "CHAPTER 2", "Windy Crest",
            "Howling mountain winds and swooping Frost Bats challenge your formation.",
            null, null,
            1200, 3, 2, 3, false, 120, "SNOW_MOUNTAIN"
        );
        lvl6.addEnemy("frost_bat", 400, 90, 25, 4, false);
        lvl6.addEnemy("frost_bat", 600, 100, 28, 5, false);
        lvl6.addEnemy("stone_thrower", 850, 280, 38, 14, false);
        levels.add(lvl6);

        // --- LEVEL 7: CHAPTER 3 ---
        Level lvl7 = new Level(
            7, "CHAPTER 3", "The Shadow Bastion",
            "Infiltrate the enemy fortress guarded by armored brute warriors.",
            null, null,
            1300, 4, 3, 2, false, 120, "TWILIGHT_RIDGE"
        );
        lvl7.addEnemy("bramble", 400, 150, 0, 5, false);
        lvl7.addEnemy("shadow_brute", 620, 220, 35, 18, false);
        lvl7.addEnemy("shadow_imp", 850, 140, 28, 8, false);
        lvl7.addEnemy("shadow_brute", 1050, 260, 40, 20, false);
        levels.add(lvl7);

        // --- LEVEL 8: BOSS 2 ---
        Level lvl8 = new Level(
            8, "BOSS FIGHT", "Frostfire Chimera",
            "Dual-headed terror of the icy crags! High speed 144 BPM!",
            new String[]{
                ">> WARNING: BOSS APPROACHING! <<",
                "Tempo surging to 144 BPM!",
                "Left head breathes Frost (DEFEND to endure!),",
                "Right head hurls Meteors (RETREAT to dodge!)"
            },
            null,
            1250, 4, 3, 3, true, 144, "TWILIGHT_RIDGE"
        );
        lvl8.addEnemy("boss_chimera", 850, 1100, 55, 22, true);
        levels.add(lvl8);

        // --- LEVEL 9: CHAPTER 4 ---
        Level lvl9 = new Level(
            9, "CHAPTER 4", "Celestial Summit",
            "Floating crystalline ruins beneath a sea of starry nebulae.",
            null, null,
            1400, 4, 3, 3, false, 120, "CELESTIAL_SUMMIT"
        );
        lvl9.addEnemy("shadow_brute", 450, 240, 38, 18, false);
        lvl9.addEnemy("crystal_crawler", 750, 200, 34, 20, false);
        lvl9.addEnemy("stone_thrower", 1000, 320, 44, 16, false);
        levels.add(lvl9);

        // --- LEVEL 10: FINAL BOSS ---
        Level lvl10 = new Level(
            10, "FINAL CLIMAX", "The Cosmic Titan",
            "The ancient primordial guardian of the summit! Blazing 150 BPM!",
            new String[]{
                ">> FINAL SHOWDOWN: THE COSMIC TITAN <<",
                "Tempo unleashed to 150 BPM!",
                "Channel every drum rhythm you have learned!",
                "Achieve perpetual FEVER and claim the summit of Mount Celeste!"
            },
            null,
            1350, 4, 4, 4, true, 150, "CELESTIAL_SUMMIT"
        );
        lvl10.addEnemy("boss_titan", 950, 1800, 65, 28, true);
        levels.add(lvl10);
    }

    public List<Level> getLevels() {
        return levels;
    }

    public Level getLevel(int index) {
        if (index >= 0 && index < levels.size()) {
            return levels.get(index);
        }
        return levels.get(0);
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index) {
        this.selectedIndex = Math.max(0, Math.min(levels.size(), index));
    }

    /**
     * Cycles to the next level index using ONLY Left Shift.
     * Includes an index for "Back to Menu" at index = levels.size().
     */
    public void cycleNext() {
        selectedIndex = (selectedIndex + 1) % (levels.size() + 1);
    }

    public void cyclePrev() {
        selectedIndex = (selectedIndex - 1 + (levels.size() + 1)) % (levels.size() + 1);
    }

    public boolean isBackSelected() {
        return selectedIndex == levels.size();
    }

    public Level getSelectedLevel() {
        if (selectedIndex >= 0 && selectedIndex < levels.size()) {
            return levels.get(selectedIndex);
        }
        return null;
    }

    public void unlockNextLevel(int currentLevelId, int stars, int score) {
        if (currentLevelId >= 0 && currentLevelId < levels.size()) {
            Level cur = levels.get(currentLevelId);
            cur.starsEarned = Math.max(cur.starsEarned, stars);
            cur.highScore = Math.max(cur.highScore, score);
        }
        if (currentLevelId + 1 < levels.size()) {
            levels.get(currentLevelId + 1).unlocked = true;
        }
    }
}
