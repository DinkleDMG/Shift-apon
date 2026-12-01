package music;

import javax.sound.sampled.Clip;

/**
 * Manages game audio playback, track transitions, and sound effects.
 * Seamlessly loops 8-bit tracks at 120 BPM and boosts to 144 BPM for Boss fights.
 */
public class AudioManager {
    private static AudioManager instance;

    private final ChiptuneSynthesizer synth;
    private Clip currentMusicClip;
    private String currentTrackName = "";
    private boolean musicEnabled = true;
    private boolean sfxEnabled = true;

    // Pre-rendered music clips
    private Clip titleTrack;
    private Clip overworldTrack;
    private Clip bossTrack;
    private Clip victoryTrack;

    private AudioManager() {
        synth = new ChiptuneSynthesizer();
        // Generate music tracks in background thread so game starts instantly
        new Thread(() -> {
            try {
                titleTrack = synth.buildTitleTrack();
                overworldTrack = synth.buildOverworldTrack();
                bossTrack = synth.buildBossTrack();
                victoryTrack = synth.buildVictoryTrack();
            } catch (Exception ignored) {}
        }).start();
    }

    public static synchronized AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    public void playTitleMusic() {
        playTrack("TITLE", titleTrack, () -> synth.buildTitleTrack());
    }

    public void playOverworldMusic() {
        playTrack("OVERWORLD", overworldTrack, () -> synth.buildOverworldTrack());
    }

    public void playBossMusic() {
        playTrack("BOSS", bossTrack, () -> synth.buildBossTrack());
    }

    public void playVictoryMusic() {
        playTrack("VICTORY", victoryTrack, () -> synth.buildVictoryTrack());
    }

    private synchronized void playTrack(String name, Clip cachedClip, TrackBuilder builder) {
        if (!musicEnabled || name.equals(currentTrackName)) {
            return;
        }

        stopMusic();
        currentTrackName = name;

        try {
            Clip clipToPlay = cachedClip;
            if (clipToPlay == null) {
                clipToPlay = builder.build();
            }
            if (clipToPlay != null) {
                currentMusicClip = clipToPlay;
                currentMusicClip.setFramePosition(0);
                currentMusicClip.loop(Clip.LOOP_CONTINUOUSLY);
                currentMusicClip.start();
            }
        } catch (Exception ignored) {}
    }

    public synchronized void stopMusic() {
        if (currentMusicClip != null) {
            try {
                currentMusicClip.stop();
                currentMusicClip.flush();
            } catch (Exception ignored) {}
            currentMusicClip = null;
        }
        currentTrackName = "";
    }

    public void playShift() {
        if (sfxEnabled) synth.playShiftDrum();
    }

    public void playApon() {
        if (sfxEnabled) synth.playAponDrum();
    }

    public void playChaka() {
        if (sfxEnabled) synth.playChakaDrum();
    }

    public void playHit() {
        if (sfxEnabled) synth.playHit();
    }

    public void playBlock() {
        if (sfxEnabled) synth.playBlock();
    }

    public void playFever() {
        if (sfxEnabled) synth.playFever();
    }

    public void playMenuTick() {
        if (sfxEnabled) synth.playMenuTick();
    }

    public void playMenuConfirm() {
        if (sfxEnabled) synth.playMenuConfirm();
    }

    public void playChant(String command) {
        if (sfxEnabled) synth.playChant(command);
    }

    private interface TrackBuilder {
        Clip build();
    }
}
