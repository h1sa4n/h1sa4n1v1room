package com.room;

import org.bukkit.event.*;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.entity.Player;

public class RoomListener implements Listener {

    private final RoomPlugin plugin;

    public RoomListener(RoomPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        plugin.getRoomManager().handleDeath(e.getEntity());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        if (plugin.getRoomManager().isInRoom(p)) {
            plugin.getRoomManager().handleDeath(p);
        }
    }
}
