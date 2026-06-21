package br.com.antonio.clientmanager.client;

import br.com.antonio.clientmanager.config.LogChannel;
import br.com.antonio.clientmanager.config.LogConfig;
import br.com.antonio.clientmanager.service.CurrentPlayerService;
import br.com.antonio.clientmanager.service.ChampSelectService;
import br.com.antonio.clientmanager.service.LeagueClientService;
import br.com.antonio.clientmanager.service.ReadyCheckService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.context.scope.refresh.RefreshScope;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Duration;
import java.time.Instant;

@Service
public class GameFlowHandler {
    private final CurrentPlayerService currentPlayerService;
    private final ChampSelectService champSelectService;
    private final ReadyCheckService readyCheckService;
    private final RefreshScope refreshScope;
    private final LogConfig logConfig;
    private final LeagueClientService leagueClientService;
    private final TaskScheduler taskScheduler;

    public GameFlowHandler(
                           CurrentPlayerService currentPlayerService,
                           ChampSelectService champSelectService,
                           ReadyCheckService readyCheckService,
                           RefreshScope refreshScope,
                           LogConfig logConfig, LeagueClientService leagueClientService,
                           @Qualifier("gameFlowTaskScheduler") TaskScheduler taskScheduler) {
        this.currentPlayerService = currentPlayerService;
        this.champSelectService = champSelectService;
        this.readyCheckService = readyCheckService;
        this.refreshScope = refreshScope;
        this.logConfig = logConfig;
        this.leagueClientService = leagueClientService;
        this.taskScheduler = taskScheduler;
    }

    @PostConstruct
    public void startClientHandler(){
        scheduleNextRun(Duration.ZERO);
    }

    public void scheduleNextRun(Duration duration){
        try {
            taskScheduler.schedule(
                    this::clientHandler,
                    Instant.now().plus(duration)
            );
        } catch (TaskRejectedException _) {
            logConfig.logDuplicatorFilter(LogChannel.GAMEFLOW, "GameFlow scheduler encerrado");
        }
    }

    public void clientHandler(){
        Duration nextDelay = Duration.ofSeconds(5);
        try {
            String actualGameFlowPhase = leagueClientService.gameFlowPhase();
            logConfig.logDuplicatorFilter(LogChannel.LEAGUE_CLIENT_CONNECTION, "Conectado ao leagueClient API");
            logConfig.logDuplicatorFilter(LogChannel.GAMEFLOW, "GameFlowPhase atual: [" + actualGameFlowPhase + "]");
            switch (actualGameFlowPhase){
                case GameFlowPhase.NONE ->
                        currentPlayerService.getCurrentPlayerWithRankedStats();
                case GameFlowPhase.LOBBY, GameFlowPhase.MATCHMAKING -> {
                }
                case GameFlowPhase.READY_CHECK ->
                        readyCheckService.acceptReadyCheck();
                case GameFlowPhase.CHAMP_SELECT -> {
                    try {
                        ChampSelectSession champSelectSession = champSelectService.getChampSelectSession();
                        Integer actionId = champSelectService.findMyBanActionId(champSelectSession);
                        if (actionId != null) {
                            champSelectService.hoverBan(actionId, 33);
                            champSelectService.completeAction(actionId);
                            logConfig.logDuplicatorFilter(LogChannel.CHAMP_SELECT, "Complete sent for actionId: " + actionId);
                        }
                    } catch (NullPointerException _) {
                        logConfig.logDuplicatorFilter(LogChannel.CHAMP_SELECT, "Null no try do hover");
                    }
                }
                default ->
                        logConfig.logDuplicatorFilter(LogChannel.GAMEFLOW, "default handler do client");
            }
        } catch (ResourceAccessException | HttpClientErrorException _) {
            logConfig.logDuplicatorFilter(LogChannel.LEAGUE_CLIENT_CONNECTION, "Jogo nao esta aberto");
            refreshScope.refresh("leagueClientApi");
            nextDelay = Duration.ofSeconds(15);
        }finally{
            scheduleNextRun(nextDelay);
        }
    }
}
