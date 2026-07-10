package com.hitmarkerplus.network;

import com.hitmarkerplus.HitmarkerPlus;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketHitmarker implements IMessage {

    private boolean showHitmarker;
    private boolean headshot;
    private int killDistanceBlocks;

    public PacketHitmarker() {}

    public PacketHitmarker(boolean headshot) {
        this.showHitmarker = true;
        this.headshot = headshot;
        this.killDistanceBlocks = -1;
    }

    public static PacketHitmarker killDistance(int distanceBlocks) {
        PacketHitmarker packet = new PacketHitmarker();
        packet.showHitmarker = false;
        packet.headshot = false;
        packet.killDistanceBlocks = distanceBlocks;
        return packet;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        showHitmarker = buf.readBoolean();
        headshot = buf.readBoolean();
        killDistanceBlocks = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(showHitmarker);
        buf.writeBoolean(headshot);
        buf.writeInt(killDistanceBlocks);
    }

    public static class Handler implements IMessageHandler<PacketHitmarker, IMessage> {

        @Override
        public IMessage onMessage(PacketHitmarker message, MessageContext ctx) {
            HitmarkerPlus.proxy.handleHitmarkerPacket(
                    message.showHitmarker,
                    message.headshot,
                    message.killDistanceBlocks
            );
            return null;
        }
    }
}
