package br.com.antonio.clientmanager.config;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.lang.IO.println;

@Component
public class LogConfig {

    private final Map<String, String> lastMessageByChannel = new ConcurrentHashMap<>();

    public void logDuplicatorFilter(String message){
        logDuplicatorFilter(LogChannel.DEFAULT, message);
    }

    public void logDuplicatorFilter(String channel, String message){
        if (channel == null || channel.isBlank() || message == null || message.isBlank()) {
            return;
        }

        String lastMessage = lastMessageByChannel.get(channel);
        if(!message.equals(lastMessage)){
            println(message);
            lastMessageByChannel.put(channel, message);
        }
    }
}
