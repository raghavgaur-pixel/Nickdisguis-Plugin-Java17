
package com.raghavgaur;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class Nickdisguis extends JavaPlugin {

    private LuckPerms luckPerms;
    private final List<String> nicknames = Arrays.asList("Straferist","escx","bitxhhles","NERDYBOI","_n0tD1lan","DrACH_","daaante","a1yke","ShivamSi","MohmARA");

    @Override
    public void onEnable() {
        luckPerms = LuckPermsProvider.get();
        getLogger().info("Nickdisguis plugin enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (command.getName().equalsIgnoreCase("unnick")) {
            if (!player.hasPermission("rgnickplugin.nick")) {
                player.sendMessage(ChatColor.RED + "You don't have permission to use /unnick.");
                return true;
            }

            player.setDisplayName(player.getName());
            player.setPlayerListName(player.getName());
            player.sendMessage(ChatColor.YELLOW + "Nickname removed. You're back to your original name.");
            return true;
        }

        if (!command.getName().equalsIgnoreCase("nick")) return false;

        if (!player.hasPermission("rgnickplugin.nick")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to use /nick.");
            return true;
        }

        String selectedNick;
        String selectedRank;

        String playerGroup = getPlayerPrimaryGroup(player.getName());
        int playerWeight = getGroupWeight(playerGroup);

        if (playerWeight == -1) {
            player.sendMessage(ChatColor.RED + "Your group doesn't have a weight set.");
            return true;
        }

        if (args.length == 0) {
            selectedNick = getRandomNickname();
            List<String> lowerGroups = getLowerOrEqualGroups(playerWeight);
            if (lowerGroups.isEmpty()) {
                player.sendMessage(ChatColor.RED + "No lower rank available.");
                return true;
            }
            selectedRank = lowerGroups.get(new Random().nextInt(lowerGroups.size()));
        } else if (args.length == 2) {
            selectedNick = args[0];
            selectedRank = args[1].toLowerCase();
            int targetWeight = getGroupWeight(selectedRank);
            if (targetWeight == -1) {
                player.sendMessage(ChatColor.RED + "Unknown or unweighted rank: " + selectedRank);
                return true;
            }
            if (targetWeight > playerWeight) {
                player.sendMessage(ChatColor.RED + "You can't nick as a higher rank.");
                return true;
            }
        } else {
            player.sendMessage(ChatColor.RED + "Usage: /nick OR /nick <name> <rank>");
            return true;
        }

        String finalDisplay = ChatColor.GRAY + "[" + ChatColor.AQUA + capitalize(selectedRank) + ChatColor.GRAY + "] " + ChatColor.RESET + selectedNick;
        player.setDisplayName(finalDisplay);
        player.setPlayerListName(" "); // Hides from tab by setting to blank
        player.sendMessage(ChatColor.GREEN + "You are now nicked as: " + finalDisplay);
        return true;
    }

    private String getRandomNickname() {
        return nicknames.get(new Random().nextInt(nicknames.size()));
    }

    private String getPlayerPrimaryGroup(String playerName) {
        User user = luckPerms.getUserManager().getUser(playerName);
        return user != null ? user.getPrimaryGroup() : "default";
    }

    private int getGroupWeight(String groupName) {
        Group group = luckPerms.getGroupManager().getGroup(groupName.toLowerCase());
        if (group == null || !group.getWeight().isPresent()) return -1;
        return group.getWeight().getAsInt();
    }

    private List<String> getLowerOrEqualGroups(int maxWeight) {
        List<String> result = new ArrayList<>();
        for (Group group : luckPerms.getGroupManager().getLoadedGroups()) {
            if (group.getWeight().isPresent() && group.getWeight().getAsInt() <= maxWeight) {
                result.add(group.getName());
            }
        }
        return result;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
