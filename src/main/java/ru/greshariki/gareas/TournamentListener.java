package ru.greshariki.gareas;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class TournamentListener implements Listener {

    private final TournamentManager tournaments;

    public TournamentListener(TournamentManager tournaments) {
        this.tournaments = tournaments;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        tournaments.countBreak(e.getPlayer(), e.getBlock().getType());
    }
}
