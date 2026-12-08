/*
  DNS Lookup Simulator - ESP32 client (No Push Button)
  Student: SABARISH.N   Reg No: 2117250020359

  The ESP32 is the "user's device". The Java server (Docker) is the "DNS server".
  The ESP32 sends the query and displays the result:

      ESP32 --Wi-Fi--> GET /api/lookup?domain=www.google.com --> Java server (Cache -> Tree -> MySQL)
      ESP32 <--JSON--  {"result":"TREE_HIT","ip":"142.250.190.36"}

  Outputs (matched to 2-LED + buzzer component kit)
    GREEN LED (GPIO25)   = CACHE HIT   (answered from cache)
    RED LED   (GPIO27)   = CACHE MISS  (TREE HIT shows IP on OLED; NOT FOUND also beeps buzzer 3x)
    OLED (SDA=21,SCL=22) = domain, IP address, HIT/MISS status, query log
    BUZZER    (GPIO13)   = Domain not found alert (3 beeps)

  Inputs (Serial Monitor at 115200 baud)
    - Type any domain (e.g. www.google.com) and press Enter
    - Type "next" (or "demo") and press Enter to cycle preset domains
    - Type "log" and press Enter to cycle the last 5 query-log entries
    - Type "stats" and press Enter to view hit/miss/record counts
    - Type "clear" and press Enter to clear the 60s server cache

  Libraries (Arduino IDE -> Library Manager):
    Adafruit SSD1306, Adafruit GFX Library, ArduinoJson (version 7.x)
  Board: "ESP32 Dev Module" (install "esp32 by Espressif Systems" in Boards Manager)
*/

#include <WiFi.h>
#include <WiFiClientSecure.h>
#include <HTTPClient.h>
#include <Wire.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>
#include <ArduinoJson.h>

// ================= EDIT THESE =================
const char* WIFI_SSID = "Voryx Aleksander";        // 2.4 GHz Wi-Fi only
const char* WIFI_PASS = "vvvvvvvv";
// Address of the Java server on your PC (find with ipconfig) or an https:// tunnel.
const String SERVER = "http://10.213.154.12:8080";
// ==============================================

// ---- pins ----
const int PIN_SDA = 21, PIN_SCL = 22;            // 0.96" OLED (I2C, SSD1306)
const int PIN_GREEN = 25;                        // Green LED + 220 ohm resistor (Cache HIT)
const int PIN_RED = 27;                          // Red LED   + 220 ohm resistor (Cache MISS)
const int PIN_BUZZER = 13;                       // Active buzzer (+)

Adafruit_SSD1306 oled(128, 64, &Wire, -1);
bool oledOk = false;

const char* PRESETS[] = {"www.google.com", "github.com", "en.wikipedia.org", "www.annauniv.edu", "abc.xyz"};
const int NUM_PRESETS = sizeof(PRESETS) / sizeof(PRESETS[0]);
int presetIdx = 0;
int logIdx = 0;

// ---------------------------------------------------------------- helpers
void leds(bool greenOn, bool redOn) {
  digitalWrite(PIN_GREEN, greenOn);
  digitalWrite(PIN_RED, redOn);
}

void beep(int times) {
  for (int i = 0; i < times; i++) {
    digitalWrite(PIN_BUZZER, HIGH);
    delay(120);
    digitalWrite(PIN_BUZZER, LOW);
    delay(100);
  }
}

// Draw up to 4 lines of text under the title bar.
void show(const String& l1, const String& l2 = "", const String& l3 = "", const String& l4 = "") {
  Serial.println("[OLED] " + l1 + " | " + l2 + " | " + l3 + " | " + l4);
  if (!oledOk) return;
  oled.clearDisplay();
  oled.setTextSize(1);
  oled.setTextColor(SSD1306_WHITE);
  oled.setCursor(0, 0);
  oled.print("DNS LOOKUP SIMULATOR");
  oled.drawLine(0, 10, 127, 10, SSD1306_WHITE);
  oled.setCursor(0, 14); oled.print(l1);
  oled.setCursor(0, 26); oled.print(l2);
  oled.setCursor(0, 38); oled.print(l3);
  oled.setCursor(0, 50); oled.print(l4);
  oled.display();
}

void connectWifi() {
  if (WiFi.status() == WL_CONNECTED) return;
  show("Connecting Wi-Fi...", WIFI_SSID);
  WiFi.mode(WIFI_STA);
  WiFi.begin(WIFI_SSID, WIFI_PASS);
  unsigned long start = millis();
  while (WiFi.status() != WL_CONNECTED && millis() - start < 20000) {
    delay(300);
  }
  if (WiFi.status() == WL_CONNECTED) {
    show("Wi-Fi connected", WiFi.localIP().toString(), "Server:", SERVER);
    Serial.println("IP: " + WiFi.localIP().toString());
  } else {
    show("Wi-Fi FAILED", "Check name/password", "(2.4 GHz only)");
    beep(2);
  }
}

// GET SERVER+path. Works for http:// (LAN) and https:// (tunnel). Returns false if unreachable.
bool httpGet(const String& path, String& body, int& code) {
  if (WiFi.status() != WL_CONNECTED) return false;
  String url = SERVER + path;
  WiFiClientSecure secure;
  WiFiClient plain;
  WiFiClient* client = &plain;
  if (url.startsWith("https")) {
    secure.setInsecure();            // demo project: skip certificate check
    client = &secure;
  }
  HTTPClient http;
  if (!http.begin(*client, url)) return false;
  http.setTimeout(8000);
  http.addHeader("ngrok-skip-browser-warning", "1");
  code = http.GET();
  if (code <= 0) {
    http.end();
    return false;
  }
  body = http.getString();
  http.end();
  return true;
}

