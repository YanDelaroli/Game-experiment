package com.yandelaroli.rpgsolo.core.media;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Reprodutor offline de música e efeitos. Falhas de áudio nunca interrompem regras,
 * navegação ou salvamento.
 */
public final class FantasyAudio {
    private static final Object LOCK = new Object();
    private static final Map<SoundCue, Integer> SOUND_IDS = new EnumMap<>(SoundCue.class);
    private static final Set<Integer> LOADED_IDS = new HashSet<>();

    private static SoundPool soundPool;
    private static MediaPlayer ambient;
    private static boolean enabled = true;
    private static boolean foreground;

    private FantasyAudio() {}

    public static void preload(Context context) {
        if (context == null) return;
        synchronized (LOCK) {
            ensureInitialized(context.getApplicationContext());
        }
    }

    public static boolean verifyPack(Context context) {
        if (context == null) return false;
        int[] resources = {
                R.raw.ambient_veil,
                R.raw.cue_step,
                R.raw.cue_melee,
                R.raw.cue_ranged,
                R.raw.cue_magic,
                R.raw.cue_decision,
                R.raw.cue_failure
        };
        for (int resource : resources) {
            try (InputStream stream = context.getResources().openRawResource(resource)) {
                if (stream.read() < 0) return false;
            } catch (IOException | RuntimeException error) {
                return false;
            }
        }
        return true;
    }

    public static void onForeground(Context context, boolean audioEnabled) {
        if (context == null) return;
        synchronized (LOCK) {
            enabled = audioEnabled;
            foreground = true;
            ensureInitialized(context.getApplicationContext());
            updateAmbientLocked();
        }
    }

    public static void onBackground() {
        synchronized (LOCK) {
            foreground = false;
            updateAmbientLocked();
        }
    }

    public static void setEnabled(Context context, boolean audioEnabled) {
        synchronized (LOCK) {
            enabled = audioEnabled;
            if (context != null) ensureInitialized(context.getApplicationContext());
            updateAmbientLocked();
        }
    }

    public static void play(Context context, SoundCue cue) {
        if (context == null || cue == null) return;
        synchronized (LOCK) {
            if (!enabled) return;
            ensureInitialized(context.getApplicationContext());
            Integer soundId = SOUND_IDS.get(cue);
            if (soundPool == null || soundId == null || !LOADED_IDS.contains(soundId)) return;
            try {
                soundPool.play(soundId, 0.65f, 0.65f, 1, 0, 1f);
            } catch (RuntimeException ignored) {
                // O feedback visual e textual continua sendo a fonte canônica.
            }
        }
    }

    public static void release() {
        synchronized (LOCK) {
            if (ambient != null) {
                try { ambient.release(); } catch (RuntimeException ignored) {}
                ambient = null;
            }
            if (soundPool != null) {
                try { soundPool.release(); } catch (RuntimeException ignored) {}
                soundPool = null;
            }
            SOUND_IDS.clear();
            LOADED_IDS.clear();
            foreground = false;
        }
    }

    private static void ensureInitialized(Context context) {
        if (soundPool == null) {
            try {
                AudioAttributes attributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();
                soundPool = new SoundPool.Builder()
                        .setMaxStreams(4)
                        .setAudioAttributes(attributes)
                        .build();
                soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
                    synchronized (LOCK) {
                        if (status == 0) LOADED_IDS.add(sampleId);
                    }
                });
                load(context, SoundCue.STEP, R.raw.cue_step);
                load(context, SoundCue.MELEE, R.raw.cue_melee);
                load(context, SoundCue.RANGED, R.raw.cue_ranged);
                load(context, SoundCue.MAGIC, R.raw.cue_magic);
                load(context, SoundCue.DECISION, R.raw.cue_decision);
                load(context, SoundCue.FAILURE, R.raw.cue_failure);
            } catch (RuntimeException ignored) {
                if (soundPool != null) {
                    try { soundPool.release(); } catch (RuntimeException releaseError) {}
                }
                soundPool = null;
                SOUND_IDS.clear();
                LOADED_IDS.clear();
            }
        }
        if (ambient == null) {
            try {
                ambient = MediaPlayer.create(context, R.raw.ambient_veil);
                if (ambient != null) {
                    ambient.setLooping(true);
                    ambient.setVolume(0.22f, 0.22f);
                }
            } catch (RuntimeException ignored) {
                ambient = null;
            }
        }
    }

    private static void load(Context context, SoundCue cue, int resourceId) {
        try {
            int soundId = soundPool.load(context, resourceId, 1);
            SOUND_IDS.put(cue, soundId);
        } catch (RuntimeException ignored) {
            // O catálogo pode funcionar parcialmente em aparelhos com codecs limitados.
        }
    }

    private static void updateAmbientLocked() {
        if (ambient == null) return;
        try {
            if (enabled && foreground) {
                if (!ambient.isPlaying()) ambient.start();
            } else if (ambient.isPlaying()) {
                ambient.pause();
            }
        } catch (RuntimeException ignored) {
            // A sessão continua normalmente sem música.
        }
    }
}
