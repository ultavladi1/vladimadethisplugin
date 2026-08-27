package com.opcraft.protectionsticks;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles clicks with the Protection/Unprotection sticks to select two corners
 * and then create or remove a protected region.
 */
public class SelectionListener implements Listener {

    private final ProtectionSticksPlugin plugin;
    private final StickUtil stickUtil;
    private final RegionManager regionManager;

    // Per-player, per-stick-type first corner selection
    private final Map<UUID, Location> protectPos1 = new HashMap<>();
    private final Map<UUID, Location> unprotectPos1 = new HashMap<>();

    public SelectionListener(ProtectionSticksPlugin plugin) {
        this.plugin = plugin;
        this.stickUtil = plugin.getStickUtil();
        this.regionManager = plugin.getRegionManager();
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        String type = stickUtil.getStickType(event.getItem());
        if (type == null) {
            return; // not one of our sticks, ignore
        }

        // Only OPs may use these sticks, even if one somehow ends up in a non-op's hands.
        if (!player.isOp()) {
            player.sendMessage(Component.text("Only OPs can use this item.", NamedTextColor.RED));
            event.setCancelled(true);
            return;
        }

        if (event.getClickedBlock() == null) {
            return;
        }

        Action action = event.getAction();
        // Prevent the stick from actually breaking/interacting with the block.
        event.setCancelled(true);

        Location clicked = event.getClickedBlock().getLocation();

        if (type.equals(StickUtil.PROTECTION_STICK)) {
            handleProtectionClick(player, action, clicked);
        } else if (type.equals(StickUtil.UNPROTECTION_STICK)) {
            handleUnprotectionClick(player, action, clicked);
        }
    }

    private void handleProtectionClick(Player player, Action action, Location clicked) {
        if (action == Action.LEFT_CLICK_BLOCK) {
            protectPos1.put(player.getUniqueId(), clicked);
            player.sendMessage(Component.text(
                    "Corner 1 set at " + fmt(clicked) + ". Right-click the other corner to protect the area.",
                    NamedTextColor.GREEN));
        } else if (action == Action.RIGHT_CLICK_BLOCK) {
            Location pos1 = protectPos1.get(player.getUniqueId());
            if (pos1 == null) {
                player.sendMessage(Component.text(
                        "Left-click a block first to set corner 1.", NamedTextColor.YELLOW));
                return;
            }
            if (pos1.getWorld() == null || !pos1.getWorld().equals(clicked.getWorld())) {
                player.sendMessage(Component.text(
                        "Both corners must be in the same world. Selection reset.", NamedTextColor.RED));
                protectPos1.remove(player.getUniqueId());
                return;
            }
            Region region = regionManager.createRegion(pos1, clicked);
            protectPos1.remove(player.getUniqueId());
            player.sendMessage(Component.text(
                    "Protected area '" + region.getName() + "' created (" + region.blockCount() + " blocks).",
                    NamedTextColor.GREEN));
        }
    }

    private void handleUnprotectionClick(Player player, Action action, Location clicked) {
        if (action == Action.LEFT_CLICK_BLOCK) {
            unprotectPos1.put(player.getUniqueId(), clicked);
            player.sendMessage(Component.text(
                    "Corner 1 set at " + fmt(clicked) + ". Right-click the other corner to unprotect the area.",
                    NamedTextColor.RED));
        } else if (action == Action.RIGHT_CLICK_BLOCK) {
            Location pos1 = unprotectPos1.get(player.getUniqueId());
            if (pos1 == null) {
                player.sendMessage(Component.text(
                        "Left-click a block first to set corner 1.", NamedTextColor.YELLOW));
                return;
            }
            if (pos1.getWorld() == null || !pos1.getWorld().equals(clicked.getWorld())) {
                player.sendMessage(Component.text(
                        "Both corners must be in the same world. Selection reset.", NamedTextColor.RED));
                unprotectPos1.remove(player.getUniqueId());
                return;
            }
            int removed = regionManager.removeOverlapping(pos1, clicked);
            unprotectPos1.remove(player.getUniqueId());
            if (removed > 0) {
                player.sendMessage(Component.text(
                        "Removed " + removed + " protected area(s) overlapping that selection.",
                        NamedTextColor.GREEN));
            } else {
                player.sendMessage(Component.text(
                        "No protected areas found in that selection.", NamedTextColor.YELLOW));
            }
        }
    }

    private String fmt(Location loc) {
        return loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ();
    }
}
