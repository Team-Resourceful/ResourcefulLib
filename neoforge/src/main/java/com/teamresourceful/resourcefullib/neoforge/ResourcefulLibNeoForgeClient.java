package com.teamresourceful.resourcefullib.neoforge;

import com.teamresourceful.resourcefullib.ResourcefulLib;
import com.teamresourceful.resourcefullib.client.highlights.HighlightHandler;
import com.teamresourceful.resourcefullib.client.sysinfo.SystemInfo;
import com.teamresourceful.resourcefullib.common.ApiProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = ResourcefulLib.MOD_ID, dist = Dist.CLIENT)
public class ResourcefulLibNeoForgeClient {

    public ResourcefulLibNeoForgeClient(IEventBus bus) {
        NeoForgeResourcePackHandler.load();
        NeoForge.EVENT_BUS.addListener(ResourcefulLibNeoForgeClient::onHighlight);
        NeoForge.EVENT_BUS.addListener(ResourcefulLibNeoForgeClient::onClientCommandRegister);
        bus.addListener(ResourcefulLibNeoForgeClient::onClientReloadListeners);
        bus.addListener(NeoForgeResourcePackHandler::onRegisterPackFinders);

        ApiProxy.setInstance(NeoForgeClientApiProxy.INSTANCE);
    }

    public static void onClientReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(ResourcefulLib.MOD_ID, "highlights"), new HighlightHandler());
    }

    public static void onHighlight(ExtractBlockOutlineRenderStateEvent event) {
        final var pos = event.getBlockPos();
        final var state = HighlightHandler.extractState(event.getLevel(), pos, event.getBlockState());

        if (state == null) return;

        event.addCustomRenderer((outlineState, collector, stack, levelState) -> {
            if (outlineState.highContrast()) {
                HighlightHandler.onBlockHighlight(
                        event.getCamera().position(),
                        stack,
                        pos,
                        state,
                        collector,
                        RenderTypes.lines(),
                        CommonColors.BLACK,
                        7f
                );
            }

            return HighlightHandler.onBlockHighlight(
                    event.getCamera().position(),
                    stack,
                    pos,
                    state,
                    collector,
                    RenderTypes.lines(),
                    outlineState.highContrast() ? CommonColors.HIGH_CONTRAST_DIAMOND : ARGB.color(102, CommonColors.BLACK),
                    Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth
            );
        });
    }

    public static void onClientCommandRegister(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("rlib")
                .then(Commands.literal("info")
                        .executes(context -> {
                            String info = SystemInfo.buildForDiscord();
                            Minecraft.getInstance().keyboardHandler.setClipboard(info);
                            context.getSource().sendSystemMessage(Component.literal("[Resourceful Lib]: Info copied to clipboard!"));
                            return 1;
                        })
                ));
    }

}
