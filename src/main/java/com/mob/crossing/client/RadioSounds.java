package com.mob.crossing.client;

import com.mob.crossing.network.RadioPlayPayload;
import com.mob.crossing.network.RadioStopPayload;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RadioSounds {
    private static final Map<UUID, RadioSoundInstance> SOUNDS = new HashMap<>();

    public static void play(RadioPlayPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        SOUNDS.values().removeIf(sound -> !sound.hasFinished() && (sound.isStopped() || !minecraft.getSoundManager().isActive(sound)));

        RadioSoundInstance sound = SOUNDS.get(payload.id());
        if (sound != null) {
            sound.refresh(payload);
            return;
        }

        sound = new RadioSoundInstance(payload);
        SOUNDS.put(payload.id(), sound);
        minecraft.getSoundManager().play(sound);
        if (payload.ticks() == 0) {
            minecraft.gui.setNowPlaying(payload.song().value().description());
        }
    }

    public static void stop(RadioStopPayload payload) {
        RadioSoundInstance sound = SOUNDS.remove(payload.id());
        if (sound != null) {
            sound.end();
        }
    }
}
