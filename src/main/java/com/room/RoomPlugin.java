package com.room;

import org.bukkit.plugin.java.JavaPlugin;

public class RoomPlugin extends JavaPlugin {

    private static RoomPlugin instance;
    private RoomManager roomManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        roomManager = new RoomManager(this);
        getCommand("room").setExecutor(new RoomCommand(this));
        getServer().getPluginManager().registerEvents(new RoomListener(this), this);
        getLogger().info("RoomPlugin enabled!");
    }

    @Override
    public void onDisable() {
        roomManager.closeAllRooms();
        getLogger().info("RoomPlugin disabled!");
    }

    public static RoomPlugin getInstance() { return instance; }
    public RoomManager getRoomManager() { return roomManager; }
}
