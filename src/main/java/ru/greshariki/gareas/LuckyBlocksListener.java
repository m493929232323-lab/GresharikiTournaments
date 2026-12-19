package ru.greshariki.gareas;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class LuckyBlocksListener implements Listener {

    private final GresharikiTournaments plugin;
    private final ArenaManager arenas;
    private final Map<String, LuckyBlock> placed = new LinkedHashMap<>();
    private final Random random = new Random();

    private static class LuckyBlock {
        Arena arena;
        long placedAt;
    }

    public LuckyBlocksListener(GresharikiTournaments plugin, ArenaManager arenas) {
        this.plugin = plugin;
        this.arenas = arenas;
    }

    public void startSpawner() {
        int interval = Math.max(1, plugin.getConfig().getInt("luckyblocks.spawn-interval-seconds", 15));
        new BukkitRunnable() {
            @Override
            public void run() {
                tick();
            }
        }.runTaskTimer(plugin, 20L * interval, 20L * interval);
    }

    private void tick() {
        double spawnChance = plugin.getConfig().getDouble("luckyblocks.chance-to-spawn-per-interval", 0.5);
        int maxPer = plugin.getConfig().getInt("luckyblocks.max-blocks-per-arena", 10);
        long now = System.currentTimeMillis();
        long despawnMs = plugin.getConfig().getLong("luckyblocks.despawn-seconds", 300) * 1000L;

        Iterator<Map.Entry<String, LuckyBlock>> it = placed.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, LuckyBlock> e = it.next();
            if (now - e.getValue().placedAt > despawnMs) {
                removeBlock(e.getKey());
                it.remove();
            }
        }

        for (Arena a : arenas.byType(Arena.Type.LUCKYBLOCKS)) {
            int count = 0;
            for (LuckyBlock lb : placed.values()) {
                if (lb.arena == a) count++;
            }
            if (count >= maxPer) continue;
            if (random.nextDouble() > spawnChance) continue;

            Location loc = a.randomSpawnLocation(random);
            if (loc == null) continue;
            String mat = pickMaterial();
            if (mat == null) continue;

            loc.getBlock().setType(Material.valueOf(mat));
            LuckyBlock lb = new LuckyBlock();
            lb.arena = a;
            lb.placedAt = now;
            placed.put(key(loc), lb);
        }
    }

    private String pickMaterial() {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("luckyblocks.blocks");
        if (sec == null) return null;
        List<String> names = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0;
        for (String k : sec.getKeys(false)) {
            double c = sec.getDouble(k + ".chance", 0);
            if (c <= 0) continue;
            names.add(k);
            weights.add(c);
            total += c;
        }
        if (total <= 0) return null;
        double roll = random.nextDouble() * total;
        for (int i = 0; i < names.size(); i++) {
            roll -= weights.get(i);
            if (roll <= 0) return names.get(i);
        }
        return names.get(names.size() - 1);
    }

    private boolean isLucky(Material m) {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("luckyblocks.blocks");
        return sec != null && sec.contains(m.name());
    }

    // Ставить лаки-блоки можно где угодно: это обычные блоки.
    // Награду даёт только ломание блока, поставленного спавнером.
    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        if (!isLucky(e.getBlock().getType())) return;

        Location loc = e.getBlock().getLocation();
        if (!placed.containsKey(key(loc))) {
            // Блок поставлен игроком — ломается как обычный, без награды
            return;
        }

        // Блок от спавнера — выдаём награду
        placed.remove(key(loc));
        Player p = e.getPlayer();
        ConfigurationSection sec = plugin.getConfig()
                .getConfigurationSection("luckyblocks.blocks." + e.getBlock().getType().name());
        if (sec == null) return;

        double min = sec.getDouble("money-min", 0);
        double max = sec.getDouble("money-max", min);
        double money = min + random.nextDouble() * Math.max(0, max - min);

        if (plugin.getEconomy() != null && money > 0) {
            plugin.getEconomy().depositPlayer(p, money);
        }
        p.sendMessage("\u00A7aЛаки-блок! +\u00A7f" + String.format("%.0f", money) + "\u00A7a монет");

        for (String raw : sec.getStringList("commands")) {
            String[] parts = raw.split("\\|");
            String cmd = parts[0].trim();
            double chance = parts.length > 1 ? Double.parseDouble(parts[1].trim()) : 100.0;
            if (Math.random() * 100 < chance) {
                String finalCmd = cmd.replace("%player%", p.getName());
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd);
                p.sendMessage("\u00A76Тебе повезло! Выпала особая награда!");
            }
        }
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
    }

    /** Удалить все лаки-блоки арены (вызывается при удалении арены). */
    public void clearArena(Arena arena) {
        Iterator<Map.Entry<String, LuckyBlock>> it = placed.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, LuckyBlock> e = it.next();
            if (e.getValue().arena == arena) {
                removeBlock(e.getKey());
                it.remove();
            }
        }
    }

    private void removeBlock(String k) {
        try {
            String[] parts = k.split(";");
            var world = Bukkit.getWorld(parts[0]);
            if (world != null) {
                world.getBlockAt(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3])).setType(Material.AIR);
            }
        } catch (Exception ignored) {
        }
    }

    private String key(Location loc) {
        return loc.getWorld().getName() + ";" + loc.getBlockX() + ";" + loc.getBlockY() + ";" + loc.getBlockZ();
    }
}
