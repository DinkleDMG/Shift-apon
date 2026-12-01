package music;

/**
 * A pattern is an ordered sequence of notes that forms a musical phrase.
 * Patterns can be looped and combined into tracks.
 */
public class Pattern {
    private final Note[] notes;
    private final String name;

    public Pattern(String name, Note... notes) {
        this.name = name;
        this.notes = notes.clone();
    }

    public Note getNote(int index) {
        if (index < 0 || index >= notes.length) {
            throw new IndexOutOfBoundsException("Note index " + index + " out of range [0, " + notes.length + ")");
        }
        return notes[index];
    }

    public int getLength() {
        return notes.length;
    }

    public String getName() {
        return name;
    }

    /**
     * Calculate the total duration of this pattern in beats.
     */
    public double getTotalBeats() {
        double total = 0;
        for (Note note : notes) {
            total += note.getDurationBeats();
        }
        return total;
    }
}
