package music;

import java.util.Random;

/**
 * Generates raw PCM audio samples for a single note using the specified waveform.
 * This is the core of the 8-bit sound synthesis — it produces the characteristic
 * square, triangle, sawtooth, and noise waveforms of classic game consoles.
 */
public class WaveformGenerator {
    private final Random noiseRandom = new Random(42);

    /**
     * Generate PCM samples for a single note.
     *
     * @param frequency     note frequency in Hz (0 for silence)
     * @param durationSec   duration in seconds
     * @param sampleRate    audio sample rate (e.g., 44100)
     * @param waveform      type of waveform to generate
     * @param volume        volume from 0.0 to 1.0
     * @return byte array of 8-bit unsigned PCM samples
     */
    public byte[] generate(double frequency, double durationSec, int sampleRate, Waveform waveform, double volume) {
        int sampleCount = (int) (durationSec * sampleRate);
        byte[] samples = new byte[sampleCount];

        if (frequency == 0 || volume == 0) {
            // Silence — fill with mid-point (128 for unsigned 8-bit)
            for (int i = 0; i < sampleCount; i++) {
                samples[i] = (byte) 128;
            }
            return samples;
        }

        for (int i = 0; i < sampleCount; i++) {
            double t = (double) i / sampleRate;
            double sample = 0.0;

            switch (waveform) {
                case SQUARE:
                    sample = squareWave(frequency, t);
                    break;
                case TRIANGLE:
                    sample = triangleWave(frequency, t);
                    break;
                case SAWTOOTH:
                    sample = sawtoothWave(frequency, t);
                    break;
                case NOISE:
                    sample = noiseWave();
                    break;
            }

            // Apply volume and convert to 8-bit unsigned PCM (range 0-255)
            sample *= volume;
            int pcm = (int) ((sample + 1.0) * 127.5);
            samples[i] = (byte) Math.max(0, Math.min(255, pcm));
        }

        return samples;
    }

    /**
     * Square wave: classic 8-bit lead sound. Switches between +1 and -1.
     */
    private double squareWave(double frequency, double t) {
        double phase = (t * frequency) % 1.0;
        return phase < 0.5 ? 1.0 : -1.0;
    }

    /**
     * Triangle wave: softer, more mellow sound. Good for bass lines.
     */
    private double triangleWave(double frequency, double t) {
        double phase = (t * frequency) % 1.0;
        if (phase < 0.25) {
            return 4.0 * phase;
        } else if (phase < 0.75) {
            return 2.0 - 4.0 * phase;
        } else {
            return 4.0 * phase - 4.0;
        }
    }

    /**
     * Sawtooth wave: bright, buzzy sound. Rich in harmonics.
     */
    private double sawtoothWave(double frequency, double t) {
        double phase = (t * frequency) % 1.0;
        return 2.0 * phase - 1.0;
    }

    /**
     * Noise wave: random values for percussion/snare sounds.
     */
    private double noiseWave() {
        return (noiseRandom.nextDouble() * 2.0) - 1.0;
    }
}
