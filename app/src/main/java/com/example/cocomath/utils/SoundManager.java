package com.example.cocomath.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private static final String TAG = "SoundManager";
    private static SoundManager instance;
    private SoundPool soundPool;
    private final Map<String, Integer> soundMap = new HashMap<>();
    private boolean loaded = false;
    private boolean enabled = true;
    private boolean released = false;

    private SoundManager(Context context) {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(attributes)
                .build();

        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            if (status == 0) loaded = true;
        });

        loadSounds(context);
    }

    public static synchronized SoundManager getInstance(Context context) {
        if (instance == null || instance.released) {
            instance = new SoundManager(context.getApplicationContext());
        }
        return instance;
    }

    private void loadSounds(Context context) {
        String[] sounds = {"correct", "wrong", "coin", "buy", "levelup", "click"};
        for (String name : sounds) {
            int resId = context.getResources().getIdentifier(name, "raw", context.getPackageName());
            if (resId != 0) {
                soundMap.put(name, soundPool.load(context, resId, 1));
            }
        }
    }

    public void play(String soundName) {
        if (!enabled || released || soundPool == null) return;
        Integer soundId = soundMap.get(soundName);
        if (soundId != null && soundId != 0) {
            soundPool.play(soundId, 0.7f, 0.7f, 1, 0, 1f);
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        released = true;
        instance = null;
    }
}
