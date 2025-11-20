package com.example.test.network;

import com.example.test.Test;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ResetVillagerTradesPacket() implements CustomPacketPayload {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Test.MOD_ID, "reset_villager_trades");
    public static final Type<ResetVillagerTradesPacket> TYPE = new Type<>(ID);
    public static final ResetVillagerTradesPacket INSTANCE = new ResetVillagerTradesPacket();
    public static final StreamCodec<FriendlyByteBuf, ResetVillagerTradesPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    private static boolean registered = false;

    public static void register() {
        if (registered) {
            return;
        }
        PayloadTypeRegistry.playC2S().register(TYPE, STREAM_CODEC);
        registered = true;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

