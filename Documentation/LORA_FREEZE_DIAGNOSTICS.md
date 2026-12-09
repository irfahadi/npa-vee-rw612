# Panduan Diagnosis Freeze Sink Node (RW612 + LoRa + MQTT)

Dokumen ini menjelaskan cara mendiagnosis penyebab *freeze* pada sink node saat menerima paket LoRa dalam jangka waktu lama (misalnya ~22 menit atau lebih) menggunakan telemetri diagnostik pada topik MQTT **`gh01/sys/diag`**, **tanpa** mekanisme auto-reset.

---

## 1. Ringkasan Perubahan Kode Diagnostik

Instrumentasi ringan telah ditambahkan agar kondisi internal tiap subsistem ikut terkirim setiap **1 detik** ke topik `gh01/sys/diag`:

- **Layer Native / LoRa (`bsp/vee/src/bsp/lora/`):**
  - [`lora.h`](../bsp/vee/src/bsp/lora/lora.h) & [`lora.c`](../bsp/vee/src/bsp/lora/lora.c): menambahkan `lora_diag_t` dan `LORA_GetDiagnostics()` untuk memantau `lora_test_task`.
  - [`lora_native.c`](../bsp/vee/src/bsp/lora/lora_native.c): menambahkan fungsi SNI `readDiagnosticsNative`.
- **Layer Java / Aplikasi (`apps/SmartGreenhouse/`):**
  - [`LoRaNative.java`](../apps/SmartGreenhouse/src/main/java/com/nxp/example/smartgreenhouse/services/lora/LoRaNative.java): menambahkan `readDiagnostics(int[])`.
  - [`AppController.java`](../apps/SmartGreenhouse/src/main/java/com/nxp/example/smartgreenhouse/controllers/AppController.java): mencatat detak *polling timer* (`poll_hb`) dan detak thread UI `MicroUI` (`ui_hb`) secara *zero-allocation*.
  - [`MqttSubscribeService.java`](../apps/SmartGreenhouse/src/main/java/com/nxp/example/smartgreenhouse/services/mqtt/MqttSubscribeService.java): menyertakan seluruh metrik baru ke payload JSON `gh01/sys/diag`.

---

## 2. Cara Menjalankan Perekaman Diagnostik

1. **Build & flash ulang firmware + aplikasi `SmartGreenhouse`** di mesin build Anda agar perubahan di `bsp/vee` dan `apps/SmartGreenhouse` aktif di board RW612.
2. Sebelum pengujian LoRa dimulai, jalankan perintah berikut di terminal (PC/WSL/server) untuk merekam semua pesan `gh01/sys/diag` lengkap dengan timestamp ke file log:

   ```bash
   mosquitto_sub -h 140.245.124.216 -p 1883 -t "gh01/sys/diag" -F "%I %p" | tee sys_diag.log
   ```
   > Ganti `140.245.124.216` dengan IP broker yang Anda konfigurasi pada halaman provisioning Wi-Fi jika berbeda.

3. (Opsional) Jika kabel USB debug serial terhubung ke PC, rekam juga output UART console (`115200 bps`) ke file terpisah untuk melihat apakah pesan `[LORA] Packet received` atau `[WATCHDOG]` muncul saat kejadian.

---

## 3. Arti Setiap Field pada `gh01/sys/diag`

Contoh payload JSON yang dikirim setiap 1 detik:
```json
{
  "h_id": "GH01",
  "ram_q": 0,
  "sf_q": 0,
  "drops": 0,
  "lora_drops": 0,
  "tx_ok": 274,
  "heap_free": 48120,
  "heap_total": 131072,
  "native_free": 38400,
  "native_min": 31200,
  "native_total": 115712,
  "cpu_pct": 12,
  "poll_hb": 1640,
  "ui_hb": 410,
  "lora_hb": 20500,
  "lora_rx": 274,
  "lora_spi_err": 0,
  "lora_crc_err": 0,
  "lora_opmode": 133,
  "lora_stk_min": 310,
  "up": 1,
  "ts": 1764926575000
}
```

