package com.example.politimdt;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * The police tablet: right-click in the air to pull up the MDT over chat.
 */
public class PoliceTabletItem extends Item {
    public PoliceTabletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            player.sendSystemMessage(Component.literal("=== Politi MDT ==="));
            player.sendSystemMessage(Component.literal("Badge: use /mdt lookup <player> to read a record."));
            player.sendSystemMessage(Component.literal("Radio: use /mdt bolo list for active BOLOs."));
            player.sendSystemMessage(Component.literal("Desk: use /mdt citation <player> <reason> (op)."));
            player.sendSystemMessage(Component.literal("Type /mdt help for all commands."));
        }
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }
}
