# ESP32 hardware client

The ESP32 acts as the **user's device**; the Java server in Docker acts as the **DNS server**.
Only an ESP32 board is used (no Arduino board, no Raspberry Pi).

## Where the hardware is used in the project
| Project part | Hardware role |
|---|---|
| Input (domain) | Type a domain (or `next` to cycle presets) in the **Serial Monitor** (`115200` baud) |
| Cache HIT | **Green LED** turns ON; OLED shows IP + `CACHE HIT` |
| Cache MISS (Tree HIT) | **Red LED** turns ON; OLED shows IP + `CACHE MISS / TREE HIT (now cached)` |
| Domain Not Found | **Red LED** turns ON + **Active Buzzer** beeps 3 times; OLED shows `NOT FOUND` |
| Query log | Type `log` in the Serial Monitor to cycle the last 5 log entries on the OLED |

## Component List (Without Push Button)
| # | Component | Purpose | Qty | Cost |
|---|---|---|---|---|
| 1 | ESP32 DevKit (30-pin) | Main board, Wi-Fi client | 1 | Rs. 500 |
| 2 | 0.96" OLED (I2C, SSD1306) | Shows IP, HIT/MISS, log | 1 | Rs. 250 |
| 3 | Green LED | Cache HIT | 1 | Rs. 5 |
| 4 | Red LED | Cache MISS | 1 | Rs. 5 |
| 5 | 220 ohm resistors | Protect the LEDs | 2 | Rs. 5 |
| 6 | Buzzer (active) | Domain not found alert | 1 | Rs. 30 |
| 7 | Breadboard (400 point) | Wiring without soldering | 1 | Rs. 70 |
| 8 | Jumper wires | Connections | 1 set | Rs. 50 |
| 9 | Micro-USB cable | Power and programming | 1 | Rs. 80 |
| **Total (approx.)** | | | | **Rs. 995** |

## Wiring (ESP32 DevKit 30-pin)
| Component Pin | ESP32 Pin |
|---|---|
| OLED `VCC` | `3V3` |
| OLED `GND` | `GND` |
| OLED `SDA` | `GPIO21` (D21) |
| OLED `SCL` | `GPIO22` (D22) |
| Green LED `+` (long leg) -> `220 ohm` resistor | `GPIO25` (D25) |
| Green LED `-` (short leg) | `GND` |
| Red LED `+` (long leg) -> `220 ohm` resistor | `GPIO27` (D27) |
| Red LED `-` (short leg) | `GND` |
| Active Buzzer `+` | `GPIO13` (D13) |
| Active Buzzer `-` | `GND` |

## Set up
1. Install **Arduino IDE 2.x**. In Arduino IDE: File -> Preferences -> Additional boards manager URLs, add:
   `https://raw.githubusercontent.com/espressif/arduino-esp32/gh-pages/package_esp32_index.json`
2. Tools -> Board -> Boards Manager -> install **esp32 by Espressif Systems**. Then select **ESP32 Dev Module**.
3. Tools -> Manage Libraries -> install **Adafruit SSD1306**, **Adafruit GFX Library**, and **ArduinoJson** (7.x).
4. Open `esp32/dns_client/dns_client.ino`. Edit `WIFI_SSID` and `WIFI_PASS` (2.4 GHz Wi-Fi).
   - `SERVER` is set to `http://<PC-IP>:8080` (check `ipconfig` if your PC's Wi-Fi IP changes).
   - Allow TCP port `8080` through Windows Firewall if the ESP32 says `Server unreachable`.
5. Plug the ESP32 in with the Micro-USB cable, select its `COM` port, and click **Upload** (hold the `BOOT` button on the ESP32 if it says `Connecting...`).
6. Open **Serial Monitor** at `115200` baud.

## Test
1. Ensure Docker is running (`docker compose up -d --build`).
2. Type `next` (or `www.google.com`) in Serial Monitor -> **Red LED** lights (Cache MISS, resolved from Tree), OLED shows the IP.
3. Type `www.google.com` again within 60 s: **Green LED** lights (`CACHE HIT`).
4. Type `abc.xyz`: **Red LED** lights + **Buzzer** beeps 3 times (`NOT FOUND`).
5. Type `log`: OLED cycles through the last 5 entries in the query log.
6. Type `stats` or `clear`: view server stats or clear the 60 s cache from Serial Monitor.

## Troubleshooting
- OLED blank: check `SDA=21`, `SCL=22`, `3V3`, `GND`, or change `0x3C` to `0x3D` in `dns_client.ino`.
- "Server unreachable": check `SERVER` IP (`ipconfig`), verify Docker `dns-app` is running on port `8080`, or allow port `8080` in Windows Firewall.
- Wi-Fi fails: ESP32 supports **2.4 GHz** Wi-Fi only (not 5 GHz).
