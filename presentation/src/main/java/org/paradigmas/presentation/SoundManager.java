package org.paradigmas.presentation;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

public class SoundManager {

    public enum Sound {
        SHOOT("sounds/laser-gun-280344.mp3"),
        TANK_DESTROYED("sounds/bang-43964.mp3"),
        BASE_DESTROYED("sounds/explosion-42132.mp3"),
        ARMOR_HIT("sounds/glass-cling-08-83792.mp3"),
        STEEL_HIT("sounds/glass-cling-08-83792.mp3"),
        BRICK_DESTROYED("sounds/wood-impact-84721.mp3");

        private final String path;

        Sound(String path) {
            this.path = path;
        }

        public String getPath() {
            return path;
        }
    }

    private final MediaPlayer musicPlayer;
    private final Map<Sound, AudioClip> soundMap = new EnumMap<>(Sound.class);

    public SoundManager() {
        this.musicPlayer = createMusicPlayer("sounds/tribe-drum-loop-103173.mp3");

        // Cargar todos los sonidos en un mapa
        for (Sound s : Sound.values()) {
            soundMap.put(s, loadAudioClip(s.getPath()));
        }
    }

    private AudioClip loadAudioClip(String path) {
        URL u = getClass().getResource(path);
        if (u == null) {
            System.err.println("Audio not found: " + path);
            return null;
        }
        return new AudioClip(u.toExternalForm());
    }

    private MediaPlayer createMusicPlayer(String path) {
        URL u = getClass().getResource(path);
        if (u == null) {
            System.err.println("Music not found: " + path);
            return null;
        }
        Media m = new Media(u.toExternalForm());
        MediaPlayer mp = new MediaPlayer(m);
        mp.setCycleCount(MediaPlayer.INDEFINITE);
        return mp;
    }

    public void startMusic() {
        if (musicPlayer != null) {
            musicPlayer.setVolume(0.5);
            musicPlayer.play();
        }
    }

    public void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.stop();
        }
    }

    public void play(Sound sound) {
        AudioClip clip = soundMap.get(sound);
        if (clip != null) {
            clip.play();
        }
    }
}