| Field | Sumber | Arti & Nilai Normal |
| :--- | :--- | :--- |
| `lora_hb` | `lora_test_task` (`lora.c`) | Naik ~50 per detik (tiap 20 ms). Membuktikan task penerima LoRa berjalan dan tidak macet di `SPI_MasterTransferBlocking`. |
| `lora_rx` | `lora_test_task` (`lora.c`) | Total paket 22-byte yang berhasil diterima radio LoRa. |
| `lora_spi_err` | `lora_test_task` (`lora.c`) | Jumlah kegagalan akses SPI/register ke modul RFM95W. Normalnya `0`. |
| `lora_crc_err` | `lora_test_task` (`lora.c`) | Jumlah paket ditolak karena CRC error (jika CRC diaktifkan). |
| `lora_opmode` | Register `0x01` RFM95W | Mode radio terakhir (dibaca tiap ~1 detik). Nilai normal LoRa RX Continuous adalah **`133` (`0x85`)**. |
| `lora_stk_min` | FreeRTOS `uxTaskGetStackHighWaterMark` | Sisa stack minimum `lora_test_task` (dalam satuan *word* = 4 byte). Waspada jika turun mendekati `< 50` word. |
| `poll_hb` | `HeaderController` `Timer` | Naik ~4 per detik (tiap 250 ms). |
| `ui_hb` | Thread `MicroUI` (`AppController`) | Naik ~1 per detik. Membuktikan event queue & render `MicroUI` tidak macet. |
| `heap_free` | Java `Runtime.freeMemory()` | Sisa Java heap (dari total ~128 KB). |
| `native_free` / `native_min` | FreeRTOS `xPortGetFreeHeapSize()` | Sisa native heap FreeRTOS saat ini dan rekor terendahnya. |
| `ram_q` / `sf_q` / `drops` | `MqttSubscribeService` | Antrean RAM, Store-and-Forward offline, dan paket terbuang. |
| `cpu_pct` | `cpuload_get()` | Persentase pemakaian CPU MCU. |

---

## 4. Cara Membaca Hasil Diagnosis Saat Terjadi Freeze

Buka 10–20 baris terakhir dari `sys_diag.log` tepat saat data sensor berhenti masuk, lalu cocokkan dengan pola berikut:

1. **`sys_diag.log` tetap lanjut tiap 1 detik, tetapi `lora_hb` berhenti naik (atau `lora_spi_err` naik):**
   - Masalah ada di **driver LoRa / bus SPI1 (`lora.c`)** (`lora_test_task` macet saat transaksi SPI atau kehabisan stack bila `lora_stk_min` mendekati `0`).

2. **`sys_diag.log` tetap lanjut, `lora_hb` terus naik, tetapi `lora_rx` berhenti naik dan `lora_opmode != 133`:**
   - **Modul RFM95W keluar dari mode `RX_CONTINUOUS`** (misalnya setelah tabrakan paket atau glitch radio), sehingga MCU sebenarnya sehat tetapi radio LoRa tidak lagi mendengarkan paket.

3. **`sys_diag.log` tetap lanjut, `lora_rx` terus naik, tetapi `ui_hb` berhenti naik:**
   - **Thread UI (`MicroUI`) yang nge-freeze** atau event queue `MicroUI.callSerially` tersumbat.

4. **`sys_diag.log` ikut berhenti total di detik yang sama dengan data sensor terakhir:**
   - Lihat tren `heap_free` dan `native_free`/`native_min` sebelum berhenti:
     - Jika salah satunya turun terus hingga mendekati `0` → **kebocoran/kehabisan memori (OOM)**.
     - Jika `heap_free` dan `native_free` masih aman → kemungkinan besar **worker MQTT / koneksi Wi-Fi macet** (misalnya socket TCP *half-open* saat `client.publish`/`connect`) atau deadlock antar-thread.
   - Cek layar LCD pada board: jika jam di header masih berubah saat `sys_diag.log` berhenti, berarti hanya **jalur MQTT/Wi-Fi** yang macet sementara UI masih hidup.
