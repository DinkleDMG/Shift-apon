package music;

import java.util.ArrayList;
import java.util.List;

/**
 * A Track combines multiple patterns with repeat counts to form a complete musical piece.
 * It controls playback order and looping of patterns.
 */
public class Track {
    static class PatternEntry {
        final Pattern pattern;
        final int repeatCount;

        PatternEntry(Pattern pattern, int repeatCount) {
            this.pattern = pattern;
            this.repeatCount = repeatCount;
        }
    }

    private final List<PatternEntry> entries = new ArrayList<>();
    private final String name;

    public Track(String name) {
        this.name = name;
    }

    /**
     * Add a pattern to the track with a single play.
     */
    public void addPattern(Pattern pattern) {
        entries.add(new PatternEntry(pattern, 1));
    }

    /**
     * Add a pattern to the track with a specific number of repeats.
     */
    public void addPattern(Pattern pattern, int repeatCount) {
        entries.add(new PatternEntry(pattern, repeatCount));
    }

    /**
     * Get the total number of pattern entries in this track.
     */
    public int getEntryCount() {
        return entries.size();
    }

    /**
     * Get a pattern entry by index.
     */
    public PatternEntry getEntry(int index) {
        return entries.get(index);
    }

    public String getName() {
        return name;
    }

    /**
     * Calculate the total number of beats in this track.
     */
    public double getTotalBeats() {
        double total = 0;
        for (PatternEntry entry : entries) {
            total += entry.pattern.getTotalBeats() * entry.repeatCount;
        }
        return total;
    }
}
