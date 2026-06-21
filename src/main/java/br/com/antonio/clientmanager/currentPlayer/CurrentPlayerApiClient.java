package br.com.antonio.clientmanager.currentPlayer;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CurrentPlayerApiClient {

    private final RestClient leagueClientApi;

    public CurrentPlayerApiClient(@Qualifier("leagueClientApi") RestClient leagueClientApi) {
        this.leagueClientApi = leagueClientApi;
    }

    public CurrentPlayerInfos getCurrentPlayer() {
        return leagueClientApi
                .get()
                .uri("/lol-summoner/v1/current-summoner")
                .retrieve()
                .body(CurrentPlayerInfos.class);
    }

    public RankedStatsResponse getRankedStats(String puuid) {
        return leagueClientApi
                .get()
                .uri("/lol-ranked/v1/ranked-stats/{puuid}", puuid)
                .retrieve()
                .body(RankedStatsResponse.class);
    }
}
