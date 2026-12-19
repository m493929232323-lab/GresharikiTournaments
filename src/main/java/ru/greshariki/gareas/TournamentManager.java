package ru.greshariki.gareas;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class TournamentManager {

    private final GresharikiTournaments plugin;
    private boolean active = false;
    private Material ore;
    private long endAt;
    private BukkitTask endTask;
    private BukkitTask startTask;
    private final Map<UUID, Integer> counts = new HashMap<>();
    private final Random random = new Random();

    public TournamentManager(GresharikiTournaments plugin) {
        this.plugin = plugin;
    }

    /** Планирует следующий автостарт. Вызывается при включении плагина и после каждого турнира. */
    public void scheduleNext() {
        if (startTask != null) startTask.cancel();
        long interval = 20L * 60 * Math.max(1, plugin.getConfig().getInt("tournament.interval-minutes", 30));
        startTask = new BukkitRunnable() {
            @Override
            public void run() {
                start();
            }
        }.runTaskLater(plugin, interval);
    }

    /** Запуск турнира (автоматом или командой). */
    public boolean start() {
        if (active) return false;

        List<Material> ores = configOres();
        if (ores.isEmpty()) {
            plugin.getLogger().warning("Турнир: в конфиге нет руд (tournament.ores)!");
            return false;
        }
        ore = ores.get(random.nextInt(ores.size()));
        counts.clear();
        active = true;
        endAt = System.currentTimeMillis() + 20L * 60 * durationMinutes();

        Bukkit.broadcastMessage("\u00A76\u00A7l\u2692 ТУРНИР! \u2692\u00A7r \u00A7eКто наломает больше \u00A7b"
                + ruName(ore) + " \u00A7eза \u00A7f" + durationMinutes() + " минут\u00A7e — тот заберёт приз!");
        Bukkit.broadcastMessage("\u00A77Призы: \u00A7a1 место — \u00A7f" + reward(1) + "\u00A7a, 2 место — \u00A7f"
                + reward(2) + "\u00A7a, 3 место — \u00A7f" + reward(3) + "\u00A7a монет");

        endTask = new BukkitRunnable() {
            @Override
            public void run() {
                end();
            }
        }.runTaskLater(plugin, 20L * 60 * durationMinutes());
        return true;
    }

    /** Завершение и раздача призов. */
    public void end() {
        if (!active) return;
        active = false;
        if (endTask != null) endTask.cancel();

        List<Map.Entry<UUID, Integer>> top = new ArrayList<>(counts.entrySet());
        top.sort((a, b) -> b.getValue() - a.getValue());

        Bukkit.broadcastMessage("\u00A76\u00A7l\u2692 ТУРНИР ОКОНЧЕН! \u2692");
        if (top.isEmpty()) {
            Bukkit.broadcastMessage("\u00A77Никто не наломал ни одной руды... Повезёт в следующий раз!");
        } else {
            String[] medals = {"\u00A7e1.", "\u00A7f2.", "\u00A7c3."};
            double[] rewards = {reward(1), reward(2), reward(3)};
            Economy eco = plugin.getEconomy();
            for (int i = 0; i < top.size() && i < 3; i++) {
                OfflinePlayer op = Bukkit.getOfflinePlayer(top.get(i).getKey());
                String name = op.getName() != null ? op.getName() : "Игрок";
                Bukkit.broadcastMessage(medals[i] + " \u00A7b" + name + " \u00A7f— \u00A7e"
                        + top.get(i).getValue() + " руды \u00A7a(+\u00A7f" + String.format("%.0f", rewards[i]) + "\u00A7a)");
                if (eco != null && rewards[i] > 0) {
                    eco.depositPlayer(op, rewards[i]);
                }
            }
        }
        for (UUID id : counts.keySet()) {
            Player p = Bukkit.getPlayer(id);
            if (p != null && p.isOnline()) {
                p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
            }
        }
        scheduleNext();
    }

    /** Принудительная остановка (админ-команда), без призов. */
    public void stopSilently() {
        active = false;
        if (endTask != null) endTask.cancel();
        counts.clear();
        scheduleNext();
    }

    /** Учёт сломанного блока. Возвращает true, если блок турнирный. */
    public boolean countBreak(Player p, Material broken) {
        if (!active || !isTarget(broken)) return false;

        int minY = plugin.getConfig().getInt("tournament.count-only-below-y", -1000);
        if (minY > -1000 && p.getLocation().getBlockY() > minY) return false;

        int now = counts.merge(p.getUniqueId(), 1, Integer::sum);
        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        p.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                TextComponent.fromLegacyText(
                        "\u00A76Турнир \u00A7f" + ruName(ore) + " \u00A77| \u00A7eТвой счёт: \u00A7b" + now
                        + " \u00A77| \u00A7eВсего на сервере: \u00A7a" + total));
        return true;
    }

    public boolean isTarget(Material m) {
        if (!active || ore == null) return false;
        if (m == ore) return true;
        try {
            return Material.valueOf("DEEPSLATE_" + ore.name()) == m;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isActive() { return active; }
    public Material getOre() { return ore; }
    public int getCount(UUID id) { return counts.getOrDefault(id, 0); }
    public int getSecondsLeft() {
        return active ? (int) Math.max(0, (endAt - System.currentTimeMillis()) / 1000) : 0;
    }

    private List<Material> configOres() {
        List<Material> list = new ArrayList<>();
        for (String s : plugin.getConfig().getStringList("tournament.ores")) {
            try {
                list.add(Material.valueOf(s.toUpperCase()));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Турнир: неизвестная руда в конфиге — " + s);
            }
        }
        return list;
    }

    private int durationMinutes() {
        return Math.max(1, plugin.getConfig().getInt("tournament.duration-minutes", 10));
    }

    private double reward(int place) {
        return plugin.getConfig().getDouble("tournament.reward-" + place, 0);
    }

    /** Красивое название руды по-русски. */
    public static String ruName(Material m) {
        switch (m) {
            case COAL_ORE: return "уголь";
            case IRON_ORE: return "железо";
            case COPPER_ORE: return "медь";
            case LAPIS_ORE: return "лазурит";
            case GOLD_ORE: return "золото";
            case DIAMOND_ORE: return "алмазы";
            case REDSTONE_ORE: return "редстоун";
            case EMERALD_ORE: return "изумруды";
            default: return m.name().toLowerCase().replace("_", " ");
        }
    }
}
