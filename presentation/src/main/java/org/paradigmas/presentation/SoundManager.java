package org.paradigmas.presentation;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.FileNotFoundException;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Handles the loading and playback of audio files.
 */
@NotNullByDefault
class SoundManager {
    private final MediaPlayer musicPlayer;
    private final Map<Sound, AudioClip> soundMap;
    /**
     * Constructs the manager by loading required audio files.
     *
     * @throws FileNotFoundException If a file could not be located.
     * @throws MediaException        If there is some other problem loading the media.
     */
    SoundManager() throws FileNotFoundException, MediaException {
        var res = getClass().getResource("sounds/tribe-drum-loop-103173.mp3");
        if (res == null)
            throw new FileNotFoundException("Background music not found");
        this.musicPlayer = new MediaPlayer(new Media(res.toExternalForm()));
        musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);

        this.soundMap = new EnumMap<>(Sound.class);
        for (Sound s : Sound.values())
            soundMap.put(s, loadAudioClip(s.path));
    }

    /**
     * Loads the specified audio file.
     *
     * @param path The path to the audio file.
     * @return An AudioClip object ready for playback.
     * @throws FileNotFoundException If the file could not be located.
     * @throws MediaException        If there is some other problem loading the media.
     */
    @Contract(pure = true)
    private static AudioClip loadAudioClip(String path) throws FileNotFoundException, MediaException {
        URL u = SoundManager.class.getResource(path);
        if (u == null)
            throw new FileNotFoundException(path);
        return new AudioClip(u.toExternalForm());
    }

    public void startMusic() {
        musicPlayer.setVolume(0.5);
        musicPlayer.play();
    }

    public void stopMusic() {
        musicPlayer.stop();
    }

    public void play(Sound sound) {
        AudioClip clip = soundMap.get(sound);
        clip.play();
    }

    enum Sound {
        SHOOT("sounds/laser-gun-280344.mp3"),
        TANK_DESTROYED("sounds/bang-43964.mp3"),
        BASE_DESTROYED("sounds/explosion-42132.mp3"),
        ARMOR_HIT("sounds/glass-cling-08-83792.mp3"),
        STEEL_HIT("sounds/glass-cling-08-83792.mp3"),
        BRICK_DESTROYED("sounds/wood-impact-84721.mp3");

        public final String path;

        Sound(String path) {
            this.path = path;
        }
    }
}
