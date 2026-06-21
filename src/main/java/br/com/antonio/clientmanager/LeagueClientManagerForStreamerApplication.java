package br.com.antonio.clientmanager;

import br.com.antonio.clientmanager.config.GlobalVariables;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableConfigurationProperties(GlobalVariables.class)
public class LeagueClientManagerForStreamerApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeagueClientManagerForStreamerApplication.class, args);
    }

}
