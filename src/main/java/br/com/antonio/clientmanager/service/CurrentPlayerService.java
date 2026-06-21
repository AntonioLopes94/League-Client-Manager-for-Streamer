package br.com.antonio.clientmanager.service;

import br.com.antonio.clientmanager.currentPlayer.CurrentPlayerApiClient;
import br.com.antonio.clientmanager.currentPlayer.CurrentPlayerInfos;
import br.com.antonio.clientmanager.currentPlayer.CurrentPlayerRankedStats;
import br.com.antonio.clientmanager.currentPlayer.RankedStatsResponse;
import org.springframework.stereotype.Service;

@Service
public class CurrentPlayerService {

    private final CurrentPlayerApiClient currentPlayerApiClient;

    public CurrentPlayerService(CurrentPlayerApiClient currentPlayerApiClient) {
        this.currentPlayerApiClient = currentPlayerApiClient;
    }

    public CurrentPlayerInfos getCurrentPlayerWithRankedStats() {
        CurrentPlayerInfos infos = currentPlayerApiClient.getCurrentPlayer();
        RankedStatsResponse rankedStats = currentPlayerApiClient.getRankedStats(infos.puuid());
        CurrentPlayerRankedStats rankedSolo = rankedStats == null
                ? null
                : rankedStats.soloQueue();

        return new CurrentPlayerInfos(
                infos.accountId(),
                infos.displayName(),
                infos.gameName(),
                infos.tagLine(),
                infos.internalName(),
                infos.puuid(),
                infos.summonerId(),
                infos.summonerLevel(),
                rankedSolo);
    }

    public String getCurrentPlayerName() {
        return currentPlayerApiClient.getCurrentPlayer().gameName();
    }
}
