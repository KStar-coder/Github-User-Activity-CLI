package com.GithubUserActivity.UserActivityCLI;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UserActivityCliApplication implements CommandLineRunner {

	private final GithubClient client;
	private final OutputFormatter formatter;

	public UserActivityCliApplication(GithubClient client, OutputFormatter formatter) {
		this.client = client;
		this.formatter = formatter;
	}

	public static void main(String[] args) {
		SpringApplication.run(UserActivityCliApplication.class, args);
	}

	@Override
	public void run(String... args) {
		if(args.length != 1) {
			System.out.println("Usage: github-activity<username>");
		}
		try {
			JsonNode events = client.fetchEvents(args[0]);
			if(events.isEmpty())
			{
				System.out.println("No recent activity for "+args[0]);
				return;
			}
			events.forEach(e-> System.out.println("- "+formatter.format(e)));
        }
		catch(GithubApiException e)
		{
			System.out.println(e.getMessage());
		}
		catch (Exception e)
		{
			System.out.println("Something went wrong: "+e.getMessage());
		}
	}
}
