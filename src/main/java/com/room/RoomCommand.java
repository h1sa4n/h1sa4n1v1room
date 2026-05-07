package com.room;

import org.bukkit.command.*;
import java.util.List;
import org.bukkit.entity.Player;

public class RoomCommand implements CommandExecutor {

    private final RoomPlugin plugin;

    public RoomCommand(RoomPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("roomplugin.admin")) {
            player.sendMessage("§cNo permission.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("§7--- §6Room Plugin §7---");
            player.sendMessage("§f/room setspawn1 <room> §7- Set spawn 1");
            player.sendMessage("§f/room setspawn2 <room> §7- Set spawn 2");
            player.sendMessage("§f/room adddoor <room> §7- Add door block");
            player.sendMessage("§f/room list §7- List all rooms");
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "setspawn1":
            case "setspawn2": {
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /room " + args[0] + " <roomname>");
                    return true;
                }
                String roomName = args[1].toLowerCase();
                String key = args[0].toLowerCase();
                plugin.getRoomManager().setLocation(roomName, key, player.getLocation());
                player.sendMessage("§a" + key + " set for room §e" + roomName + "§a!");
                break;
            }

            case "adddoor": {
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /room adddoor <roomname>");
                    return true;
                }
                String roomName = args[1].toLowerCase();
                plugin.getRoomManager().addDoor(roomName, player.getLocation());
                player.sendMessage("§aDoor block added to room §e" + roomName + "§a!");
                break;
            }

            case "list": {
                List<String> rooms = plugin.getRoomManager().getRoomList();
                if (rooms.isEmpty()) {
                    player.sendMessage("§cNo rooms set yet.");
                } else {
                    player.sendMessage("§aRooms: §f" + String.join("§7, §f", rooms));
                }
                break;
            }

            default:
                player.sendMessage("§cUnknown command. Type /room for help.");
                break;
        }
        return true;
    }
}
