package pl.pitruk.ox.managers;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import pl.pitruk.ox.Ox;
import pl.pitruk.ox.configuration.ConfigManager;
import pl.pitruk.ox.configuration.QuestionManager;
import pl.pitruk.ox.utils.MessageUtils;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

public class RoundManager {

    private final Ox plugin;
    private final GameManager gameManager;
    private final ConfigManager configManager;
    private final QuestionManager questionManager;
    private final OxRegionManager regionManager;
    private final ArenaBlockManager arenaBlockManager;

    private BukkitTask currentTask;
    private BossBar bossBar;
    private QuestionManager.Question currentQuestion;

    private BukkitTask fallCheckTask;

    public RoundManager(Ox plugin, GameManager gameManager, ConfigManager configManager,
            QuestionManager questionManager, OxRegionManager regionManager, ArenaBlockManager arenaBlockManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
        this.configManager = configManager;
        this.questionManager = questionManager;
        this.regionManager = regionManager;
        this.arenaBlockManager = arenaBlockManager;
    }

    public void startRound() {
        currentQuestion = questionManager.getRandomQuestion();
        if (currentQuestion == null) {
            Bukkit.broadcast(MessageUtils.parse(configManager.getMessage("no-questions")));
            gameManager.stopGame();
            return;
        }

        // Restore Arena at start of round (or ensure it's clean)
        // Actually, we restore at end of round. But let's make sure.
        // If it's the first round, it's already "restored"/saved.
        // We will just proceed.

        // Setup BossBar
        String colorName = configManager.getBossBarColor();
        String styleName = configManager.getBossBarStyle();
        BossBar.Color color;
        BossBar.Overlay style;

        try {
            color = BossBar.Color.valueOf(colorName.toUpperCase());
        } catch (Exception e) {
            color = BossBar.Color.BLUE;
        }
        try {
            style = BossBar.Overlay.valueOf(styleName.toUpperCase());
        } catch (Exception e) {
            style = BossBar.Overlay.PROGRESS;
        }

        Component title = MessageUtils.parse(configManager.getBossBarFormat(), "<message>", currentQuestion.getText());
        bossBar = BossBar.bossBar(title, 1.0f, color, style);

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.showBossBar(bossBar);
            MessageUtils.sendMessage(p,
                    configManager.getMessage("question-start").replace("<question>", currentQuestion.getText()));
        }

