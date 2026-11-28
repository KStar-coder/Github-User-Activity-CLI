package com.GithubUserActivity.UserActivityCLI;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class GithubClient {

    private final HttpClient httpClient = HttpClient.newHttpClient(); // get post put delete operations
    private final ObjectMapper mapper = new ObjectMapper(); // to read and map the json data

    public JsonNode fetchEvents (String username) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.github.com/users/" + username + "/events"))
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "github-activity-cli")
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        return switch (response.statusCode()) {
            case 200 -> mapper.readTree(response.body());
            case 404 -> throw new GithubApiException("User " +username+ "not found.");
            case 403 -> throw new GithubApiException("Rate limit exceeded. Try again in tomorrow.");
            default -> throw new GithubApiException("Github API error: HTTP "+response.statusCode());
        };
    }
}
