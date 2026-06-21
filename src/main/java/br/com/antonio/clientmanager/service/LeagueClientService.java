package br.com.antonio.clientmanager.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class LeagueClientService{
    private final RestClient leagueClientApi;
    public LeagueClientService(@Qualifier("leagueClientApi") RestClient leagueClientApi) {
        this.leagueClientApi = leagueClientApi;
    }

    public String gameFlowPhase() {
        return leagueClientApi
                .get()
                .uri("/lol-gameflow/v1/gameflow-phase")
                .retrieve()
                .body(String.class)
                .replace("\"", "");
    }
}
