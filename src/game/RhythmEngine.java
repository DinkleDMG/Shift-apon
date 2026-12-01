package game;

import java.util.ArrayList;
import java.util.List;

/**
 * High-precision rhythm clock and Patapon command interpreter.
 * Operates on 4/4 meter. Each cycle consists of:
 * 1) Input Measure (4 beats): Commander inputs 4 drum beats using Left/Right Shift.
 * 2) Execution / Response Measure (4 beats): Shift-apons chant back and execute the command!
 */
public class RhythmEngine {
    public enum InputBeat {
        NONE, LEFT, RIGHT, BOTH
    }

    public enum TimingRating {
        PERFECT, GOOD, OFF_BEAT, NONE
    }

    public enum CommandType {
        NONE("...", "..."),
        MARCH("SHIFT SHIFT SHIFT APON!", "Marching Forward!"),
        ATTACK("APON APON SHIFT APON!", "All-Out Attack!"),
        DEFEND("SHIFT APON SHIFT APON!", "Shield Wall Raised!"),
        RETREAT("APON SHIFT APON SHIFT!", "Tactical Leap Back!"),
        CHARGE("APON APON SHIFT SHIFT!", "Focusing Celestial Power!");

        public final String chant;
        public final String description;

        CommandType(String chant, String description) {
            this.chant = chant;
            this.description = description;
        }
    }

    private int bpm = 120;
    private long beatIntervalNanos;
    private long lastBeatTimeNanos = 0;
    private long engineStartTimeNanos = 0;

    private int totalBeats = 0;
    private int beatInMeasure = 0; // 0, 1, 2, 3
    private boolean isPlayerTurn = true; // true = input measure, false = chant/response measure

    // Active 4-beat command buffer
    private final List<InputBeat> commandBuffer = new ArrayList<>();
    private final List<TimingRating> timingBuffer = new ArrayList<>();
    private int commandBeatIndex = 0;

    // Current executed command during response measure
    private CommandType lastExecutedCommand = CommandType.NONE;
    private int executionBeat = -1; // 0..3 during execution

    // Combo and Fever
    private int combo = 0;
    private int maxCombo = 0;
    private boolean feverMode = false;
    private float feverMeter = 0.0f; // 0.0 to 100.0

    // Visual feedback
    private float beatPulse = 0.0f;
    private TimingRating lastRating = TimingRating.NONE;
    private int ratingDisplayTimer = 0;

    public RhythmEngine(int bpm) {
        setBpm(bpm);
        reset();
    }

    public void setBpm(int newBpm) {
        this.bpm = Math.max(60, Math.min(240, newBpm));
        this.beatIntervalNanos = (long) (60.0 / this.bpm * 1_000_000_000L);
    }

    public int getBpm() {
        return bpm;
    }

    public void reset() {
        totalBeats = 0;
        beatInMeasure = 0;
        isPlayerTurn = true;
        commandBuffer.clear();
        timingBuffer.clear();
        commandBeatIndex = 0;
        lastExecutedCommand = CommandType.NONE;
        executionBeat = -1;
        combo = 0;
        maxCombo = 0;
        feverMode = false;
        feverMeter = 0.0f;
        beatPulse = 0.0f;
        lastRating = TimingRating.NONE;
        ratingDisplayTimer = 0;
        engineStartTimeNanos = System.nanoTime();
        lastBeatTimeNanos = engineStartTimeNanos;
    }

    /**
     * Update called each frame (60 FPS).
     * Returns true if a new beat occurred this frame.
     */
    public boolean update() {
        long now = System.nanoTime();
        boolean newBeat = false;

        if (now - lastBeatTimeNanos >= beatIntervalNanos) {
            lastBeatTimeNanos += beatIntervalNanos;
            // Catch up if falling behind
            if (now - lastBeatTimeNanos > beatIntervalNanos) {
                lastBeatTimeNanos = now;
            }

            totalBeats++;
            beatInMeasure = totalBeats % 4;
            beatPulse = 1.0f;
            newBeat = true;

            // Handle transition at measure boundary (beat 0)
            if (beatInMeasure == 0) {
                if (isPlayerTurn) {
                    // Evaluate the input measure that just finished
                    CommandType matched = evaluateCommand();
                    if (matched != CommandType.NONE) {
                        lastExecutedCommand = matched;
                        isPlayerTurn = false; // Transition to response/execution measure
                        executionBeat = 0;
                        combo++;
                        maxCombo = Math.max(maxCombo, combo);
                        feverMeter = Math.min(100.0f, feverMeter + 35.0f);
                        if (feverMeter >= 90.0f || combo >= 3) {
                            feverMode = true;
                        }
                    } else {
                        // Failed command or empty
                        if (!commandBuffer.isEmpty()) {
                            // Mistakes break combo slightly
                            if (feverMode) {
                                feverMeter = 60.0f; // soft drop
                                feverMode = false;
                            } else {
                                combo = 0;
                                feverMeter = Math.max(0.0f, feverMeter - 25.0f);
                            }
                        }
                        lastExecutedCommand = CommandType.NONE;
                        isPlayerTurn = true; // Retry input
                    }
                    commandBuffer.clear();
                    timingBuffer.clear();
                    commandBeatIndex = 0;
                } else {
                    // Response measure completed, now player's turn to input!
                    isPlayerTurn = true;
                    lastExecutedCommand = CommandType.NONE;
                    executionBeat = -1;
                    commandBuffer.clear();
                    timingBuffer.clear();
                    commandBeatIndex = 0;
                }
            } else if (!isPlayerTurn) {
                executionBeat = beatInMeasure;
            }
        }

        // Decay pulse
        beatPulse = Math.max(0.0f, beatPulse * 0.88f);
        if (ratingDisplayTimer > 0) {
            ratingDisplayTimer--;
        }

        return newBeat;
    }

