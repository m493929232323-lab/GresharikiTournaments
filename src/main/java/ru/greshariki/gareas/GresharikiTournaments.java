package ru.greshariki.gareas;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class GresharikiTournaments extends JavaPlugin {

    private Economy economy;
    private TournamentManager tournamentManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        // Подключаем экономику через Vault
        if (getServer().getPluginManager().getPlugin("Vault") != null) {
            RegisteredServiceProvider<Economy> rsp =
                    getServer().getServicesManager().getRegistration(Economy.class);
            if (rsp != null) economy = rsp.getProvider();
        }
        if (economy == null) {
            getLogger().warning("Vault не найден — призы турнира выдаваться не будут!");
        }

        // Турниры
        tournamentManager = new TournamentManager(this);
        getServer().getPluginManager().registerEvents(new TournamentListener(tournamentManager), this);
        tournamentManager.scheduleNext();

        TournamentCommand tCmd = new TournamentCommand(tournamentManager);
        if (getCommand("gtournament") != null) {
            getCommand("gtournament").setExecutor(tCmd);
            getCommand("gtournament").setTabCompleter(tCmd);
        }

        getLogger().info("GresharikiTournaments запущен, таймер турниров заведён.");
    }

    @Override
    public void onDisable() {
        if (tournamentManager != null) tournamentManager.stopSilently();
        getLogger().info("GresharikiTournaments выключен.");
    }

    public Economy getEconomy() {
        return economy;
    }
}
