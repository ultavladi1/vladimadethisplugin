package com.opcraft.protectionsticks;

import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Iterator;
import java.util.List;

/**
 * Enforces protection rules inside protected regions:
 * - Non-OPs cannot break or place blocks.
 * - Non-OPs CAN harvest fully-grown crops, kill animals, and open chests (untouched here,
 *   since chest interaction is not restricted by default).
 * - OPs bypass everything.
 * - Bonus: explosions don't destroy blocks in protected regions, and PvP damage is blocked there.
 */
public class ProtectionListener implements Listener {

    private final RegionManager regionManager;

    public ProtectionListener(ProtectionSticksPlugin plugin) {
        this.regionManager = plugin.getRegionManager();
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.isOp()) {
            return;
        }
        Block block = event.getBlock();
        if (!regionManager.isProtected(block.getLocation())) {
            return;
        }

        if (isHarvestableCrop(block)) {
            // Allowed: taking fully-grown crops.
            return;
        }

        event.setCancelled(true);
        player.sendMessage(Component.text("This area is protected. You can't break blocks here.", NamedTextColor.RED));
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (player.isOp()) {
            return;
        }
        if (!regionManager.isProtected(event.getBlock().getLocation())) {
            return;
        }
        event.setCancelled(true);
        player.sendMessage(Component.text("This area is protected. You can't place blocks here.", NamedTextColor.RED));
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) {
            return;
        }
        if (attacker.isOp()) {
            return;
        }
        Entity victim = event.getEntity();
        if (!regionManager.isProtected(victim.getLocation())) {
            return;
        }

        // Allowed: killing animals for food/farming.
        if (victim instanceof Animals) {
            return;
        }

        // Block PvP damage in protected areas (spawn protection).
        if (victim instanceof Player) {
            event.setCancelled(true);
            attacker.sendMessage(Component.text("PvP is disabled in this protected area.", NamedTextColor.RED));
        }
        // Other entities (hostile mobs, etc.) are left unrestricted.
    }

    @EventHandler
    public void onExplode(EntityExplodeEvent event) {
        List<Block> blocks = event.blockList();
        Iterator<Block> iterator = blocks.iterator();
        while (iterator.hasNext()) {
            Block block = iterator.next();
            if (regionManager.isProtected(block.getLocation())) {
                iterator.remove();
            }
        }
    }

    private boolean isHarvestableCrop(Block block) {
        if (!(block.getBlockData() instanceof Ageable ageable)) {
            return false;
        }
        return ageable.getAge() >= ageable.getMaximumAge();
    }
}
