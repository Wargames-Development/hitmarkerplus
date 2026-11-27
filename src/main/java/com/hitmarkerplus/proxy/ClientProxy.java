package com.hitmarkerplus.proxy;

import com.hitmarkerplus.client.ClientHitmarker;
import com.hitmarkerplus.client.BlankChatFilter;
import com.hitmarkerplus.client.HitmarkerOverlay;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {

    @Override
    public void registerClientStuff() {
        HitmarkerOverlay.preloadTexture();
        // Register overlay renderer on client only
        MinecraftForge.EVENT_BUS.register(new HitmarkerOverlay());
        MinecraftForge.EVENT_BUS.register(new BlankChatFilter());
    }

    @Override
    public void handleHitmarkerPacket(final boolean showHitmarker, final boolean headshot, final int killDistanceBlocks) {
        Minecraft.getMinecraft().func_152344_a(new Runnable() {
            @Override
            public void run() {
                ClientHitmarker.trigger(showHitmarker, headshot, killDistanceBlocks);
            }
        });
    }
}
