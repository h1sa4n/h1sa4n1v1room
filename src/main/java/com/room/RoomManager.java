package com.room;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class RoomManager {

    private final RoomPlugin plugin;
    private final Map<String, UUID> roomPlayer1 = new HashMap<>();
    private final Map<String, UUID> roomPlayer2 = new HashMap<>();
    private final Map<String, Boolean> roomActive = new HashMap<>();
    private final Map<String, List<Location>> roomDoorBlocks = new HashMap<>();

    public RoomManager(RoomPlugin plugin) {
        this.plugin = plugin;
    }

    public void addPlayerToRoom(String roomName, Player player) {
        if (!roomPlayer1.containsKey(roomName)) {
            roomPlayer1.put(roomName, player.getUniqueId());
            player.sendMessage("§aYou entered room §e" + roomName + "§a! Waiting for opponent...");
        } else if (!roomPlayer2.containsKey(roomName)) {
            if (roomPlayer1.get(roomName).equals(player.getUniqueId())) {
                player.sendMessage("§cYou are already in this room!");
                return;
            }
            roomPlayer2.put(roomName, player.getUniqueId());
            startRoom(roomName);
        } else {
            player.sendMessage("§cRoom §e" + roomName + " §cis full!");
        }
    }

    public void startRoom(String roomName) {
        Player p1 = Bukkit.getPlayer(roomPlayer1.get(roomName));
        Player p2 = Bukkit.getPlayer(roomPlayer2.get(roomName));
        if (p1 == null || p2 == null) return;

        roomActive.put(roomName, true);

        // Spawn noktalarına ışınla
        Location spawn1 = getLocation(roomName, "spawn1");
        Location spawn2 = getLocation(roomName, "spawn2");
        if (spawn1 != null) p1.teleport(spawn1);
        if (spawn2 != null) p2.teleport(spawn2);

        p1.sendMessage("§6⚔ Duel starting against §e" + p2.getName() + "§6!");
        p2.sendMessage("§6⚔ Duel starting against §e" + p1.getName() + "§6!");

        // Kapıları animasyonlu kapat
        closeDoors(roomName);
    }

    public void closeDoors(String roomName) {
        List<Location> doors = getDoorLocations(roomName);
        if (doors.isEmpty()) return;

        List<Material> savedMaterials = new ArrayList<>();
        for (Location loc : doors) {
            savedMaterials.add(loc.getBlock().getType());
        }
        roomDoorBlocks.put(roomName, doors);

        // Kapıları teker teker kapat (animasyon)
        for (int i = 0; i < doors.size(); i++) {
            final Location loc = doors.get(i);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                loc.getBlock().setType(Material.IRON_BLOCK);
                loc.getWorld().playSound(loc, Sound.BLOCK_IRON_DOOR_CLOSE, 1f, 1f);
            }, i * 2L);
        }
    }

    public void openDoors(String roomName) {
        List<Location> doors = roomDoorBlocks.getOrDefault(roomName, new ArrayList<>());
        for (int i = 0; i < doors.size(); i++) {
            final Location loc = doors.get(i);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                loc.getBlock().setType(Material.AIR);
                loc.getWorld().playSound(loc, Sound.BLOCK_IRON_DOOR_OPEN, 1f, 1f);
            }, i * 2L);
        }
        roomDoorBlocks.remove(roomName);
    }

    public void handleDeath(Player loser) {
        String roomName = getPlayerRoom(loser);
        if (roomName == null) return;

        Player winner = null;
        UUID p1id = roomPlayer1.get(roomName);
        UUID p2id = roomPlayer2.get(roomName);

        if (p1id != null && !p1id.equals(loser.getUniqueId())) {
            winner = Bukkit.getPlayer(p1id);
        } else if (p2id != null && !p2id.equals(loser.getUniqueId())) {
            winner = Bukkit.getPlayer(p2id);
        }

        endRoom(roomName, winner, loser);
    }

    public void endRoom(String roomName, Player winner, Player loser) {
        openDoors(roomName);
        roomActive.remove(roomName);
        roomPlayer1.remove(roomName);
        roomPlayer2.remove(roomName);

        if (winner != null) {
            Bukkit.broadcastMessage("§7[Room] §6" + winner.getName() + " §7defeated §c" + loser.getName() + "§7 in room §e" + roomName + "§7!");
        }
    }

    public void closeAllRooms() {
        for (String roomName : new HashSet<>(roomActive.keySet())) {
            openDoors(roomName);
        }
        roomActive.clear();
        roomPlayer1.clear();
        roomPlayer2.clear();
    }

    public String getPlayerRoom(Player player) {
        for (Map.Entry<String, UUID> e : roomPlayer1.entrySet()) {
            if (e.getValue().equals(player.getUniqueId())) return e.getKey();
        }
        for (Map.Entry<String, UUID> e : roomPlayer2.entrySet()) {
            if (e.getValue().equals(player.getUniqueId())) return e.getKey();
        }
        return null;
    }

    public boolean isInRoom(Player player) {
        return getPlayerRoom(player) != null;
    }

    public void setLocation(String roomName, String key, Location loc) {
        String path = "rooms." + roomName + "." + key;
        FileConfiguration config = plugin.getConfig();
        config.set(path + ".world", loc.getWorld().getName());
        config.set(path + ".x", loc.getX());
        config.set(path + ".y", loc.getY());
        config.set(path + ".z", loc.getZ());
        config.set(path + ".yaw", loc.getYaw());
        config.set(path + ".pitch", loc.getPitch());
        plugin.saveConfig();
    }

    public Location getLocation(String roomName, String key) {
        String path = "rooms." + roomName + "." + key;
        FileConfiguration config = plugin.getConfig();
        if (!config.contains(path)) return null;
        World world = Bukkit.getWorld(config.getString(path + ".world"));
        if (world == null) return null;
        return new Location(world,
            config.getDouble(path + ".x"),
            config.getDouble(path + ".y"),
            config.getDouble(path + ".z"),
            (float) config.getDouble(path + ".yaw"),
            (float) config.getDouble(path + ".pitch"));
    }

    public void addDoor(String roomName, Location loc) {
        FileConfiguration config = plugin.getConfig();
        List<Map<?, ?>> doors = (List<Map<?, ?>>) config.getList("rooms." + roomName + ".doors", new ArrayList<>());
        Map<String, Object> door = new HashMap<>();
        door.put("world", loc.getWorld().getName());
        door.put("x", loc.getBlockX());
        door.put("y", loc.getBlockY());
        door.put("z", loc.getBlockZ());
        doors.add(door);
        config.set("rooms." + roomName + ".doors", doors);
        plugin.saveConfig();
    }

    public List<Location> getDoorLocations(String roomName) {
        FileConfiguration config = plugin.getConfig();
        List<Location> locs = new ArrayList<>();
        List<Map<?, ?>> doors = config.getMapList("rooms." + roomName + ".doors");
        for (Map<?, ?> door : doors) {
            World world = Bukkit.getWorld((String) door.get("world"));
            if (world == null) continue;
            int x = (int) door.get("x");
            int y = (int) door.get("y");
            int z = (int) door.get("z");
            locs.add(new Location(world, x, y, z));
        }
        return locs;
    }

    public List<String> getRoomList() {
        FileConfiguration config = plugin.getConfig();
        if (!config.contains("rooms")) return new ArrayList<>();
        return new ArrayList<>(config.getConfigurationSection("rooms").getKeys(false));
    }
}
