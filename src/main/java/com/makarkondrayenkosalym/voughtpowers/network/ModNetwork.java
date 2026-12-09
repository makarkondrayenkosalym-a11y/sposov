package com.makarkondrayenkosalym.voughtpowers.network;

import com.makarkondrayenkosalym.voughtpowers.VoughtPowersMod;
import com.makarkondrayenkosalym.voughtpowers.data.PowerOffer;
import com.makarkondrayenkosalym.voughtpowers.data.PowerRuntime;
import com.makarkondrayenkosalym.voughtpowers.engine.PowerEngine;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "2";
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(VoughtPowersMod.MOD_ID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    private static int packetId = 0;

    private ModNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(SyncPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncPacket::encode).decoder(SyncPacket::new).consumerMainThread(SyncPacket::handle).add();
        CHANNEL.messageBuilder(OpenChoicePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenChoicePacket::encode).decoder(OpenChoicePacket::new).consumerMainThread(OpenChoicePacket::handle).add();
        CHANNEL.messageBuilder(ChoosePacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ChoosePacket::encode).decoder(ChoosePacket::new).consumerMainThread(ChoosePacket::handle).add();
        CHANNEL.messageBuilder(ActivatePacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ActivatePacket::encode).decoder(ActivatePacket::new).consumerMainThread(ActivatePacket::handle).add();
        CHANNEL.messageBuilder(CyclePacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CyclePacket::encode).decoder(CyclePacket::new).consumerMainThread(CyclePacket::handle).add();
        CHANNEL.messageBuilder(ActivateSlotPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ActivateSlotPacket::encode).decoder(ActivateSlotPacket::new)
                .consumerMainThread(ActivateSlotPacket::handle).add();
    }

    public static void sync(ServerPlayer player, CompoundTag data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncPacket(data));
    }

    public static void openChoice(ServerPlayer player, List<PowerOffer> offers) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenChoicePacket(offers));
    }

    public static void requestChoice(int index) {
        CHANNEL.sendToServer(new ChoosePacket(index));
    }

    public static void activateCurrent() {
        CHANNEL.sendToServer(new ActivatePacket());
    }

    public static void cyclePower() {
        CHANNEL.sendToServer(new CyclePacket());
    }

    public static void activateSlot(int slot) {
        CHANNEL.sendToServer(new ActivateSlotPacket(Math.max(0, Math.min(1, slot))));
    }

    private static final class SyncPacket {
        private final CompoundTag data;
        private SyncPacket(CompoundTag data) { this.data = data.copy(); }
        private SyncPacket(net.minecraft.network.FriendlyByteBuf buf) {
            CompoundTag received = buf.readNbt();
            this.data = received == null ? new CompoundTag() : received;
        }
        private void encode(net.minecraft.network.FriendlyByteBuf buf) { buf.writeNbt(data); }
        private void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                            com.makarkondrayenkosalym.voughtpowers.client.ClientPowerState.set(data)));
            context.get().setPacketHandled(true);
        }
    }

    private static final class OpenChoicePacket {
        private final List<PowerOffer> offers;
        private OpenChoicePacket(List<PowerOffer> offers) { this.offers = List.copyOf(offers); }
        private OpenChoicePacket(net.minecraft.network.FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            List<PowerOffer> decoded = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                CompoundTag tag = buf.readNbt();
                if (tag != null) decoded.add(PowerOffer.load(tag));
            }
            this.offers = List.copyOf(decoded);
        }
        private void encode(net.minecraft.network.FriendlyByteBuf buf) {
            buf.writeVarInt(offers.size());
            for (PowerOffer offer : offers) buf.writeNbt(offer.save());
        }
        private void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                            com.makarkondrayenkosalym.voughtpowers.client.ClientScreens.openChoices(offers)));
            context.get().setPacketHandled(true);
        }
    }

    private static final class ChoosePacket {
        private final int index;
        private ChoosePacket(int index) { this.index = index; }
        private ChoosePacket(net.minecraft.network.FriendlyByteBuf buf) { this.index = buf.readVarInt(); }
        private void encode(net.minecraft.network.FriendlyByteBuf buf) { buf.writeVarInt(index); }
        private void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayer player = context.get().getSender();
                if (player != null) PowerRuntime.choose(player, index);
            });
            context.get().setPacketHandled(true);
        }
    }


    private static final class CyclePacket {
        private CyclePacket() {}
        private CyclePacket(net.minecraft.network.FriendlyByteBuf buf) {}
        private void encode(net.minecraft.network.FriendlyByteBuf buf) {}
        private void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayer player = context.get().getSender();
                if (player != null) PowerEngine.cycleActive(player);
            });
            context.get().setPacketHandled(true);
        }
    }

    private static final class ActivateSlotPacket {
        private final int slot;
        private ActivateSlotPacket(int slot) { this.slot = slot; }
        private ActivateSlotPacket(net.minecraft.network.FriendlyByteBuf buf) {
            this.slot = Math.max(0, Math.min(1, buf.readVarInt()));
        }
        private void encode(net.minecraft.network.FriendlyByteBuf buf) { buf.writeVarInt(slot); }
        private void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayer player = context.get().getSender();
                if (player != null) PowerEngine.activateSlot(player, slot);
            });
            context.get().setPacketHandled(true);
        }
    }

    private static final class ActivatePacket {
        private ActivatePacket() {}
        private ActivatePacket(net.minecraft.network.FriendlyByteBuf buf) {}
        private void encode(net.minecraft.network.FriendlyByteBuf buf) {}
        private void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ServerPlayer player = context.get().getSender();
                if (player != null) PowerEngine.activateCurrent(player);
            });
            context.get().setPacketHandled(true);
        }
    }
}
