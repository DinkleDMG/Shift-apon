package music;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The MusicPlayer is the main 8-bit music engine. It plays tracks at a configurable
 * tempo (default 120 BPM) and supports tempo boosts for boss fights and intense moments.
 * 
 * It renders audio to PCM samples and plays them through Java's Sound API.
 */
public class MusicPlayer {
    private static final int SAMPLE_RATE = 44100;
    private static final int DEFAULT_BPM = 120;
    private static final double MAX_VOLUME = 0.7;

    private final WaveformGenerator generator = new WaveformGenerator();
    private final ReentrantLock lock = new ReentrantLock();

    private int bpm = DEFAULT_BPM;
    private double masterVolume = 1.0;
    private Clip currentClip = null;
    private volatile boolean isPlaying = false;

    /**
     * Get the current tempo in beats per minute.
     */
    public int getBpm() {
        return bpm;
    }

    /**
     * Set the tempo. Default is 120 BPM.
     * Typical range: 60-200 BPM for normal music, up to 300+ for boss fights.
     */
    public void setBpm(int bpm) {
        if (bpm < 20 || bpm > 600) {
            throw new IllegalArgumentException("BPM must be between 20 and 600, got " + bpm);
        }
        this.bpm = bpm;
    }

    /**
     * Boost the tempo by a multiplier for boss fights or intense moments.
     * For example, setBossTempo(1.5) at 120 BPM yields 180 BPM.
     * 
     * @param multiplier tempo multiplier (e.g., 1.5 for 50% faster)
     */
    public void setBossTempo(double multiplier) {
        int bossBpm = (int) (DEFAULT_BPM * multiplier);
        setBpm(bossBpm);
    }

    /**
     * Reset tempo back to the default 120 BPM.
     */
    public void resetTempo() {
        this.bpm = DEFAULT_BPM;
    }

    /**
     * Get the master volume (0.0 to 1.0).
     */
    public double getMasterVolume() {
        return masterVolume;
    }

    /**
     * Set the master volume. Range: 0.0 (silent) to 1.0 (full).
     */
    public void setMasterVolume(double volume) {
        this.masterVolume = Math.max(0.0, Math.min(1.0, volume));
    }

    /**
     * Check if music is currently playing.
     */
    public boolean isPlaying() {
        return isPlaying;
    }

    /**
     * Stop the currently playing music.
     */
    public void stop() {
        lock.lock();
        try {
            if (currentClip != null && currentClip.isRunning()) {
                currentClip.stop();
                currentClip.flush();
            }
            isPlaying = false;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Play a track synchronously (blocks until finished).
     */
    public void play(Track track) {
        play(track, false);
    }

    /**
     * Play a track, optionally looping.
     * 
     * @param track  the track to play
     * @param loop   if true, the track will loop continuously until stop() is called
     */
    public void play(Track track, boolean loop) {
        stop();

        byte[] audioData = renderTrack(track);
        playAudioData(audioData, loop);
    }

    /**
     * Render a complete track into raw PCM audio data.
     */
    public byte[] renderTrack(Track track) {
        ByteArrayOutputStream allSamples = new ByteArrayOutputStream();
        double beatDurationSec = 60.0 / bpm;

        for (int entryIdx = 0; entryIdx < track.getEntryCount(); entryIdx++) {
            Track.PatternEntry entry = track.getEntry(entryIdx);
            Pattern pattern = entry.pattern;
            
            for (int repeat = 0; repeat < entry.repeatCount; repeat++) {
                for (int noteIdx = 0; noteIdx < pattern.getLength(); noteIdx++) {
                    Note note = pattern.getNote(noteIdx);
                    double durationSec = note.getDurationBeats() * beatDurationSec;
                    double volume = note.getVolume() * masterVolume * MAX_VOLUME;

                    byte[] noteSamples = generator.generate(
                            note.getFrequency(),
                            durationSec,
                            SAMPLE_RATE,
                            note.getWaveform(),
                            volume
                    );

                    try {
                        allSamples.write(noteSamples);
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to render note", e);
                    }
                }
            }
        }

        return allSamples.toByteArray();
    }

    private void playAudioData(byte[] audioData, boolean loop) {
        lock.lock();
        try {
            // Convert unsigned 8-bit PCM to signed 16-bit PCM for better quality playback
            short[] signed16 = new short[audioData.length];
            for (int i = 0; i < audioData.length; i++) {
                signed16[i] = (short) (((audioData[i] & 0xFF) - 128) * 256);
            }

            // Convert to byte array (little-endian 16-bit)
            byte[] pcm16 = new byte[signed16.length * 2];
            for (int i = 0; i < signed16.length; i++) {
                pcm16[i * 2] = (byte) (signed16[i] & 0xFF);
                pcm16[i * 2 + 1] = (byte) ((signed16[i] >> 8) & 0xFF);
            }

            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            AudioInputStream audioStream = new AudioInputStream(
                    new ByteArrayInputStream(pcm16), format, pcm16.length / 2);

            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.setFramePosition(0);

            if (loop) {
                // Loop by setting loop points
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }

            clip.start();
            currentClip = clip;
            isPlaying = true;

            // Monitor clip completion for non-looping
            if (!loop) {
                new Thread(() -> {
                    while (clip.isRunning()) {
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                    isPlaying = false;
                    clip.flush();
                }).start();
            }
        } catch (LineUnavailableException | IOException e) {
            throw new RuntimeException("Audio error: " + e.getMessage(), e);
        } finally {
            lock.unlock();
        }
    }
}
