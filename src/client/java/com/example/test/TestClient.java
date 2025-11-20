package com.example.test;

import com.example.test.network.ResetVillagerTradesPacket;
import net.fabricmc.api.ClientModInitializer;

public class TestClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// 注册客户端 C2S 自定义数据包类型，确保发送按钮可用
		ResetVillagerTradesPacket.register();
	}
}