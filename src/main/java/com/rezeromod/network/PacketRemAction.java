package com.rezeromod.network;

import com.rezeromod.entity.EntityRem;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketRemAction implements IMessage {
    private int entityId;
    private int action;

    public PacketRemAction() {
    }

    public PacketRemAction(int entityId, int action) {
        this.entityId = entityId;
        this.action = action;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.action = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeInt(this.action);
    }

    public static class Handler implements IMessageHandler<PacketRemAction, IMessage> {
        @Override
        public IMessage onMessage(final PacketRemAction message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            if (player == null) return null;

            player.getServerWorld().addScheduledTask(() -> {
                Entity entity = player.world.getEntityByID(message.entityId);
                if (entity instanceof EntityRem && entity.isEntityAlive()) {
                    if (player.getDistanceSq(entity) <= 36.0D) {
                        ((EntityRem) entity).performAction(player, message.action);
                    }
                }
            });
            return null;
        }
    }
}
