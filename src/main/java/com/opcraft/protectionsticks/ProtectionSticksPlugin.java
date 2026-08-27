package com.opcraft.protectionsticks;

import org.bukkit.plugin.java.JavaPlugin;

public class ProtectionSticksPlugin extends JavaPlugin {

    private StickUtil stickUtil;
    private RegionManager regionManager;

    @Override
    public void onEnable() {
        stickUtil = new StickUtil(this);
        regionManager = new RegionManager(this);
        regionManager.load();

        getServer().getPluginManager().registerEvents(new SelectionListener(this), this);
        getServer().getPluginManager().registerEvents(new ProtectionListener(this), this);

        getCommand("protectionstick").setExecutor(new CommandHandler(this));
        getCommand("unprotectionstick").setExecutor(new CommandHandler(this));
        getCommand("listprotections").setExecutor(new CommandHandler(this));

        getLogger().info("ProtectionSticks enabled with " + regionManager.getAll().size() + " protected area(s) loaded.");
    }

    @Override
    public void onDisable() {
        if (regionManager != null) {
            regionManager.save();
        }
    }

    public StickUtil getStickUtil() {
        return stickUtil;
    }

    public RegionManager getRegionManager() {
        return regionManager;
    }
}
