package music;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

/**
 * 8-Bit Chiptune Synthesizer that procedurally creates multi-channel chiptune music
 * and instant sound effects for Shift-apon.
 * Supports exact BPM tempos (120 BPM for normal gameplay/menu, 144 BPM for boss battles).
 */
public class ChiptuneSynthesizer {
    public static final int SAMPLE_RATE = 44100;
    private static final Random random = new Random(1337);

    // Cached SFX clips for zero-latency instant playback
    private Clip sfxShiftDrum;
    private Clip sfxAponDrum;
    private Clip sfxChakaDrum;
    private Clip sfxHit;
    private Clip sfxBlock;
    private Clip sfxFever;
    private Clip sfxMenuTick;
    private Clip sfxMenuConfirm;
    private Clip sfxMarchChant;
    private Clip sfxAttackChant;
    private Clip sfxDefendChant;
    private Clip sfxRetreatChant;

    private float sfxVolume = 0.85f;

    public ChiptuneSynthesizer() {
        initSFX();
    }

    private void initSFX() {
        try {
            sfxShiftDrum = createClip(generateDrumSound(260.0, 140.0, 0.10, true, 0.9));
            sfxAponDrum = createClip(generateDrumSound(170.0, 45.0, 0.14, false, 1.0));
            sfxChakaDrum = createClip(generateChakaSound());
            sfxHit = createClip(generateHitSound());
            sfxBlock = createClip(generateBlockSound());
            sfxFever = createClip(generateFeverJingle());
            sfxMenuTick = createClip(generateMenuTick());
            sfxMenuConfirm = createClip(generateMenuConfirm());

            // Shift-apon vocal chant responses
            sfxMarchChant = createClip(generateChantSequence(new double[]{523.25, 523.25, 523.25, 392.00})); // C5, C5, C5, G4
            sfxAttackChant = createClip(generateChantSequence(new double[]{392.00, 392.00, 523.25, 392.00})); // G4, G4, C5, G4
            sfxDefendChant = createClip(generateChantSequence(new double[]{523.25, 392.00, 523.25, 392.00})); // C5, G4, C5, G4
            sfxRetreatChant = createClip(generateChantSequence(new double[]{392.00, 523.25, 392.00, 523.25})); // G4, C5, G4, C5
        } catch (Exception e) {
            // Audio line unavailable in silent environments
        }
    }

    public void playShiftDrum() {
        playInstantClip(sfxShiftDrum);
    }

    public void playAponDrum() {
        playInstantClip(sfxAponDrum);
    }

    public void playChakaDrum() {
        playInstantClip(sfxChakaDrum);
    }

    public void playHit() {
        playInstantClip(sfxHit);
    }

    public void playBlock() {
        playInstantClip(sfxBlock);
    }

    public void playFever() {
        playInstantClip(sfxFever);
    }

    public void playMenuTick() {
        playInstantClip(sfxMenuTick);
    }

    public void playMenuConfirm() {
        playInstantClip(sfxMenuConfirm);
    }

    public void playChant(String command) {
        if ("advance".equals(command) || "march".equals(command)) {
            playInstantClip(sfxMarchChant);
        } else if ("attack".equals(command)) {
            playInstantClip(sfxAttackChant);
        } else if ("defend".equals(command)) {
            playInstantClip(sfxDefendChant);
        } else if ("retreat".equals(command)) {
            playInstantClip(sfxRetreatChant);
        }
    }

    private void playInstantClip(Clip clip) {
        if (clip == null) return;
        try {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception ignored) {}
    }

