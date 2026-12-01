package music;

/**
 * Represents a single musical note with its frequency, duration, and waveform.
 * A null frequency (REST) produces silence for the given duration.
 */
public class Note {
    private static final double REST = 0.0;

    private final double frequency;
    private final double durationBeats;
    private final Waveform waveform;
    private final double volume;

    public Note(double frequency, double durationBeats, Waveform waveform, double volume) {
        this.frequency = frequency;
        this.durationBeats = durationBeats;
        this.waveform = waveform;
        this.volume = Math.max(0.0, Math.min(1.0, volume));
    }

    public static Note rest(double durationBeats) {
        return new Note(REST, durationBeats, Waveform.SQUARE, 0.0);
    }

    public static Note note(double frequency, double durationBeats, Waveform waveform) {
        return new Note(frequency, durationBeats, waveform, 1.0);
    }

    public static Note note(double frequency, double durationBeats, Waveform waveform, double volume) {
        return new Note(frequency, durationBeats, waveform, volume);
    }

    public boolean isRest() {
        return frequency == REST;
    }

    public double getFrequency() {
        return frequency;
    }

    public double getDurationBeats() {
        return durationBeats;
    }

    public Waveform getWaveform() {
        return waveform;
    }

    public double getVolume() {
        return volume;
    }
}
