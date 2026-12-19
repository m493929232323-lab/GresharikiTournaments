package ru.greshariki.gareas;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GareaCommand implements CommandExecutor {

    private final GresharikiTournaments plugin;
    private final ArenaManager arenas;
    private final Map<UUID, Location[]> selection = new HashMap<>();

    public GareaCommand(GresharikiTournaments plugin, ArenaManager arenas) {
        this.plugin = plugin;
        this.arenas = arenas;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("\u00A7cТолько для игроков.");
            return true;
        }
        if (!p.hasPermission("greshariki.admin")) {
            p.sendMessage("\u00A7cНедостаточно прав.");
            return true;
        }
        if (args.length == 0) {
            p.sendMessage("\u00A7e/gareas pos1|pos2|create <имя> <тип>|list|info <имя>|delete <имя>");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "pos1" -> {
                selection.computeIfAbsent(p.getUniqueId(), k -> new Location[2])[0] = p.getLocation();
                p.sendMessage("\u00A7aТочка 1 установлена.");
            }
            case "pos2" -> {
                selection.computeIfAbsent(p.getUniqueId(), k -> new Location[2])[1] = p.getLocation();
                p.sendMessage("\u00A7aТочка 2 установлена.");
            }
            case "create" -> {
                if (args.length < 3) {
                    p.sendMessage("\u00A7c/gareas create <имя> <luckyblocks|lumberjack>");
                    return true;
                }
                Location[] sel = selection.get(p.getUniqueId());
                if (sel == null || sel[0] == null || sel[1] == null) {
                    p.sendMessage("\u00A7cСначала задай pos1 и pos2!");
                    return true;
                }
                Arena.Type type;
                try {
                    type = Arena.Type.valueOf(args[2].toUpperCase());
                } catch (IllegalArgumentException e) {
                    p.sendMessage("\u00A7cТип арены: luckyblocks или lumberjack.");
                    return true;
                }
                if (arenas.create(args[1], type, sel[0], sel[1])) {
                    p.sendMessage("\u00A7aАрена \u00A7f" + args[1].toLowerCase() + "\u00A7a создана!");
                } else {
                    p.sendMessage("\u00A7cАрена с таким именем уже есть.");
                }
            }
            case "list" -> {
                p.sendMessage("\u00A7eАрены:");
                for (Arena a : arenas.all()) {
                    p.sendMessage("\u00A7f- \u00A7b" + a.getName() + " \u00A77(" + a.getType() + ")");
                }
            }
            case "info" -> {
                if (args.length < 2) {
                    p.sendMessage("\u00A7c/gareas info <имя>");
                    return true;
                }
                Arena a = arenas.get(args[1]);
                if (a == null) {
                    p.sendMessage("\u00A7cАрена не найдена.");
                    return true;
                }
                p.sendMessage("\u00A7eАрена \u00A7b" + a.getName() + "\u00A7e, тип: \u00A7f" + a.getType());
            }
            case "delete" -> {
                if (args.length < 2) {
                    p.sendMessage("\u00A7c/gareas delete <имя>");
                    return true;
                }
                if (arenas.delete(args[1])) {
                    p.sendMessage("\u00A7aАрена удалена.");
                } else {
                    p.sendMessage("\u00A7cАрена не найдена.");
                }
            }
            default -> p.sendMessage("\u00A7e/gareas pos1|pos2|create <имя> <тип>|list|info <имя>|delete <имя>");
        }
        return true;
    }
}
