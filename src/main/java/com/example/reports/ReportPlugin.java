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
    private static final String MENU_TITLE = ChatColor.DARK_RED + "Активные репорты";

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
            sender.sendMessage("Команду может использовать только игрок.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Использование: /report <ник> <причина>");
            if (player.hasPermission("reports.admin")) {
                player.sendMessage(ChatColor.YELLOW + "Меню для админа: /report menu");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("menu")) {
            if (!player.hasPermission("reports.admin")) {
                player.sendMessage(ChatColor.RED + "Нет прав для просмотра меню репортов.");
                return true;
            }
            openReportMenu(player);
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Укажи ник игрока и причину: /report <ник> <причина>");
            return true;
        }

        String target = args[0];
        String reason = String.join(" ", Arrays.copyOfRange(args, 1, args.length));

        reports.add(new ReportEntry(player.getName(), target, reason));
        player.sendMessage(ChatColor.GREEN + "Репорт на игрока " + ChatColor.WHITE + target
                + ChatColor.GREEN + " отправлен! Причина: " + ChatColor.WHITE + reason);

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission("reports.admin")) {
                online.sendMessage(ChatColor.RED + "[Репорт] " + ChatColor.YELLOW + player.getName()
                        + ChatColor.GRAY + " -> " + ChatColor.RED + target
                        + ChatColor.GRAY + ": " + ChatColor.WHITE + reason);
            }
        }

        return true;
    }

    private void openReportMenu(Player admin) {
        int size = Math.max(9, Math.min(54, ((reports.size() + 8) / 9) * 9));
        Inventory menu = Bukkit.createInventory(null, size, MENU_TITLE);

        for (int i = 0; i < reports.size() && i < size; i++) {
            ReportEntry entry = reports.get(i);
            ItemStack paper = new ItemStack(Material.PAPER);
            ItemMeta meta = paper.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.RED + "Игрок: " + ChatColor.WHITE + entry.target);
                meta.setLore(Arrays.asList(
                        ChatColor.GRAY + "Отправитель: " + ChatColor.YELLOW + entry.reporter,
                        ChatColor.GRAY + "Причина: " + ChatColor.WHITE + entry.reason
                ));
                paper.setItemMeta(meta);
            }
            menu.setItem(i, paper);
        }

        admin.openInventory(menu);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals(MENU_TITLE)) {
            event.setCancelled(true);
        }
    }
}