// ---------------------------------------------------------------- features
void showLog();
void showStats();
void clearRemoteCache();

void lookup(String domain) {
  domain.trim();
  domain.toLowerCase();
  if (domain.length() == 0) return;
  if (domain == "log") {
    showLog();
    return;
  }
  if (domain == "stats") {
    showStats();
    return;
  }
  if (domain == "clear") {
    clearRemoteCache();
    return;
  }
  if (domain == "next" || domain == "demo") {
    String preset = String(PRESETS[presetIdx]);
    presetIdx = (presetIdx + 1) % NUM_PRESETS;
    lookup(preset);
    return;
  }
  for (size_t i = 0; i < domain.length(); i++) {            // allow only a-z 0-9 . -
    char c = domain[i];
    if (!(isalnum(c) || c == '.' || c == '-')) {
      show("Invalid domain", domain);
      beep(1);
      return;
    }
  }

  leds(false, false);
  show("Resolving...", domain);

  String body;
  int code = 0;
  if (!httpGet("/api/lookup?domain=" + domain, body, code)) {
    show("Server unreachable", SERVER, "Is Docker running?");
    beep(2);
    return;
  }

  JsonDocument doc;
  if (deserializeJson(doc, body)) {
    show("Bad reply from server");
    beep(1);
    return;
  }
  if (!doc["error"].isNull()) {
    show("Error:", doc["error"].as<String>());
    beep(1);
    return;
  }

  String result = doc["result"] | "";
  String ip = doc["ip"] | "-";

  if (result == "CACHE_HIT") {
    leds(true, false);                                     // Green LED = Cache HIT
    show(domain, "IP: " + ip, "CACHE HIT", "(from cache)");
  } else if (result == "TREE_HIT") {
    leds(false, true);                                     // Red LED = Cache MISS (resolved via tree)
    show(domain, "IP: " + ip, "CACHE MISS", "TREE HIT (now cached)");
  } else {
    leds(false, true);                                     // Red LED + 3 beeps = Not found
    show(domain, "Domain not found", "NOT FOUND");
    beep(3);
  }
}

void showLog() {
  String body;
  int code = 0;
  if (!httpGet("/api/log?limit=5", body, code)) {
    show("Server unreachable", SERVER);
    beep(2);
    return;
  }
  JsonDocument doc;
  if (deserializeJson(doc, body)) {
    show("Bad reply from server");
    return;
  }
  JsonArray arr = doc.as<JsonArray>();
  if (arr.size() == 0) {
    show("Query log is empty", "Resolve a domain first");
    return;
  }
  logIdx = logIdx % arr.size();
  JsonObject row = arr[logIdx];
  String head = "LOG " + String(logIdx + 1) + "/" + String(arr.size());
  String domain = row["domain"] | "";
  String ip = row["ip"] | "-";
  String result = row["result"] | "";
  String time = row["time"] | "";
  show(head + "  " + result, domain, ip, time);
  logIdx++;
}

void showStats() {
  String body;
  int code = 0;
  if (!httpGet("/api/stats", body, code)) {
    show("Server unreachable", SERVER);
    beep(2);
    return;
  }
  JsonDocument doc;
  if (deserializeJson(doc, body)) {
    show("Bad reply from server");
    return;
  }
  int cacheHit = doc["CACHE_HIT"] | 0;
  int treeHit = doc["TREE_HIT"] | 0;
  int miss = doc["NOT_FOUND"] | 0;
  int records = doc["records"] | 0;
  leds(false, false);
  show("SERVER STATS",
       "Cache:" + String(cacheHit) + " Tree:" + String(treeHit),
       "Not found:" + String(miss),
       "Records:" + String(records));
}

void clearRemoteCache() {
  String body;
  int code = 0;
  if (!httpGet("/api/clear-cache", body, code)) {
    show("Server unreachable", SERVER);
    beep(2);
    return;
  }
  leds(false, false);
  show("Server cache cleared", "Next lookup will hit", "Domain Tree");
}

// ---------------------------------------------------------------- Arduino entry points
void setup() {
  Serial.begin(115200);
  pinMode(PIN_GREEN, OUTPUT);
  pinMode(PIN_RED, OUTPUT);
  pinMode(PIN_BUZZER, OUTPUT);

  Wire.begin(PIN_SDA, PIN_SCL);
  oledOk = oled.begin(SSD1306_SWITCHCAPVCC, 0x3C);       // try 0x3D if the screen stays blank
  if (!oledOk) Serial.println("OLED not found - continuing with Serial output only");

  leds(true, true);                                      // power-on self test
  beep(1);
  show("ESP32 DNS client", "SABARISH.N", "2117250020359");
  delay(1200);
  leds(false, false);

  connectWifi();
  Serial.println("Commands (115200 baud): <domain>, 'next', 'log', 'stats', or 'clear' + Enter.");
}

void loop() {
  if (WiFi.status() != WL_CONNECTED) connectWifi();

  if (Serial.available()) {
    String s = Serial.readStringUntil('\n');
    lookup(s);
  }
}
