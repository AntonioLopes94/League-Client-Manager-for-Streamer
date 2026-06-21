package br.com.antonio.clientmanager.client;

public record ChampSelectAction(
        int id,
        int actorCellId,
        int championId,
        boolean completed,
        String type
) {
}
