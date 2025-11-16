package com.spacegame.audio;

/**
 * Basic SoundClip class
 */
public class SoundClip {
    private String name;
    private byte[] data;
    private boolean loaded = false;
    
    public SoundClip() {
        this.name = "";
        this.data = null;
    }
    
    public SoundClip(String name, byte[] data) {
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
        // TODO: Implement actual sound playback
    }
    
    public void pause() {
        // TODO: Implement sound pause
    }
    
    public void stop() {
        // TODO: Implement sound stop
    }
}
