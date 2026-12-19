package ru.greshariki.gareas;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class Arena {

    public enum Type { LUMBERJACK, LUCKYBLOCKS }

    private final String name;
    private final Type type;
    private final String world;
    private final int minX, minY, minZ, maxX, maxY, maxZ;

    public Arena(String name, Type type, String world, Location a, Location b) {
        this.name = name;
        this.type = type;
        this.world = world;
        this.minX = Math.min(a.getBlockX(), b.getBlockX());
        this.minY = Math.min(a.getBlockY(), b.getBlockY());
        this.minZ = Math.min(a.getBlockZ(), b.getBlockZ());
        this.maxX = Math.max(a.getBlockX(), b.getBlockX());
        this.maxY = Math.max(a.getBlockY(), b.getBlockY());
        this.maxZ = Math.max(a.getBlockZ(), b.getBlockZ());
    }

    public String getName() { return name; }
    public Type getType() { return type; }

    public boolean contains(Location loc) {
        if (loc.getWorld() == null || !loc.getWorld().getName().equals(world)) return false;
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    /** Случайная точка на земле внутри арены (для спавна лаки-блоков). */
    public Location randomSpawnLocation(Random r) {
        World w = Bukkit.getWorld(world);
        if (w == null) return null;
        for (int attempt = 0; attempt < 10; attempt++) {
            int x = minX + r.nextInt(Math.max(1, maxX - minX + 1));
            int z = minZ + r.nextInt(Math.max(1, maxZ - minZ + 1));
            for (int y = maxY; y >= minY; y--) {
                Block b = w.getBlockAt(x, y, z);
                if (!b.getType().isAir()) {
                    Block above = w.getBlockAt(x, y + 1, z);
                    if (above.getType().isAir() && y + 1 <= maxY) {
                        return above.getLocation();
                    }
                    break;
                }
            }
        }
        Bukkit.getLogger().warning(
                "[GresharikiTournaments] Арена '" + name + "': не найдено место для спавна лаки-блока. " +
                "Проверь границы региона (нужен воздух над землёй).");
        return null;
    }

    public Map<String, Object> serialize() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", type.name());
        map.put("world", world);
        map.put("pos1", minX + ";" + minY + ";" + minZ);
        map.put("pos2", maxX + ";" + maxY + ";" + maxZ);
        return map;
    }

    public static Arena deserialize(String name, ConfigurationSection sec) {
        Type t = Type.valueOf(sec.getString("type", "LUCKYBLOCKS").toUpperCase());
        String w = sec.getString("world", "world");
        int[] p1 = parsePos(sec.getString("pos1", "0;0;0"));
        int[] p2 = parsePos(sec.getString("pos2", "0;0;0"));
        World world = Bukkit.getWorld(w);
        Location l1 = new Location(world, p1[0], p1[1], p1[2]);
        Location l2 = new Location(world, p2[0], p2[1], p2[2]);
        return new Arena(name, t, w, l1, l2);
    }

    private static int[] parsePos(String s) {
        String[] parts = s.split(";");
        return new int[]{
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2])
        };
    }
}
