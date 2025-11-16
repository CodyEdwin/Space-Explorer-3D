package com.spacegame.audio;

/**
 * Basic Music class
 */
public class Music {
    private String name;
    private byte[] data;
    private boolean loaded = false;
    private boolean playing = false;
    
    public Music() {
        this.name = "";
        this.data = null;
    }
    
    public Music(String name, byte[] data) {
        this.name = name;
        this.data = data;
        this.loaded = data != null;
    }
    
    public String getName() {
        return name;
    }
    
    public byte[] getData() {
        return data;
    }
    
    public boolean isLoaded() {
        return loaded;
    }
    
    public void play() {
        playing = true;
        // TODO: Implement actual music playback
    }
    
    public void pause() {
        playing = false;
        // TODO: Implement music pause
    }
    
    public void stop() {
        playing = false;
        // TODO: Implement music stop
    }
    
    public boolean isPlaying() {
        return playing;
    }
}