    /**
     * Records a Shift key input and scores its timing accuracy against the beat.
     */
    public TimingRating registerInput(InputBeat input) {
        long now = System.nanoTime();
        long diffNanos = Math.abs(now - lastBeatTimeNanos);
        // Also check distance to next upcoming beat
        long nextBeatTimeNanos = lastBeatTimeNanos + beatIntervalNanos;
        long diffNextNanos = Math.abs(now - nextBeatTimeNanos);
        long minDiffNanos = Math.min(diffNanos, diffNextNanos);
        double diffMillis = minDiffNanos / 1_000_000.0;

        TimingRating rating;
        if (diffMillis <= 90.0) {
            rating = TimingRating.PERFECT;
        } else if (diffMillis <= 180.0) {
            rating = TimingRating.GOOD;
        } else {
            rating = TimingRating.OFF_BEAT;
        }

        lastRating = rating;
        ratingDisplayTimer = 35;

        // Add to command buffer if currently accepting input
        if (isPlayerTurn && commandBeatIndex < 4) {
            commandBuffer.add(input);
            timingBuffer.add(rating);
            commandBeatIndex++;
        }

        return rating;
    }

    private CommandType evaluateCommand() {
        if (commandBuffer.size() != 4) {
            return CommandType.NONE;
        }

        InputBeat b0 = commandBuffer.get(0);
        InputBeat b1 = commandBuffer.get(1);
        InputBeat b2 = commandBuffer.get(2);
        InputBeat b3 = commandBuffer.get(3);

        // March: LEFT, LEFT, LEFT, RIGHT
        if (b0 == InputBeat.LEFT && b1 == InputBeat.LEFT && b2 == InputBeat.LEFT && b3 == InputBeat.RIGHT) {
            return CommandType.MARCH;
        }

        // Attack: RIGHT, RIGHT, LEFT, RIGHT
        if (b0 == InputBeat.RIGHT && b1 == InputBeat.RIGHT && b2 == InputBeat.LEFT && b3 == InputBeat.RIGHT) {
            return CommandType.ATTACK;
        }

        // Defend: LEFT, RIGHT, LEFT, RIGHT
        if (b0 == InputBeat.LEFT && b1 == InputBeat.RIGHT && b2 == InputBeat.LEFT && b3 == InputBeat.RIGHT) {
            return CommandType.DEFEND;
        }

        // Retreat: RIGHT, LEFT, RIGHT, LEFT
        if (b0 == InputBeat.RIGHT && b1 == InputBeat.LEFT && b2 == InputBeat.RIGHT && b3 == InputBeat.LEFT) {
            return CommandType.RETREAT;
        }

        // Charge: RIGHT, RIGHT, LEFT, LEFT
        if (b0 == InputBeat.RIGHT && b1 == InputBeat.RIGHT && b2 == InputBeat.LEFT && b3 == InputBeat.LEFT) {
            return CommandType.CHARGE;
        }

        return CommandType.NONE;
    }

    public float getBeatProgress() {
        long now = System.nanoTime();
        long elapsed = now - lastBeatTimeNanos;
        return Math.max(0.0f, Math.min(1.0f, (float) elapsed / beatIntervalNanos));
    }

    public int getBeatInMeasure() {
        return beatInMeasure;
    }

    public boolean isPlayerTurn() {
        return isPlayerTurn;
    }

    public List<InputBeat> getCommandBuffer() {
        return commandBuffer;
    }

    public CommandType getLastExecutedCommand() {
        return lastExecutedCommand;
    }

    public int getExecutionBeat() {
        return executionBeat;
    }

    public int getCombo() {
        return combo;
    }

    public int getMaxCombo() {
        return maxCombo;
    }

    public boolean isFeverMode() {
        return feverMode;
    }

    public float getFeverMeter() {
        return feverMeter;
    }

    public float getBeatPulse() {
        return beatPulse;
    }

    public TimingRating getLastRating() {
        return ratingDisplayTimer > 0 ? lastRating : TimingRating.NONE;
    }
}
