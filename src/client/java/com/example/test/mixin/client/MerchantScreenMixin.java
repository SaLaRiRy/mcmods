package com.example.test.mixin.client;

import com.example.test.network.ResetVillagerTradesPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantScreen.class)
public class MerchantScreenMixin {
    
    @Inject(method = "init", at = @At("TAIL"))
    private void addResetButton(CallbackInfo ci) {
        MerchantScreen screen = (MerchantScreen) (Object) this;
        
        // 交易界面宽度为 276，高度为 166
        // 计算界面左上角位置
        int leftPos = (screen.width - 276) / 2;
        int topPos = (screen.height - 166) / 2;
        
        // 在右上角添加重置按钮（距离右边缘 10 像素，距离顶部 10 像素）
        int buttonX = leftPos + 276 - 90; // 右边缘 - 90 像素（按钮宽度 80 + 边距 10）
        int buttonY = topPos - 20; // 顶部 - 20 像素
        
        Button resetButton = Button.builder(
            Component.translatable("button.test.reset_trades"),
            button -> {
                // 发送重置交易的数据包到服务器
                ClientPlayNetworking.send(ResetVillagerTradesPacket.INSTANCE);
            }
        ).bounds(buttonX, buttonY, 80, 20).build();
        
        // 使用 ScreenAccessor 来调用 protected 方法
        ((ScreenAccessor) screen).invokeAddRenderableWidget(resetButton);
    }
}

