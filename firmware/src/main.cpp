#include <Arduino.h>
#include <SPI.h>
#include <Adafruit_PN532.h>
#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLEUtils.h>

static const char* SERVICE = "7565a000-90a8-4d53-9730-6b28d7f01001";
static const char* STATUS = "7565a001-90a8-4d53-9730-6b28d7f01001";
Adafruit_PN532 nfc(5, &SPI);
BLECharacteristic* characteristic = nullptr;
uint8_t state = 2;
uint32_t sequence = 0;
bool ready = false;

void publish(uint8_t next) {
  if (next != state) { state = next; ++sequence; }
  uint8_t data[8] = {1, state, 0, 0, 0, 0, 0, 0};
  for (int i = 0; i < 4; ++i) data[2+i] = (sequence >> (8*i)) & 0xff;
  characteristic->setValue(data, sizeof(data));
}

class ServerCallbacks : public BLEServerCallbacks {
  void onDisconnect(BLEServer* server) override { server->startAdvertising(); }
};

void setup() {
  Serial.begin(115200);
  SPI.begin(18, 19, 23, 5);
  nfc.begin();
  ready = nfc.getFirmwareVersion() != 0 && nfc.SAMConfig();
  BLEDevice::init("DouvrasBridge");
  BLEServer* server = BLEDevice::createServer();
  server->setCallbacks(new ServerCallbacks());
  BLEService* service = server->createService(SERVICE);
  characteristic = service->createCharacteristic(STATUS, BLECharacteristic::PROPERTY_READ);
  state = ready ? 0 : 2; publish(state);
  service->start();
  BLEAdvertising* advertising = BLEDevice::getAdvertising();
  advertising->addServiceUUID(SERVICE);
  advertising->setScanResponse(true);
  advertising->start();
  Serial.println(ready ? "DNB ready" : "PN532 unavailable");
}

void loop() {
  if (!ready) { delay(500); return; }
  uint8_t uid[10] = {0}, uidLength = 0;
  uint8_t page[4] = {0};
  bool present = nfc.readPassiveTargetID(PN532_MIFARE_ISO14443A, uid, &uidLength, 100);
  // Only local public lab marker; UID is not logged or transmitted.
  bool match = present && uidLength == 7 && nfc.ntag2xx_ReadPage(4, page)
      && memcmp(page, "DNB1", 4) == 0;
  publish(match ? 1 : 0);
  delay(80);
}
