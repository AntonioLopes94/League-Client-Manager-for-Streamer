package br.com.antonio.clientmanager.config;

import br.com.antonio.clientmanager.client.LockFile;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ConfigurationProperties(prefix = "app")
public record GlobalVariables(
        String clientPath,
        String leagueOfLegendsBaseUrl,
        String streamerBotBaseUrl
) {

    public LockFile lockFile() {
        Path lockfilePath = Path.of(clientPath, "lockfile");

        try {
            String content = Files.readString(lockfilePath).trim();
            return LockFile.fromString(content);
        } catch (IOException _) {
            return new LockFile("LeagueClient",
                    "0",
                    "29999",
                    "placeholder",
                    "https");
        }
    }
}
