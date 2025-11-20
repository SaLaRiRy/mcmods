package com.example.test.network;

import com.example.test.Test;
import com.example.test.mixin.MerchantMenuAccessor;
import com.example.test.mixin.VillagerAccessor;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffers;

public class NetworkHandler {
    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(
            ResetVillagerTradesPacket.TYPE,
            (payload, context) -> context.server().execute(() -> {
                ServerPlayer player = context.player();
                if (player.containerMenu instanceof MerchantMenu merchantMenu) {
                    MerchantMenuAccessor accessor = (MerchantMenuAccessor) merchantMenu;
                    if (accessor.getTrader() instanceof Villager villager) {
                        rerollTrades(player, merchantMenu, villager);
                    }
                }
            })
        );
    }

    private static void rerollTrades(ServerPlayer player, MerchantMenu merchantMenu, Villager villager) {
        VillagerAccessor villagerAccessor = (VillagerAccessor) villager;

        // 保存原始数据
        VillagerData originalData = villager.getVillagerData();
        int originalLevel = originalData.getLevel();
        int originalXp = villager.getVillagerXp();

        // 重新生成不同阶段的交易
        villager.setOffers(new MerchantOffers());
        for (int level = 1; level <= originalLevel; level++) {
            villager.setVillagerData(withLevel(originalData, level));
            villagerAccessor.invokeUpdateTrades();
        }

        // 恢复等级和经验
        villager.setVillagerData(originalData);
        villager.setVillagerXp(originalXp);
        villager.restock();

        // 通知客户端更新交易界面
        merchantMenu.setSelectionHint(0);
        player.connection.send(new ClientboundMerchantOffersPacket(
            merchantMenu.containerId,
            villager.getOffers(),
            villager.getVillagerData().getLevel(),
            villager.getVillagerXp(),
            villager.showProgressBar(),
            villager.canRestock()
        ));

        // 提示玩家
        player.displayClientMessage(Component.translatable("test.reset_trades.items"), true);
        Test.LOGGER.info("已刷新 {} 的交易物品", villager);
    }

    private static VillagerData withLevel(VillagerData data, int level) {
        return new VillagerData(data.getType(), data.getProfession(), level);
    }
}

