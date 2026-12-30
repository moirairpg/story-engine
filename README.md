# MoirAI Story Engine
[![Java CI](https://github.com/moirairpg/story-engine/actions/workflows/automated-build.yaml/badge.svg)](https://github.com/moirairpg/story-engine/actions/workflows/automated-build.yaml)

MoirAI Story Engine is the backend for MoirAI, an AI-powered text adventure platform. It exposes a REST API and WebSocket interface consumed by the [MoirAI Web UI](https://github.com/moirairpg/moirai-ui), handling worlds, adventures, player characters, RPG mechanics, AI narration, moderation, notifications and user authentication via Discord OAuth2.

## Technologies used
* Java 25
* Maven
* Spring Boot
* Spring Web
* Spring WebSocket (STOMP)
* Spring Data JPA
* Spring Security
* PostgreSQL
* Liquibase
* Qdrant
* S3 (MinIO locally)
* JTokkit

## What does it do?
MoirAI Story Engine powers AI-driven text adventures. Users create worlds, adventures and player characters, configure a Narrator with a custom personality, and play through the web UI, alone or with other players. The engine evaluates each player action, rolls dice when the RPG mechanics call for it, assembles the narrator's context with lorebook and memory retrieval via vector search, generates and moderates the AI's text, keeps long-term memory as chronicle summaries, and pushes every update to the players in real time over WebSockets.

## Is it free?
Yes and no. The code is free to use. However, MoirAI relies on OpenAI's API for text generation, embeddings, moderation and images, so you will need an OpenAI account and will be billed according to your usage and chosen model.

## Which AI models are supported?
MoirAI Story Engine currently supports OpenAI's GPT-5 model family.

## Building from source
To run MoirAI Story Engine locally, you will need JDK 25, Maven, a PostgreSQL database, a Qdrant instance and S3-compatible storage for images. `docker-compose-infrastructure.yaml` spins up PostgreSQL, Qdrant, MinIO and Keycloak, which stands in for Discord in local development. A Discord application is only needed outside local development.

### Discord OAuth2 setup
MoirAI uses Discord exclusively for user authentication. Users sign up and sign in from the web UI: the engine sends the browser to an authorize page, which sends it back to the engine's callbacks, `/auth/signup/code` and `/auth/signin/code`. The callbacks only accept logins that started at the engine, so they are never opened by hand.

**Local development.** No Discord application is needed. `docker-compose-infrastructure.yaml` starts Keycloak behind a small proxy on port 8081, which answers at Discord's addresses, so the engine's login code is the same as in production. Run the engine with the `local` Spring profile (`SPRING_PROFILES_ACTIVE=local`), which sets everything login and the database need: leave `AUTHORIZE_URL`, the `DISCORD_*` and the `POSTGRES_*` variables unset.

Then sign in from the web UI as `alice`, `bob` or `carol`, who is an admin (the password is the username). They already have MoirAI accounts. To test signing up, click **Sign up** and fill in the registration form. To switch accounts, sign out first; to use two at once, open a private window or a separate browser profile for each. Never use this profile outside local development.

**With Discord.** Create an application in the Discord Developer dashboard and register two OAuth2 redirect URIs, one for signing up and one for signing in, pointing at the engine's callbacks through the same host that serves the web UI. Use the same two URIs for the redirect URL variables, set `AUTHORIZE_URL` to `https://discord.com/oauth2/authorize`, leave `DISCORD_API_BASE_URL` unset, and use the application's client ID, client secret and bot token.

### API keys
You will need your OpenAI API key and, outside local development, your Discord OAuth2 client ID and secret and your Discord bot token.

### Registry token
The engine depends on the `java-commons` libraries, which are published to a private GitLab Maven registry. Building the engine from source needs a deploy token for that registry in the `GITLAB_MAVEN_TOKEN` environment variable. Running it with Docker doesn't. Never write the token itself into a file.

### Building
1. Clone the repo
2. Set up the required environment variables. For local development, leave `AUTHORIZE_URL`, the `DISCORD_*` and the `POSTGRES_*` variables unset, because the `local` profile sets them:
    - `DISCORD_BOT_CLIENT_ID` — your Discord OAuth2 client ID
    - `DISCORD_BOT_CLIENT_SECRET` — your Discord OAuth2 client secret
    - `DISCORD_BOT_TOKEN` — your Discord bot token
    - `DISCORD_BOT_SIGNIN_REDIRECT_URL` — your Discord OAuth2 redirect URI for signing in
    - `DISCORD_BOT_SIGNUP_REDIRECT_URL` — your Discord OAuth2 redirect URI for signing up
    - `AUTHORIZE_URL` — the authorize page users are sent to when they sign in or sign up (`https://discord.com/oauth2/authorize`)
    - `AUTH_SUCCESS_REDIRECT_URL`, `AUTH_FAIL_REDIRECT_URL`, `AUTH_LOGOUT_REDIRECT_URL`, `AUTH_SIGNUP_REDIRECT_URL`, `AUTH_NOT_REGISTERED_REDIRECT_URL`, `AUTH_DEACTIVATED_REDIRECT_URL` — the web UI pages users land on after each authentication step
    - `ALLOWED_ORIGINS` — the web UI's origin (e.g. `http://localhost:5173`); only pages from it may send changes
    - `ALLOWED_HEADERS` — headers allowed in CORS requests (e.g. `Content-Type`)
    - `OPENAI_API_TOKEN` — your OpenAI API key
    - `POSTGRES_HOST`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` — your PostgreSQL connection details
    - `QDRANT_HOST`, `QDRANT_PORT` — your Qdrant instance details
    - `S3_ENDPOINT`, `S3_ACCESS_KEY`, `S3_SECRET_KEY`, `S3_BUCKET`, `S3_REGION` — your S3 storage details
    - `S3_PUBLIC_ENDPOINT` — the address browsers load images from, only when it differs from `S3_ENDPOINT`
3. Start the infrastructure with `docker compose -f docker-compose-infrastructure.yaml up -d`, or bring your own
4. Set `GITLAB_MAVEN_TOKEN` and compile with `mvn clean install -s .github/maven-settings.xml`, which reads the token from that variable. To use plain `mvn clean install`, add the `gitlab-maven` server from `.github/maven-settings.xml` to your own `~/.m2/settings.xml`
5. Run the application. For local development, use the `local` profile:
    - Through the IDE of your choice, with `SPRING_PROFILES_ACTIVE=local`
    - Through Maven with `mvn spring-boot:run -Dspring-boot.run.profiles=local`
    - By running the JAR directly with `java -jar storyengine-X.X.X.jar --spring.profiles.active=local`

    Outside local development, run it without the profile and set every variable from step 2.

### With Docker
1. Clone the repo
2. Open `docker-compose.yaml.sample` and fill in your keys and tokens in the `environment` section, replacing all `CHANGE_THIS_VALUE` entries
3. Save the modified file as `docker-compose.yaml`
4. In your Discord application, register `http://localhost:5173/api/auth/signin/code` and `http://localhost:5173/api/auth/signup/code` as redirects
5. Choose the version in the `image` lines of the `moirai` and `moirai-ui` services, the same kind for both:
    - `latest` — the newest stable release
    - `snapshot` — the newest development version, built from `develop`
    - `X.X.X` — a specific release. The engine and the UI have their own version numbers
6. Run `docker-compose up` from the project root, then open `http://localhost:5173`. Sign-in doesn't work from another device or through an IP address

`docker/moirai-ui/nginx.conf` connects the UI to the engine in this setup. It is only for running MoirAI locally, so don't use it in a deployment.

Docker doesn't update `latest` and `snapshot` by itself. To get the newest image, run `docker-compose pull` and then `docker-compose up` again.

To run your own changes with Docker, build the jar first and copy it into an image, then use `moirai:local` in the `image` line:

```bash
mvn clean package -s .github/maven-settings.xml
docker build --build-arg JAR_FILE=target/storyengine-X.X.X.jar -t moirai:local .
```

## Features
* AI-powered text adventure engine with context-aware generation
* World and adventure management with full CRUD support, images and sharing
* Narrator configuration with custom personality per adventure
* Player characters with a character sheet, skills, XP and level-ups
* RPG mechanics: AI evaluation of player actions and dice checks
* Lorebook with vector search (RAG) for context enrichment
* Long-term memory through chronicle summaries
* Multiplayer adventures with invitations
* AI moderation powered by OpenAI's API
* REST API consumed by the MoirAI web UI
* Real-time adventure gameplay
