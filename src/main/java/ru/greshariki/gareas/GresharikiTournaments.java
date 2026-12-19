package ru.greshariki.gareas;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class GresharikiTournaments extends JavaPlugin {

    private static GresharikiTournaments instance;
    private Economy economy;
    private ArenaManager arenaManager;
    private LuckyBlocksListener luckyBlocks;
    private TournamentManager tournaments;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        if (!setupEconomy()) {
            getLogger().warning("Vault не найден — экономика работать не будет!");
        }

        arenaManager = new ArenaManager(this);
        arenaManager.load();

        luckyBlocks = new LuckyBlocksListener(this, arenaManager);
        getServer().getPluginManager().registerEvents(luckyBlocks, this);
        luckyBlocks.startSpawner();

        tournaments = new TournamentManager(this);
        getServer().getPluginManager().registerEvents(new TournamentListener(tournaments), this);
        tournaments.scheduleNext();

        GareaCommand gCmd = new GareaCommand(this, arenaManager);
        if (getCommand("gareas") != null) getCommand("gareas").setExecutor(gCmd);

        TournamentCommand tCmd = new TournamentCommand(tournaments);
        if (getCommand("gtournament") != null) {
            getCommand("gtournament").setExecutor(tCmd);
            getCommand("gtournament").setTabCompleter(tCmd);
        }

        getLogger().info("GresharikiTournaments включён!");
    }

    @Override
    public void onDisable() {
        getLogger().info("GresharikiTournaments выключен.");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp =
                getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        economy = rsp.getProvider();
        return true;
    }

    public Economy getEconomy() { return economy; }
    public ArenaManager getArenaManager() { return arenaManager; }
    public LuckyBlocksListener getLuckyBlocks() { return luckyBlocks; }
    public static GresharikiTournaments getInstance() { return instance; }
}
