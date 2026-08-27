package com.opcraft.protectionsticks;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class CommandHandler implements CommandExecutor {

    private final ProtectionSticksPlugin plugin;

    public CommandHandler(ProtectionSticksPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used in-game.");
            return true;
        }
        if (!player.isOp()) {
            player.sendMessage(Component.text("Only OPs can use this command.", NamedTextColor.RED));
            return true;
        }

        switch (command.getName().toLowerCase()) {
            case "protectionstick" -> {
                player.getInventory().addItem(plugin.getStickUtil().createProtectionStick());
                player.sendMessage(Component.text("You received the Protection Stick.", NamedTextColor.GREEN));
            }
            case "unprotectionstick" -> {
                player.getInventory().addItem(plugin.getStickUtil().createUnprotectionStick());
                player.sendMessage(Component.text("You received the Unprotection Stick.", NamedTextColor.GREEN));
            }
            case "listprotections" -> {
                var regions = plugin.getRegionManager().getAll();
                if (regions.isEmpty()) {
                    player.sendMessage(Component.text("There are no protected areas.", NamedTextColor.YELLOW));
                } else {
                    player.sendMessage(Component.text("Protected areas (" + regions.size() + "):", NamedTextColor.GOLD));
                    for (Region r : regions) {
                        player.sendMessage(Component.text(
                                " - " + r.getName() + " in " + r.getWorldName()
                                        + " [" + r.getMinX() + "," + r.getMinY() + "," + r.getMinZ() + "] to ["
                                        + r.getMaxX() + "," + r.getMaxY() + "," + r.getMaxZ() + "] ("
                                        + r.blockCount() + " blocks)",
                                NamedTextColor.GRAY));
                    }
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
