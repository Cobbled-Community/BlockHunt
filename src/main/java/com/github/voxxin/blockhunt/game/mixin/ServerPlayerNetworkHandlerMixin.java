package com.github.voxxin.blockhunt.game.mixin;

import com.github.voxxin.blockhunt.BlockHunt;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonPacketListenerImpl.class)
public class ServerPlayerNetworkHandlerMixin {

    @Inject(at = @At("HEAD"), method = "send(Lnet/minecraft/network/protocol/Packet;)V", cancellable = true)
    public void Packet(Packet<?> packet, CallbackInfo ci) {
        //noinspection ConstantValue
        if (packet instanceof ClientboundSetEquipmentPacket entityEquipmentUpdateS2CPacket && ((Object) this) instanceof ServerGamePacketListenerImpl handler) {
            int packetID = entityEquipmentUpdateS2CPacket.getEntity();
            if (handler.player.level().players().stream().noneMatch(p -> p.getId() == packetID)) { ci.cancel(); }

            if (BlockHunt.deniedIDs.contains(packetID)) { ci.cancel(); }
        }
    }
}
