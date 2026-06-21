package br.com.antonio.clientmanager.client;

import java.util.List;

public record ChampSelectSession(
        int localPlayerCellId,
        List<List<ChampSelectAction>> actions
) {
}
