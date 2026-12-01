package game;

import java.util.ArrayList;
import java.util.List;

/**
 * Data representation of a level in Shift-apon.
 */
public class Level {
    public static class EnemySpawn {
        public final String type;
        public final int x;
        public final int hp;
        public final int attack;
        public final int defense;
        public final boolean isBoss;

        public EnemySpawn(String type, int x, int hp, int attack, int defense, boolean isBoss) {
            this.type = type;
            this.x = x;
            this.hp = hp;
            this.attack = attack;
            this.defense = defense;
            this.isBoss = isBoss;
        }
    }

    public final int id;
    public final String title;
    public final String chapter;
    public final String description;
    public final String[] tutorialDialogue;
    public final RhythmEngine.CommandType taughtCommand;
    public final int targetDistance;
    public final int yariponCount;   // Male Spearmen
    public final int tateponCount;   // Shieldbearers
    public final int yumiponCount;   // Blonde Elf Archers
    public final int throwerCount;   // Throwable Weapon Skirmishers
    public final List<EnemySpawn> enemySpawns = new ArrayList<>();
    public final boolean isBoss;
    public final int bpm;
    public final String bgTheme;

    public boolean unlocked = false;
    public int starsEarned = 0; // 0 to 3 stars
    public int highScore = 0;

    public Level(int id, String chapter, String title, String description,
                 String[] tutorialDialogue, RhythmEngine.CommandType taughtCommand,
                 int targetDistance, int yaripon, int tatepon, int yumipon, int thrower,
                 boolean isBoss, int bpm, String bgTheme) {
        this.id = id;
        this.chapter = chapter;
        this.title = title;
        this.description = description;
        this.tutorialDialogue = tutorialDialogue;
        this.taughtCommand = taughtCommand;
        this.targetDistance = targetDistance;
        this.yariponCount = yaripon;
        this.tateponCount = tatepon;
        this.yumiponCount = yumipon;
        this.throwerCount = thrower;
        this.isBoss = isBoss;
        this.bpm = bpm;
        this.bgTheme = bgTheme;
    }

    public Level(int id, String chapter, String title, String description,
                 String[] tutorialDialogue, RhythmEngine.CommandType taughtCommand,
                 int targetDistance, int yaripon, int tatepon, int yumipon,
                 boolean isBoss, int bpm, String bgTheme) {
        this(id, chapter, title, description, tutorialDialogue, taughtCommand,
             targetDistance, yaripon, tatepon, yumipon, (id <= 1 ? 0 : 1), isBoss, bpm, bgTheme);
    }

    public void addEnemy(String type, int x, int hp, int attack, int defense, boolean isBoss) {
        enemySpawns.add(new EnemySpawn(type, x, hp, attack, defense, isBoss));
    }
}
