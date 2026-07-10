package com.hitmarkerplus.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;

public final class ClientHitmarker {

    private static final String HITMARKER_SOUND_NAME = "hitmarkerplus:hitmarker";
    private static final String HEADSHOT_SOUND_NAME = "hitmarkerplus:headshot";
    private static final String FALLBACK_SOUND_NAME = "random.orb";
    private static final float HITMARKER_VOLUME = 2.5F;
    private static final float HEADSHOT_VOLUME = 2.5F;
    private static final ResourceLocation HITMARKER_SOUND =
            new ResourceLocation("hitmarkerplus", "hitmarker"); // sounds.json key
    private static final ResourceLocation HEADSHOT_SOUND =
            new ResourceLocation("hitmarkerplus", "headshot"); // sounds.json key
    private static final ResourceLocation HEADSHOT_SOUND_FILE =
            new ResourceLocation("hitmarkerplus", "sounds/headshot.ogg");
    private static boolean warnedInvalidHeadshotSound = false;

    private ClientHitmarker() {}

    public static void trigger(boolean showHitmarker, boolean headshot, int killDistanceBlocks) {
        final Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.thePlayer == null) return;

        if (showHitmarker) {
            HitmarkerOverlay.show(headshot);
        }

        if (killDistanceBlocks > 50) {
            HitmarkerOverlay.showKillDistance(killDistanceBlocks);
        }

        if (!showHitmarker) return;

        String soundName;
        if (headshot) {
            boolean validHeadshotSound = mc.getSoundHandler().getSound(HEADSHOT_SOUND) != null
                    && isVorbisOgg(mc, HEADSHOT_SOUND_FILE);
            if (!validHeadshotSound && !warnedInvalidHeadshotSound) {
                warnedInvalidHeadshotSound = true;
                System.out.println("[HitmarkerPlus] Headshot sound skipped: assets/hitmarkerplus/sounds/headshot.ogg is missing or is not Ogg Vorbis.");
            }
            soundName = validHeadshotSound ? HEADSHOT_SOUND_NAME : null;
        } else {
            soundName = mc.getSoundHandler().getSound(HITMARKER_SOUND) == null
                    ? FALLBACK_SOUND_NAME
                    : HITMARKER_SOUND_NAME;
        }

        if (soundName == null) return;

        mc.theWorld.playSound(
                mc.thePlayer.posX,
                mc.thePlayer.posY,
                mc.thePlayer.posZ,
                soundName,
                headshot ? HEADSHOT_VOLUME : HITMARKER_VOLUME,
                headshot ? 1.25F : 1.0F,
                false
        );
    }

    private static boolean isVorbisOgg(Minecraft mc, ResourceLocation soundFile) {
        InputStream stream = null;
        try {
            stream = mc.getResourceManager().getResource(soundFile).getInputStream();
            byte[] header = new byte[256];
            int length = stream.read(header);
            if (length < 32) return false;

            boolean hasOggHeader = header[0] == 'O' && header[1] == 'g' && header[2] == 'g' && header[3] == 'S';
            return hasOggHeader && containsAscii(header, length, "vorbis");
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException ignored) {}
            }
        }
    }

    private static boolean containsAscii(byte[] bytes, int length, String value) {
        byte[] needle = value.getBytes();
        for (int i = 0; i <= length - needle.length; i++) {
            boolean found = true;
            for (int j = 0; j < needle.length; j++) {
                if (bytes[i + j] != needle[j]) {
                    found = false;
                    break;
                }
            }
            if (found) return true;
        }
        return false;
    }
}
