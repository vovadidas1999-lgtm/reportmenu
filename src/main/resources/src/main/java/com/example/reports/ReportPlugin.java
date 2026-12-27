package com.example.reports;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReportPlugin extends JavaPlugin implements Listener {

    private static class ReportEntry {
        final String reporter;
        final String target;
        final String reason;

        ReportEntry(String reporter, String target, String reason) {
            this.reporter = reporter;
            this.target = target;
            this.reason = reason;
        }
    }

    private final List<ReportEntry> reports = new ArrayList<>();
    private static final String MENU_TITLE = ChatColor.DARK_RED + "Репорты игроков";

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("report")) {
            return false;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Команду могут использовать только игроки.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Используй: /report <ник> <причина>");
            if (player.hasPermission("reports.admin")) {
                player.sendMessage(ChatColor.YELLOW + "Меню для админа: /report menu");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("menu")) {
            if (!player.hasPermission("reports.admin")) {
                player.sendMessage(ChatColor.RED + "Нет прав для просмотра меню.");
                return true;
            }
            openMenu(player);
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Напиши ник и причину: /report <ник> <причина>");
            return true;
        }

        String target = args[0];
        String reason = String.join(" ", Arrays.copyOfRange(args, 1, args.length));

        reports.add(new ReportEntry(player.getName(), target, reason));
        player.sendMessage(ChatColor.GREEN + "Репорт на " + ChatColor.WHITE + target + ChatColor.GREEN + " отправлен!");

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.hasPermission("reports.admin")) {
                p.sendMessage(ChatColor.RED + "[Репорт] " + ChatColor.YELLOW + player.getName()
                        + ChatColor.GRAY + " -> " + ChatColor.RED + target
                        + ChatColor.GRAY + ": " + ChatColor.WHITE + reason);
            }
        }

        return true;
    }

    private void openMenu(Player admin) {
        int size = Math.max(9, Math.min(54, ((reports.size() + 8) / 9) * 9));
        Inventory inv = Bukkit.createInventory(null, size, MENU_TITLE);

        for (int i = 0; i < reports.size() && i < size; i++) {
            ReportEntry r = reports.get(i);
            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.RED + "Нарушитель: " + ChatColor.WHITE + r.target);
                meta.setLore(Arrays.asList(
                        ChatColor.GRAY + "От кого: " + ChatColor.YELLOW + r.reporter,
                        ChatColor.GRAY + "Причина: " + ChatColor.WHITE + r.reason
                ));
                item.setItemMeta(meta);
            }
            inv.setItem(i, item);
        }

        admin.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getView().getTitle().equals(MENU_TITLE)) {
            e.setCancelled(true);
        }
    }
}