    /**
     * Synthesize 4-note Shift-apon vocal response chant in cute retro pulse waves.
     */
    private byte[] generateChantSequence(double[] freqs) {
        double noteDuration = 0.18;
        double gapDuration = 0.07;
        int totalSamples = (int) (4 * (noteDuration + gapDuration) * SAMPLE_RATE);
        byte[] buffer = new byte[totalSamples * 2];

        int sampleIdx = 0;
        for (double freq : freqs) {
            int noteSamples = (int) (noteDuration * SAMPLE_RATE);
            for (int i = 0; i < noteSamples; i++) {
                double t = (double) i / SAMPLE_RATE;
                // Vibrato & cute voice envelope
                double vibrato = Math.sin(2 * Math.PI * 12 * t) * 8.0;
                double phase = (t * (freq + vibrato)) % 1.0;
                double wave = phase < 0.35 ? 0.75 : -0.75; // 35% pulse for nasal vocal character
                double env = (1.0 - Math.pow(t / noteDuration, 2.5)) * 0.7;
                // Slight formant harmonic
                double formantPhase = (t * (freq * 2.0)) % 1.0;
                wave += (formantPhase < 0.5 ? 0.25 : -0.25);

                short sample = (short) (wave * env * 24000);
                buffer[sampleIdx * 2] = (byte) (sample & 0xFF);
                buffer[sampleIdx * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
                sampleIdx++;
            }
            int gapSamples = (int) (gapDuration * SAMPLE_RATE);
            for (int i = 0; i < gapSamples; i++) {
                buffer[sampleIdx * 2] = 0;
                buffer[sampleIdx * 2 + 1] = 0;
                sampleIdx++;
            }
        }
        return buffer;
    }

    /**
     * Punchy drum sound (Kick or Snare) with pitch decay and envelope.
     */
    private byte[] generateDrumSound(double startFreq, double endFreq, double durationSec, boolean hasNoise, double volume) {
        int samples = (int) (durationSec * SAMPLE_RATE);
        byte[] buffer = new byte[samples * 2];

        for (int i = 0; i < samples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double progress = t / durationSec;
            // Exponential frequency drop
            double currentFreq = startFreq * Math.pow(endFreq / startFreq, progress);
            double phase = 2 * Math.PI * currentFreq * t;
            double wave = Math.sin(phase);

            // Add punchy noise component for snare/crispness
            if (hasNoise) {
                double noiseEnv = Math.exp(-progress * 25);
                wave = wave * 0.45 + (random.nextDouble() * 2 - 1) * 0.55 * noiseEnv;
            }

            // Amplitude envelope: quick attack, smooth decay
            double env = Math.exp(-progress * 14) * volume;
            short val = (short) Math.max(-32767, Math.min(32767, wave * env * 32000));

            buffer[i * 2] = (byte) (val & 0xFF);
            buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return buffer;
    }

    /**
     * Metallic Chaka drum / dual shield chime.
     */
    private byte[] generateChakaSound() {
        double duration = 0.12;
        int samples = (int) (duration * SAMPLE_RATE);
        byte[] buffer = new byte[samples * 2];

        for (int i = 0; i < samples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double progress = t / duration;
            // Dual high square waves for metallic ring
            double wave1 = ((t * 880) % 1.0 < 0.5) ? 1.0 : -1.0;
            double wave2 = ((t * 1320) % 1.0 < 0.5) ? 1.0 : -1.0;
            double noise = (random.nextDouble() * 2 - 1);
            double mixed = wave1 * 0.35 + wave2 * 0.35 + noise * 0.3;

            double env = Math.exp(-progress * 18);
            short val = (short) (mixed * env * 26000);
            buffer[i * 2] = (byte) (val & 0xFF);
            buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return buffer;
    }

    private byte[] generateHitSound() {
        double duration = 0.09;
        int samples = (int) (duration * SAMPLE_RATE);
        byte[] buffer = new byte[samples * 2];

        for (int i = 0; i < samples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double progress = t / duration;
            double freq = 220 * Math.exp(-progress * 20);
            double tone = ((t * freq) % 1.0 < 0.5 ? 1.0 : -1.0) * 0.4;
            double noise = (random.nextDouble() * 2 - 1) * 0.6;
            double env = Math.exp(-progress * 22);
            short val = (short) ((tone + noise) * env * 28000);
            buffer[i * 2] = (byte) (val & 0xFF);
            buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return buffer;
    }

    private byte[] generateBlockSound() {
        double duration = 0.11;
        int samples = (int) (duration * SAMPLE_RATE);
        byte[] buffer = new byte[samples * 2];

        for (int i = 0; i < samples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double progress = t / duration;
            double wave = Math.sin(2 * Math.PI * 740 * t) * 0.6 + Math.sin(2 * Math.PI * 1480 * t) * 0.4;
            double env = Math.exp(-progress * 15);
            short val = (short) (wave * env * 24000);
            buffer[i * 2] = (byte) (val & 0xFF);
            buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return buffer;
    }

    private byte[] generateFeverJingle() {
        double[] notes = {261.63, 329.63, 392.00, 523.25, 659.25, 783.99, 1046.50};
        double noteDur = 0.055;
        int totalSamples = (int) (notes.length * noteDur * SAMPLE_RATE);
        byte[] buffer = new byte[totalSamples * 2];

        int idx = 0;
        for (double note : notes) {
            int nSamples = (int) (noteDur * SAMPLE_RATE);
            for (int i = 0; i < nSamples; i++) {
                double t = (double) i / SAMPLE_RATE;
                double wave = ((t * note) % 1.0 < 0.5 ? 1.0 : -1.0);
                double env = (1.0 - (t / noteDur)) * 0.7;
                short val = (short) (wave * env * 22000);
                buffer[idx * 2] = (byte) (val & 0xFF);
                buffer[idx * 2 + 1] = (byte) ((val >> 8) & 0xFF);
                idx++;
            }
        }
        return buffer;
    }

    private byte[] generateMenuTick() {
        double duration = 0.04;
        int samples = (int) (duration * SAMPLE_RATE);
        byte[] buffer = new byte[samples * 2];

        for (int i = 0; i < samples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double wave = Math.sin(2 * Math.PI * 880 * t);
            double env = Math.exp(-t / 0.015);
            short val = (short) (wave * env * 18000);
            buffer[i * 2] = (byte) (val & 0xFF);
            buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return buffer;
    }

    private byte[] generateMenuConfirm() {
        double duration = 0.12;
        int samples = (int) (duration * SAMPLE_RATE);
        byte[] buffer = new byte[samples * 2];

        for (int i = 0; i < samples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double freq = t < 0.06 ? 587.33 : 880.00; // D5 to A5
            double wave = ((t * freq) % 1.0 < 0.5 ? 1.0 : -1.0);
            double env = Math.exp(- (t % 0.06) * 20);
            short val = (short) (wave * env * 20000);
            buffer[i * 2] = (byte) (val & 0xFF);
            buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return buffer;
    }

    public Clip createClip(byte[] pcmData) throws LineUnavailableException, IOException {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        AudioInputStream ais = new AudioInputStream(
                new ByteArrayInputStream(pcmData), format, pcmData.length / 2);
        Clip clip = AudioSystem.getClip();
        clip.open(ais);
        return clip;
    }

    // ---------------------------------------------------------------------------------
    // Multi-Channel 8-Bit Music Generation
    // ---------------------------------------------------------------------------------

    /**
     * Synthesizes the Overworld / March Theme at 120 BPM.
     * Features: Catchy Celeste-meets-Patapon lead pulse melody, bouncing triangle bassline,
     * crisp retro hi-hat & drum pulse.
     */
    public Clip buildOverworldTrack() {
        return buildTrack(120, 16, new MusicComposer() {
            @Override
            public void compose(double beat, ChannelMixer mixer) {
                // 16 beats = 4 measures of 4/4
                int b = (int) beat % 16;
                double frac = beat - (int)beat;

                // --- Lead Melody (Square wave) ---
                double[] melodyNotes = {
                    659.25, 659.25, 783.99, 880.00, // E5, E5, G5, A5
                    987.77, 880.00, 783.99, 659.25, // B5, A5, G5, E5
                    587.33, 659.25, 783.99, 587.33, // D5, E5, G5, D5
                    523.25, 587.33, 659.25, 783.99  // C5, D5, E5, G5
                };
                double leadFreq = melodyNotes[b];
                mixer.setLead(leadFreq, 0.45, Waveform.SQUARE);

                // --- Arpeggio Sparkles (Celeste style high 16th notes) ---
                double[] chordRoot = {523.25, 523.25, 587.33, 440.00}; // C5, C5, D5, A4
                double root = chordRoot[b / 4];
                int subStep = (int) (frac * 4);
                double[] arpIntervals = {1.0, 1.25, 1.5, 2.0}; // root, 3rd, 5th, octave
                mixer.setArp(root * arpIntervals[subStep], 0.22, Waveform.SQUARE);

                // --- Triangle Bassline ---
                double[] bassProgression = {130.81, 130.81, 146.83, 110.00}; // C3, C3, D3, A2
                double bassRoot = bassProgression[b / 4];
                // Bass plays root on beat, fifth on off-beat
                double currentBass = (frac < 0.5) ? bassRoot : (bassRoot * 1.5);
                mixer.setBass(currentBass, 0.55, Waveform.TRIANGLE);

                // --- Percussion Rhythm (Quarter note kick, 2 & 4 snare) ---
                boolean isBeatStart = (frac < 0.12);
                if (isBeatStart) {
                    if (b % 2 == 0) {
                        mixer.triggerKick(0.7);
                    } else {
                        mixer.triggerSnare(0.65);
                    }
                }
                if (frac >= 0.45 && frac <= 0.55) {
                    mixer.triggerHiHat(0.35);
                }
            }
        });
    }

    /**
     * Synthesizes high-intensity Boss Battle Theme at 144 BPM.
     * Fast arpeggios, aggressive bass ostinato, driving double-tempo percussion!
     */
    public Clip buildBossTrack() {
        return buildTrack(144, 16, new MusicComposer() {
            @Override
            public void compose(double beat, ChannelMixer mixer) {
                int b = (int) beat % 16;
                double frac = beat - (int)beat;

                // --- Lead (D minor aggressive theme) ---
                double[] bossMelody = {
                    587.33, 622.25, 587.33, 523.25, // D5, Eb5, D5, C5
                    587.33, 698.46, 659.25, 587.33, // D5, F5, E5, D5
                    783.99, 698.46, 659.25, 622.25, // G5, F5, E5, Eb5
                    587.33, 440.00, 523.25, 587.33  // D5, A4, C5, D5
                };
                mixer.setLead(bossMelody[b], 0.48, Waveform.SAWTOOTH);

                // --- Frantic Rapid Arpeggios (16th notes) ---
                double[] dMinorArp = {293.66, 349.23, 440.00, 587.33}; // D4, F4, A4, D5
                int step = (int) (frac * 4);
                mixer.setArp(dMinorArp[step] * 1.5, 0.28, Waveform.SQUARE);

                // --- Driving Bass Ostinato (Triangle) ---
                double[] bassNotes = {146.83, 146.83, 174.61, 130.81}; // D3, D3, F3, C3
                double bNote = bassNotes[b / 4];
                mixer.setBass(bNote, 0.65, Waveform.TRIANGLE);

                // --- Boss Drum Beat (Intense syncopation) ---
                if (frac < 0.12) {
                    mixer.triggerKick(0.85);
                }
                if (frac >= 0.5 && frac <= 0.62) {
                    mixer.triggerSnare(0.8);
                }
                mixer.triggerHiHat(0.3);
            }
        });
    }

    /**
     * Synthesizes Title / Menu Theme at 120 BPM.
     * Atmospheric, dreamy Celeste mountain feel with gentle rhythmic warmth.
     */
    public Clip buildTitleTrack() {
        return buildTrack(120, 16, new MusicComposer() {
            @Override
            public void compose(double beat, ChannelMixer mixer) {
                int b = (int) beat % 16;
                double frac = beat - (int)beat;

                // Gentle melody
                double[] titleMelody = {
                    440.00, 523.25, 659.25, 587.33, // A4, C5, E5, D5
                    440.00, 523.25, 493.88, 392.00, // A4, C5, B4, G4
                    349.23, 440.00, 523.25, 440.00, // F4, A4, C5, A4
                    392.00, 493.88, 587.33, 659.25  // G4, B4, D5, E5
                };
                mixer.setLead(titleMelody[b], 0.40, Waveform.SQUARE);

                // Crystalline mountain sparkles
                double[] arpTones = {880.00, 1046.50, 1318.51, 1567.98};
                int step = (int) (frac * 4);
                mixer.setArp(arpTones[step], 0.18, Waveform.SQUARE);

                // Warm bass
                double[] titleBass = {110.00, 110.00, 87.31, 98.00}; // A2, A2, F2, G2
                mixer.setBass(titleBass[b / 4], 0.50, Waveform.TRIANGLE);

                // Subtle soft percussion
                if (frac < 0.1) {
                    mixer.triggerKick(0.5);
                }
            }
        });
    }

    /**
     * Synthesizes 8-bit Level Victory Fanfare at 130 BPM.
     * Upbeat, heroic, triumphant fanfare celebrating stage completion!
     */
    public Clip buildVictoryTrack() {
        return buildTrack(130, 16, new MusicComposer() {
            @Override
            public void compose(double beat, ChannelMixer mixer) {
                int b = (int) beat % 16;
                double frac = beat - (int)beat;

                // Triumphant fanfare lead melody
                double[] victoryMelody = {
                    523.25, 659.25, 783.99, 1046.50, // C5, E5, G5, C6
                    1046.50, 880.00, 987.77, 1046.50, // C6, A5, B5, C6
                    1174.66, 1046.50, 987.77, 880.00, // D6, C6, B5, A5
                    1046.50, 1046.50, 1046.50, 1046.50 // C6 triumph sustained
                };
                mixer.setLead(victoryMelody[b], 0.52, Waveform.SQUARE);

                // Celebratory rapid arpeggios
                double[] cMajorArp = {523.25, 659.25, 783.99, 1046.50};
                int step = (int) (frac * 4);
                mixer.setArp(cMajorArp[step], 0.25, Waveform.SQUARE);

                // Walking brass bassline
                double[] victoryBass = {130.81, 164.81, 196.00, 261.63};
                mixer.setBass(victoryBass[b % 4], 0.58, Waveform.TRIANGLE);

                // Celebration snare roll & kick
                if (frac < 0.12) {
                    mixer.triggerKick(0.75);
                }
                if (frac >= 0.5 && frac <= 0.6) {
                    mixer.triggerSnare(0.7);
                }
                if (b >= 12) {
                    // Final celebratory drum roll
                    mixer.triggerSnare(0.8);
                }
                mixer.triggerHiHat(0.35);
            }
        });
    }

    // Helper interface & class for rendering multi-channel track
    private interface MusicComposer {
        void compose(double beat, ChannelMixer mixer);
    }

    public static class ChannelMixer {
        double leadFreq = 0;
        double leadVol = 0;
        Waveform leadWave = Waveform.SQUARE;

        double arpFreq = 0;
        double arpVol = 0;
        Waveform arpWave = Waveform.SQUARE;

        double bassFreq = 0;
        double bassVol = 0;
        Waveform bassWave = Waveform.TRIANGLE;

        double kickVol = 0;
        double snareVol = 0;
        double hiHatVol = 0;

        public void setLead(double freq, double vol, Waveform wave) {
            this.leadFreq = freq;
            this.leadVol = vol;
            this.leadWave = wave;
        }

        public void setArp(double freq, double vol, Waveform wave) {
            this.arpFreq = freq;
            this.arpVol = vol;
            this.arpWave = wave;
        }

        public void setBass(double freq, double vol, Waveform wave) {
            this.bassFreq = freq;
            this.bassVol = vol;
            this.bassWave = wave;
        }

        public void triggerKick(double vol) {
            this.kickVol = Math.max(this.kickVol, vol);
        }

        public void triggerSnare(double vol) {
            this.snareVol = Math.max(this.snareVol, vol);
        }

        public void triggerHiHat(double vol) {
            this.hiHatVol = Math.max(this.hiHatVol, vol);
        }

        public void resetDrums() {
            this.kickVol = 0;
            this.snareVol = 0;
            this.hiHatVol = 0;
        }
    }

    private Clip buildTrack(int bpm, int numBeats, MusicComposer composer) {
        try {
            double secondsPerBeat = 60.0 / bpm;
            int totalSamples = (int) (numBeats * secondsPerBeat * SAMPLE_RATE);
            byte[] pcmData = new byte[totalSamples * 2];

            ChannelMixer mixer = new ChannelMixer();

            for (int i = 0; i < totalSamples; i++) {
                double timeSec = (double) i / SAMPLE_RATE;
                double beat = timeSec / secondsPerBeat;
                mixer.resetDrums();
                composer.compose(beat, mixer);

                double sample = 0.0;

                // Lead wave
                if (mixer.leadFreq > 0 && mixer.leadVol > 0) {
                    sample += renderWaveform(mixer.leadWave, mixer.leadFreq, timeSec) * mixer.leadVol;
                }

                // Arp wave
                if (mixer.arpFreq > 0 && mixer.arpVol > 0) {
                    sample += renderWaveform(mixer.arpWave, mixer.arpFreq, timeSec) * mixer.arpVol;
                }

                // Bass wave
                if (mixer.bassFreq > 0 && mixer.bassVol > 0) {
                    sample += renderWaveform(mixer.bassWave, mixer.bassFreq, timeSec) * mixer.bassVol;
                }

                // Kick
                if (mixer.kickVol > 0) {
                    double kickFrac = (beat - (int)beat);
                    if (kickFrac < 0.2) {
                        double kPitch = 140 * Math.exp(-kickFrac * 25);
                        sample += Math.sin(2 * Math.PI * kPitch * timeSec) * mixer.kickVol * Math.exp(-kickFrac * 20);
                    }
                }

                // Snare
                if (mixer.snareVol > 0) {
                    double snareFrac = (beat - (int)beat);
                    if (snareFrac < 0.22) {
                        double noise = (random.nextDouble() * 2 - 1);
                        sample += noise * mixer.snareVol * Math.exp(-snareFrac * 18);
                    }
                }

                // Hi-Hat
                if (mixer.hiHatVol > 0) {
                    double hhFrac = (beat * 2 - (int)(beat * 2));
                    if (hhFrac < 0.08) {
                        double noise = (random.nextDouble() * 2 - 1);
                        sample += noise * mixer.hiHatVol * Math.exp(-hhFrac * 35);
                    }
                }

                // Soft limiter / master gain
                sample = Math.max(-1.0, Math.min(1.0, sample * 0.45));
                short val = (short) (sample * 31500);

                pcmData[i * 2] = (byte) (val & 0xFF);
                pcmData[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
            }

            return createClip(pcmData);
        } catch (Exception e) {
            return null;
        }
    }

    private double renderWaveform(Waveform wave, double freq, double t) {
        double phase = (t * freq) % 1.0;
        switch (wave) {
            case SQUARE:
                return phase < 0.5 ? 1.0 : -1.0;
            case TRIANGLE:
                return phase < 0.25 ? (4.0 * phase) :
                       phase < 0.75 ? (2.0 - 4.0 * phase) :
                       (4.0 * phase - 4.0);
            case SAWTOOTH:
                return 2.0 * phase - 1.0;
            case NOISE:
                return random.nextDouble() * 2.0 - 1.0;
            default:
                return Math.sin(2 * Math.PI * freq * t);
        }
    }
}
