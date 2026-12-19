package ru.greshariki.gareas;

import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ArenaManager {

    private final GresharikiTournaments plugin;
    private final Map<String, Arena> arenas = new LinkedHashMap<>();

    public ArenaManager(GresharikiTournaments plugin) {
        this.plugin = plugin;
    }

    public void load() {
        arenas.clear();
        File f = new File(plugin.getDataFolder(), "arenas.yml");
        if (!f.exists()) return;
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(f);
        var sec = yml.getConfigurationSection("arenas");
        if (sec == null) return;
        for (String name : sec.getKeys(false)) {
            try {
                Arena a = Arena.deserialize(name, sec.getConfigurationSection(name));
                arenas.put(a.getName(), a);
            } catch (Exception ex) {
                plugin.getLogger().warning("Не удалось загрузить арену " + name + ": " + ex.getMessage());
            }
        }
        plugin.getLogger().info("Загружено арен: " + arenas.size());
    }

    public void save() {
        YamlConfiguration yml = new YamlConfiguration();
        for (Arena a : arenas.values()) {
            yml.createSection("arenas." + a.getName(), a.serialize());
        }
        try {
            yml.save(new File(plugin.getDataFolder(), "arenas.yml"));
        } catch (IOException ex) {
            plugin.getLogger().warning("Не удалось сохранить arenas.yml: " + ex.getMessage());
        }
    }

    public boolean create(String name, Arena.Type type, Location pos1, Location pos2) {
        if (arenas.containsKey(name.toLowerCase())) return false;
        Arena a = new Arena(name.toLowerCase(), type, pos1.getWorld().getName(), pos1, pos2);
        arenas.put(a.getName(), a);
        save();
        return true;
    }

    public boolean delete(String name) {
        Arena a = arenas.remove(name.toLowerCase());
        if (a == null) return false;
        plugin.getLuckyBlocks().clearArena(a);
        save();
        return true;
    }

    public Arena at(Location loc) {
        for (Arena a : arenas.values()) {
            if (a.contains(loc)) return a;
        }
        return null;
    }

    public List<Arena> byType(Arena.Type type) {
        List<Arena> list = new ArrayList<>();
        for (Arena a : arenas.values()) {
            if (a.getType() == type) list.add(a);
        }
        return list;
    }

    public Arena get(String name) { return arenas.get(name.toLowerCase()); }
    public Collection<Arena> all() { return arenas.values(); }
}
