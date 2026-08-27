package com.opcraft.protectionsticks;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;

/**
 * Loads, saves, and queries all protected regions.
 */
public class RegionManager {

    private final ProtectionSticksPlugin plugin;
    private final File file;
    private final List<Region> regions = new CopyOnWriteArrayList<>();
    private int counter = 0;

    public RegionManager(ProtectionSticksPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "regions.yml");
    }

    public void load() {
        regions.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        counter = cfg.getInt("counter", 0);
        ConfigurationSection sec = cfg.getConfigurationSection("regions");
        if (sec == null) {
            return;
        }
        for (String key : sec.getKeys(false)) {
            ConfigurationSection r = sec.getConfigurationSection(key);
            if (r == null) continue;
            String world = r.getString("world");
            int x1 = r.getInt("x1"), y1 = r.getInt("y1"), z1 = r.getInt("z1");
            int x2 = r.getInt("x2"), y2 = r.getInt("y2"), z2 = r.getInt("z2");
            regions.add(new Region(key, world, x1, y1, z1, x2, y2, z2));
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("counter", counter);
        for (Region r : regions) {
            String base = "regions." + r.getName();
            cfg.set(base + ".world", r.getWorldName());
            cfg.set(base + ".x1", r.getMinX());
            cfg.set(base + ".y1", r.getMinY());
            cfg.set(base + ".z1", r.getMinZ());
            cfg.set(base + ".x2", r.getMaxX());
            cfg.set(base + ".y2", r.getMaxY());
            cfg.set(base + ".z2", r.getMaxZ());
        }
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save regions.yml", e);
        }
    }

    /** Creates and stores a new region from two corner locations, then saves. */
    public Region createRegion(Location loc1, Location loc2) {
        counter++;
        String name = "protection-" + counter;
        Region region = new Region(
                name,
                loc1.getWorld().getName(),
                loc1.getBlockX(), loc1.getBlockY(), loc1.getBlockZ(),
                loc2.getBlockX(), loc2.getBlockY(), loc2.getBlockZ()
        );
        regions.add(region);
        save();
        return region;
    }

    /** Removes every region overlapping the given selection box. Returns how many were removed. */
    public int removeOverlapping(Location loc1, Location loc2) {
        String world = loc1.getWorld().getName();
        int x1 = loc1.getBlockX(), y1 = loc1.getBlockY(), z1 = loc1.getBlockZ();
        int x2 = loc2.getBlockX(), y2 = loc2.getBlockY(), z2 = loc2.getBlockZ();

        List<Region> toRemove = new ArrayList<>();
        for (Region r : regions) {
            if (r.overlaps(world, x1, y1, z1, x2, y2, z2)) {
                toRemove.add(r);
            }
        }
        regions.removeAll(toRemove);
        if (!toRemove.isEmpty()) {
            save();
        }
        return toRemove.size();
    }

    public boolean isProtected(Location loc) {
        return findRegion(loc) != null;
    }

    public Region findRegion(Location loc) {
        for (Region r : regions) {
            if (r.contains(loc)) {
                return r;
            }
        }
        return null;
    }

    public List<Region> getAll() {
        return regions;
    }
}
