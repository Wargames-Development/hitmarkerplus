package com.hitmarkerplus.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraftforge.client.event.ClientChatReceivedEvent;

@SideOnly(Side.CLIENT)
public class BlankChatFilter {

    @SubscribeEvent
    public void onClientChatReceived(ClientChatReceivedEvent event) {
        if (event.message == null) {
            event.setCanceled(true);
            return;
        }

        String text = event.message.getUnformattedText();
        if (text == null || text.trim().length() == 0) {
            event.setCanceled(true);
        }
    }
}