        startTimer();
        setArenaVisibility(false);
    }

    private void startTimer() {
        // Stop idle task if running
        stopIdleTask();

        int initialTime = configManager.getAnswerTime();

        currentTask = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int timeLeft = initialTime;

            @Override
            public void run() {
                if (timeLeft <= 0) {
                    endTimer();
                    return;
                }

                // Update BossBar
                bossBar.progress((float) timeLeft / initialTime);

                // Update ActionBar
                Component actionbar = MessageUtils.parse(configManager.getActionBarFormat(), "{time}",
                        String.valueOf(timeLeft));
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.sendActionBar(actionbar);
                }

                timeLeft--;
            }
        }, 0L, 20L);
    }

    private void endTimer() {
        if (currentTask != null && !currentTask.isCancelled()) {
            currentTask.cancel();
        }

        if (bossBar != null) {
            bossBar.progress(0f);
        }
        // Check players in Neutral region BEFORE clearing it
        String neutralRegionName = configManager.getRegionNone();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (regionManager.isPlayerInRegion(p, neutralRegionName)) {
                MessageUtils.sendMessage(p, configManager.getMessage("wrong-answer"));
            }
        }

        Bukkit.broadcast(MessageUtils.parse(configManager.getMessage("time-end")));

        // Hide Neutral
        ProtectedRegion neutralRegion = regionManager.getRegion(gameManager.getArenaWorld(), neutralRegionName);
        arenaBlockManager.clearRegion(gameManager.getArenaWorld(), neutralRegion);

        // Show players
        setArenaVisibility(true);

        // Start idle task to show players remaining
        startIdleTask();

        // Wait then Hide Wrong Answer
        currentTask = Bukkit.getScheduler().runTaskLater(plugin, this::hideWrongAnswer,
                configManager.getWaitAfterNeutralTime() * 20L);
    }

    // ... hideWrongAnswer ...

    private BukkitTask idleTask;

    private void startIdleTask() {
        if (idleTask != null && !idleTask.isCancelled()) {
            idleTask.cancel();
        }

        idleTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            int count = gameManager.getActivePlayersCount();
            Component actionbar = MessageUtils.parse(configManager.getActionBarPlayersRemaining(), "{count}",
                    String.valueOf(count));
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.sendActionBar(actionbar);
            }
        }, 0L, 20L);
    }

    private void stopIdleTask() {
        if (idleTask != null) {
            idleTask.cancel();
            idleTask = null;
        }
    }

    // ... finishRound ...

    public void stopRound() {
        if (currentTask != null)
            currentTask.cancel();
        if (fallCheckTask != null)
            fallCheckTask.cancel();
        stopIdleTask();

        if (bossBar != null) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.hideBossBar(bossBar);
            }
        }
        setArenaVisibility(true);
    }

    private void hideWrongAnswer() {
        boolean answer = currentQuestion.isAnswer();
        String wrongRegionName = answer ? configManager.getRegionNo() : configManager.getRegionYes();
        String correctRegionName = answer ? configManager.getRegionYes() : configManager.getRegionNo();

        ProtectedRegion wrongRegion = regionManager.getRegion(gameManager.getArenaWorld(), wrongRegionName);
        arenaBlockManager.clearRegion(gameManager.getArenaWorld(), wrongRegion);

        // Broadcast general result
        if (answer) {
            Bukkit.broadcast(MessageUtils.parse(configManager.getAnswerRevealMessage().replace("<answer>", "TAK")));
        } else {
            Bukkit.broadcast(MessageUtils.parse(configManager.getAnswerRevealMessage().replace("<answer>", "NIE")));
        }

        // Show Title
        String titleString = answer ? configManager.getTitleYes() : configManager.getTitleNo();
        String subtitleString = answer ? configManager.getSubtitleYes() : configManager.getSubtitleNo();
        Component title = MessageUtils.parse(titleString);
        Component subtitle = MessageUtils.parse(subtitleString);

        net.kyori.adventure.title.Title titleObj = net.kyori.adventure.title.Title.title(title, subtitle);

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.showTitle(titleObj);
        }

        // Send individual feedback
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (regionManager.isPlayerInRegion(p, correctRegionName)) {
                MessageUtils.sendMessage(p,
                        configManager.getMessage("correct-answer").replace("<answer>", answer ? "TAK" : "NIE"));
                p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
            } else if (regionManager.isPlayerInRegion(p, wrongRegionName)) {
                MessageUtils.sendMessage(p, configManager.getMessage("wrong-answer"));
                p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            }
        }

        // Enable fall check
        startFallCheck();

        // Wait for falling players then reset
        currentTask = Bukkit.getScheduler().runTaskLater(plugin, this::finishRound, 5 * 20L); // 5 seconds for falling
    }

    private void startFallCheck() {
        fallCheckTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            ProtectedRegion fallRegion = regionManager.getRegion(gameManager.getArenaWorld(),
                    configManager.getRegionFall());
            if (fallRegion == null)
                return;

            for (Player p : Bukkit.getOnlinePlayers()) {
                if (regionManager.isPlayerInRegion(p, configManager.getRegionFall())) {
                    p.teleport(configManager.getSpawnLocation());
                    MessageUtils.sendMessage(p, configManager.getMessage("wrong-answer"));
                    p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                }
            }
        }, 0L, 5L); // Check every 5 ticks
    }

    private void finishRound() {
        if (fallCheckTask != null) {
            fallCheckTask.cancel();
        }

        // Restore Arena
        // Restore order as requested: OX_NONE -> OX_TAK -> OX_NIE
        arenaBlockManager.restoreRegion(gameManager.getArenaWorld(),
                regionManager.getRegion(gameManager.getArenaWorld(), configManager.getRegionNone()));
        arenaBlockManager.restoreRegion(gameManager.getArenaWorld(),
                regionManager.getRegion(gameManager.getArenaWorld(), configManager.getRegionYes()));
        arenaBlockManager.restoreRegion(gameManager.getArenaWorld(),
                regionManager.getRegion(gameManager.getArenaWorld(), configManager.getRegionNo()));

        if (bossBar != null) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.hideBossBar(bossBar);
            }
            bossBar = null;
        }

        // Show players again if something went wrong or just in case
        setArenaVisibility(true);

        // Check Win Condition
        int activePlayers = gameManager.getActivePlayersCount();
        if (activePlayers <= 1) {
            if (activePlayers == 1) {
                // Find the winner
                String arenaRegionName = configManager.getRegionArena();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (regionManager.isPlayerInRegion(p, arenaRegionName)) {
                        Bukkit.broadcast(MessageUtils.parse(configManager.getWinMessage(), "{player}", p.getName()));
                        p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
                        break;
                    }
                }
            } else {
                Bukkit.broadcast(MessageUtils.parse(configManager.getNoWinnerMessage()));
            }
            gameManager.stopGame();
            return;
        }

        // Start next round after short delay if AUTO
        if (gameManager.getGameMode() == GameManager.GameMode.AUTO) {
            currentTask = Bukkit.getScheduler().runTaskLater(plugin, this::startRound, 3 * 20L);
        } else {
            Bukkit.broadcast(MessageUtils.parse("<yellow>Tryb MANUAL: Użyj /ox next aby rozpocząć następne pytanie."));
        }
    }

    public void forceEndRound() {
        stopRound();
        finishRound();
    }

    private void setArenaVisibility(boolean visible) {
        String arenaRegionName = configManager.getRegionArena();
        java.util.List<Player> arenaPlayers = new java.util.ArrayList<>();

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (regionManager.isPlayerInRegion(p, arenaRegionName)) {
                arenaPlayers.add(p);
            }
        }

        for (Player p1 : arenaPlayers) {
            for (Player p2 : arenaPlayers) {
                if (p1.equals(p2))
                    continue;
                if (visible) {
                    p1.showPlayer(plugin, p2);
                } else {
                    p1.hidePlayer(plugin, p2);
                }
            }
        }
    }
}
