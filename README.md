# DNS Lookup Simulator (JDBC + MySQL + ESP32)

**Student:** SABARISH.N | **Reg No:** 2117250020359
**Concepts:** Domain, IP Address, Cache, Query Log | **Data structure:** Tree
**Hardware:** ESP32 board (client with OLED, LEDs, buzzer, buttons) | **Hosting:** Docker + GitHub Pages

## How it works
```
ESP32 (+OLED, LEDs, buzzer) --Wi-Fi--> Java server in Docker --JDBC--> MySQL
Browser (GitHub Pages site) ---------> same Java server (LIVE mode), or runs by itself (DEMO mode)
```
Lookup order: **Cache (60 s TTL) -> Tree -> Not found**. Every lookup is written to the query log.
Domains are stored in the tree right to left: `www.google.com` = `com -> google -> www`.

## Files
| Path | Purpose |
|---|---|
| `index.html`, `config.js` | Website for GitHub Pages (DEMO inside the browser, LIVE when the server is reachable) |
| `src/` | Java: `DomainTree`, `DNSService`, `DBConnection`, `WebServer`, `WebPage`, `DNSGui` (Swing), `Main` (console) |
| `sql/schema.sql` | MySQL tables + sample domains |
| `Dockerfile`, `docker-compose.yml`, `.env.example` | Run Java + MySQL in Docker, restarted automatically |
| `esp32/` | ESP32 firmware, wiring, parts and cost |

## 1. Publish on GitHub Pages
The link format is `name_regno_project_name_GitHub.io`. GitHub usernames cannot contain underscores,
so use that text as the **repository name**:
1. Create a **public** repository named `sabarish_2117250020359_dns_lookup_simulator_github.io`.
2. Upload every file in this folder (keep the folders).
3. Settings -> Pages -> Source: Deploy from a branch -> `main` -> `/ (root)` -> Save.
4. After about a minute the site is at
   `https://YOURUSERNAME.github.io/sabarish_2117250020359_dns_lookup_simulator_github.io/`
(Confirm the exact name format with your faculty. If they need `https://YOURUSERNAME.github.io`, name the repo
`YOURUSERNAME.github.io` and choose the username `sabarish2117250020359`.)

## 2. Run the Docker server (24 hours)
Needs a PC/laptop (Docker Desktop) or any always-on machine or cloud VM with Docker.
```
docker compose up -d --build
```
Open `http://localhost:8080`. `restart: always` restarts both containers after a crash or reboot.
Useful: `docker compose ps`, `docker compose logs -f app`, `docker compose down`.
GitHub Pages cannot run Docker (static files only), so the Pages site works in DEMO mode by itself.

## 3. Connect the website to the server (LIVE mode, optional)
The site is https, so the server needs an https address, for example a Cloudflare quick tunnel:
`cloudflared tunnel --url http://localhost:8080` prints `https://something.trycloudflare.com`.
Put it in `config.js` (`window.DNS_API_URL = "https://something.trycloudflare.com";`) and commit.
The page then shows LIVE. Quick tunnels change address on restart; use a named tunnel for a fixed one.

## 4. ESP32 hardware
See `esp32/README.md` for parts (about INR 900-1000), wiring, Arduino IDE setup and tests.

## Run locally without Docker (Eclipse)
1. Run `sql/schema.sql` in MySQL Workbench.
2. Set your user/password in `src/DBConnection.java` (or env vars `DNS_DB_USER`, `DNS_DB_PASS`). Never commit a real password.
3. Add the MySQL Connector/J jar, then run `DNSGui` (Swing), `Main` (console) or `WebServer` (http://localhost:8080).

## Changes in this version
- Website `index.html` with DEMO/LIVE switching; CORS and MySQL start-up retry in `WebServer.java`.
- `/api/log?limit=N` so the ESP32 can fetch only the last 5 entries; log entries now carry an `id`.
- Docker: `Dockerfile`, `docker-compose.yml`.
- ESP32 firmware (`esp32/dns_client/dns_client.ino`) replaces the earlier Raspberry Pi idea, because only ESP32 boards are allowed.
