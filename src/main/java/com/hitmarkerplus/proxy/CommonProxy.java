package com.hitmarkerplus.proxy;

public class CommonProxy {
    public void registerClientStuff() {
        // server/common: nothing
    }

    public void handleHitmarkerPacket(boolean showHitmarker, boolean headshot, int killDistanceBlocks) {
        // server/common: packet is client-bound only
    }
}
