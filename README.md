
# GitHub Activity CLI

A simple command line tool, built with Spring Boot, that fetches a GitHub user's recent public activity and prints it in the terminal.

This project is a solution to the [GitHub User Activity](https://roadmap.sh/projects/github-user-activity) project from [roadmap.sh](https://roadmap.sh).

## Features

- Takes a GitHub username as a command line argument
- Fetches recent activity from the GitHub Events API
- Prints each event as a short, readable line
- Handles errors gracefully (unknown user, rate limiting, network and API failures)
- Fetches data with Java's built-in `HttpClient`, with no HTTP libraries or GitHub SDKs

## Example output

```
$ github-activity KStar-coder
- Pushed 3 commits to KStar-coder/developer-roadmap
- Opened an issue in KStar-coder/developer-roadmap
- Starred KStar-coder/developer-roadmap
- Forked KStar-coder/developer-roadmap
```

## Requirements

- Java 17 or later
- Maven (or the included Maven wrapper, `./mvnw`)
- An internet connection

## Getting started

### 1. Clone the repository

bash

```bash
git clone <your-repository-url>
cd <your-project-folder>
```

### 2. Build the project

bash

```bash
./mvnw clean package
```

This creates an executable jar in the `target/` folder.

### 3. Run it

bash

```bash
java -jar target/<your-jar-name>.jar <username>
```

For example:

bash

```bash
java -jar target/<your-jar-name>.jar KStar-coder   
```

Replace `<your-jar-name>` with the name of the jar in your `target/` folder.

### Optional: use it as a `github-activity` command

Create a small wrapper script named `github-activity` somewhere on your `PATH`:

bash

```bash
#!/bin/bash
java -jar /absolute/path/to/target/<your-jar-name>.jar "$@"
```

Then make it executable:

bash

```bash
chmod +x github-activity
```

You can now run:

bash

```bash
github-activity <username>
```

## Supported events

|GitHub event|Output|
|---|---|
|`PushEvent`|Pushed N commits to `owner/repo`|
|`IssuesEvent`|Opened / Closed an issue in `owner/repo`|
|`PullRequestEvent`|Opened / Closed a pull request in `owner/repo`|
|`WatchEvent`|Starred `owner/repo`|
|`ForkEvent`|Forked `owner/repo`|
|`CreateEvent`|Created a branch / tag / repository in `owner/repo`|
|Any other event|`<EventType>` in `owner/repo`|

## Error handling

|Situation|Message|
|---|---|
|No username given|Prints usage instructions|
|User does not exist (HTTP 404)|`User '<username>' not found.`|
|Rate limit reached (HTTP 403)|`Rate limit exceeded. Try again later.`|
|User has no recent activity|`No recent activity for <username>`|
|Other API or network failure|A short error message|

Unauthenticated requests to the GitHub API are limited to 60 per hour per IP address.

## How it works

1. `UserActivityCliApplication` implements `CommandLineRunner`, reads the username from the arguments and coordinates the flow.
2. `GithubClient` calls `https://api.github.com/users/<username>/events` using `java.net.http.HttpClient` and parses the JSON response with Jackson.
3. `OutputFormatter` converts each event into a human-readable line based on its type.

The app runs as a non-web Spring Boot application, so no embedded server is started. This is configured in `application.properties`:

properties

```properties
spring.main.web-application-type=none
spring.main.banner-mode=off
logging.level.root=OFF
```

## Project structure

```
src/main/java/com/example/githubactivity
├── UserActivityCliApplication.java   # Entry point and CommandLineRunner
├── GithubClient.java                # Fetches events from the GitHub API
├── OutputFormatter.java           # Formats events as readable text
└── GithubApiException.java          # Custom exception for API errors
```




