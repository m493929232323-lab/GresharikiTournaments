package ru.greshariki.gareas;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class TournamentCommand implements CommandExecutor, TabCompleter {

    private final TournamentManager tournaments;

    public TournamentCommand(TournamentManager tournaments) {
        this.tournaments = tournaments;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sendStatus(sender);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "start":
                if (!sender.hasPermission("greshariki.admin")) {
                    sender.sendMessage("\u00A7cТолько админ может запускать турнир вручную.");
                    return true;
                }
                if (tournaments.isActive()) {
                    sender.sendMessage("\u00A7cТурнир уже идёт!");
                } else if (tournaments.start()) {
                    sender.sendMessage("\u00A7aТурнир запущен!");
                } else {
                    sender.sendMessage("\u00A7cНе удалось запустить турнир — проверь конфиг.");
                }
                return true;
            case "stop":
                if (!sender.hasPermission("greshariki.admin")) {
                    sender.sendMessage("\u00A7cТолько админ может остановить турнир.");
                    return true;
                }
                if (tournaments.isActive()) {
                    tournaments.stopSilently();
                    sender.sendMessage("\u00A7aТурнир остановлен.");
                } else {
                    sender.sendMessage("\u00A7cСейчас турнир не идёт.");
                }
                return true;
            case "status":
                sendStatus(sender);
                return true;
            default:
                sender.sendMessage("\u00A7c/gtournament start | stop | status");
                return true;
        }
    }

    private void sendStatus(CommandSender sender) {
        if (tournaments.isActive()) {
            int left = tournaments.getSecondsLeft();
            sender.sendMessage("\u00A7eИдёт турнир! Руда: \u00A7b" + TournamentManager.ruName(tournaments.getOre())
                    + " \u00A7eосталось: \u00A7f" + (left / 60) + ":" + String.format("%02d", left % 60));
            if (sender instanceof Player) {
                Player p = (Player) sender;
                sender.sendMessage("\u00A7eТвой счёт: \u00A7b" + tournaments.getCount(p.getUniqueId()));
            }
        } else {
            sender.sendMessage("\u00A7eСейчас турнира нет. Следующий стартует по таймеру.");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) return List.of("start", "stop", "status");
        return List.of();
    }
}
