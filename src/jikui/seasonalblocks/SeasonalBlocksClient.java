package jikui.seasonalblocks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

/** 入口：启动时按日期/配置应用外观，并在暂停菜单挂一个入口按钮。 */
public class SeasonalBlocksClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> VariantManager.applyOnStartup());

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof PauseScreen) {
                Button entry = Button.builder(
                        Component.translatable("seasonalblocks.pause_button"),
                        b -> client.setScreenAndShow(new BlocksScreen()))
                        .bounds(6, scaledHeight - 50, 120, 20)
                        .build();
                Screens.getWidgets(screen).add(entry);
            }
        });
    }
}
