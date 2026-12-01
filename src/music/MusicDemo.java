package music;

/**
 * Demo class that creates and plays 8-bit style music at 120 BPM,
 * then demonstrates a boss fight tempo boost.
 * 
 * Run this class to hear the music engine in action.
 */
public class MusicDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== 8-Bit Music Engine Demo ===");
        System.out.println();

        MusicPlayer player = new MusicPlayer();
        System.out.println("Default tempo: " + player.getBpm() + " BPM");

        // --- Build a simple overworld-style track ---
        Track overworld = buildOverworldTrack();
        System.out.println("Playing overworld theme at " + player.getBpm() + " BPM...");
        player.play(overworld, true);

        // Let it play for a few seconds
        Thread.sleep(4000);

        // --- Boss fight: increase tempo ---
        System.out.println();
        System.out.println(">>> BOSS FIGHT! Increasing tempo...");
        player.setBossTempo(1.5);
        System.out.println("Boss tempo: " + player.getBpm() + " BPM");

        Track bossTheme = buildBossTrack();
        System.out.println("Playing boss theme at " + player.getBpm() + " BPM...");
        player.play(bossTheme, true);

        Thread.sleep(4000);

        // --- Return to normal ---
        System.out.println();
        System.out.println("Boss defeated! Returning to normal tempo...");
        player.resetTempo();
        System.out.println("Tempo: " + player.getBpm() + " BPM");

        System.out.println("Playing overworld theme again at " + player.getBpm() + " BPM...");
        player.play(overworld, true);

        Thread.sleep(4000);

        // --- Custom tempo demo ---
        System.out.println();
        System.out.println("Setting custom tempo to 180 BPM...");
        player.setBpm(180);
        System.out.println("Tempo: " + player.getBpm() + " BPM");

        player.play(overworld, true);
        Thread.sleep(3000);

        // --- Stop ---
        player.stop();
        System.out.println();
        System.out.println("Music stopped. Demo complete!");
    }

    /**
     * Build a cheerful overworld-style 8-bit track.
     * Uses square wave for melody, triangle for bass.
     */
    private static Track buildOverworldTrack() {
        Track track = new Track("Overworld Theme");

        // Melody pattern — cheerful C major progression
        Pattern melody = new Pattern("Melody",
                Note.note(NoteFrequencies.E4, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.E5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.C5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.D5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.E5, 1.0, Waveform.SQUARE),
                Note.rest(0.5),
                Note.note(NoteFrequencies.D5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.C5, 1.0, Waveform.SQUARE),

                Note.note(NoteFrequencies.D5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.E5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.F5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.G5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.A5, 1.0, Waveform.SQUARE),
                Note.rest(0.5),
                Note.note(NoteFrequencies.G5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.F5, 1.0, Waveform.SQUARE)
        );

        // Bass pattern — simple root notes
        Pattern bass = new Pattern("Bass",
                Note.note(NoteFrequencies.C3, 2.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.G3, 2.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.A3, 2.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.E3, 2.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.F3, 2.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.C3, 2.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.D3, 2.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.E3, 2.0, Waveform.TRIANGLE)
        );

        // Percussion — noise-based kick and snare
        Pattern percussion = new Pattern("Percussion",
                Note.note(150.0, 0.25, Waveform.NOISE, 0.4),  // kick
                Note.rest(0.25),
                Note.note(800.0, 0.15, Waveform.NOISE, 0.3),  // snare
                Note.rest(0.6),
                Note.note(150.0, 0.25, Waveform.NOISE, 0.4),  // kick
                Note.rest(0.25),
                Note.rest(0.25),
                Note.note(800.0, 0.15, Waveform.NOISE, 0.3),  // snare
                Note.rest(0.6)
        );

        // Combine into a single track by interleaving
        // For simplicity, we'll just add the melody pattern with repeats
        track.addPattern(melody, 2);
        track.addPattern(bass, 2);
        track.addPattern(percussion, 2);

        return track;
    }

    /**
     * Build an intense boss fight track with faster notes and dramatic intervals.
     */
    private static Track buildBossTrack() {
        Track track = new Track("Boss Theme");

        // Aggressive melody with dramatic jumps
        Pattern melody = new Pattern("Boss Melody",
                Note.note(NoteFrequencies.E5, 0.25, Waveform.SQUARE),
                Note.note(NoteFrequencies.E5, 0.25, Waveform.SQUARE),
                Note.note(NoteFrequencies.E5, 0.25, Waveform.SQUARE),
                Note.note(NoteFrequencies.E5, 0.25, Waveform.SQUARE),
                Note.note(NoteFrequencies.B4, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.D5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.E5, 1.0, Waveform.SQUARE),

                Note.note(NoteFrequencies.C5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.D5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.E5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.D5, 0.5, Waveform.SQUARE),
                Note.note(NoteFrequencies.C5, 1.0, Waveform.SQUARE),
                Note.rest(0.5),
                Note.note(NoteFrequencies.B4, 0.5, Waveform.SQUARE),
                Note.rest(0.5)
        );

        // Heavy bass
        Pattern bass = new Pattern("Boss Bass",
                Note.note(NoteFrequencies.E3, 1.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.E3, 1.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.E3, 1.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.E3, 1.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.B2, 1.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.B2, 1.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.C3, 1.0, Waveform.TRIANGLE),
                Note.note(NoteFrequencies.C3, 1.0, Waveform.TRIANGLE)
        );

        // Intense percussion
        Pattern percussion = new Pattern("Boss Percussion",
                Note.note(150.0, 0.15, Waveform.NOISE, 0.5),
                Note.rest(0.1),
                Note.note(800.0, 0.1, Waveform.NOISE, 0.4),
                Note.rest(0.15),
                Note.note(150.0, 0.15, Waveform.NOISE, 0.5),
                Note.rest(0.1),
                Note.note(800.0, 0.1, Waveform.NOISE, 0.4),
                Note.rest(0.15)
        );

        track.addPattern(melody, 2);
        track.addPattern(bass, 2);
        track.addPattern(percussion, 2);

        return track;
    }
}
