package com.teamresourceful.resourcefullib.common.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

class MenuContentHelperServiceNeoForgeImpl implements MenuContentHelperService {
    @Override
    public <T extends AbstractContainerMenu, C extends MenuContent<C>> MenuType<T> create(MenuContentHelper.MenuFactory<T, C> factory, MenuContentSerializer<C> serializer) {
        return IMenuTypeExtension.create((id, inventory, data) -> {
            if (serializer != null) {
                return factory.create(id, inventory, Optional.ofNullable(serializer.from(data)));
            }
            return factory.create(id, inventory, Optional.empty());
        });
    }

    @Override
    public <C extends MenuContent<C>> void open(ServerPlayer player, ContentMenuProvider<C> provider) {
        player.openMenu(new Provider<>(provider));
    }

    private record Provider<C extends MenuContent<C>>(ContentMenuProvider<C> provider) implements MenuProvider {
        @Override
        public @NotNull Component getDisplayName() {
            return provider.getDisplayName();
        }

        @Nullable
        @Override
        public AbstractContainerMenu createMenu(int i, @NotNull Inventory arg, @NotNull Player arg2) {
            return provider.createMenu(i, arg, arg2);
        }

        @Override
        public boolean shouldTriggerClientSideContainerClosingOnOpen() {
            return provider.resetMouseOnOpen();
        }

        @Override
        public void writeClientSideData(@NonNull ServerPlayer player, @NonNull AbstractContainerMenu menu, @NonNull RegistryFriendlyByteBuf buffer) {
            C content = provider.createContent(player);
            if (content != null) {
                content.serializer().to(buffer, content);
            }
        }
    }
}
