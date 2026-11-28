package com.GithubUserActivity.UserActivityCLI;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

@Component
public class OutputFormatter {

    public String format(JsonNode event) {
        String type = event.get("type").asText();
        String repo = event.path("repo").path("name").asText();
        JsonNode payload = event.path("payload");


        return switch(type) {
            case "PushEvent" -> {
                int n = payload.path("commits").size();
                yield "Pushed" + n + " commit" + (n==1 ? "" : "s") + " to " + repo;
            }

            case "IssuesEvent"       -> capitalize(payload.path("action").asText()) + " an issue in " + repo;
            case "PullRequestEvent"  -> capitalize(payload.path("action").asText()) + " a pull request in " + repo;
            case "WatchEvent"        -> "Starred " + repo;
            case "ForkEvent"         -> "Forked " + repo;
            case "CreateEvent"       -> "Created a " + payload.path("ref_type").asText() + " in " + repo;
            default -> type.replace("Event","")+" in "+repo;
        };
    }

    private String capitalize(String s)
    {
        return s.isEmpty() ? s:Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

}
