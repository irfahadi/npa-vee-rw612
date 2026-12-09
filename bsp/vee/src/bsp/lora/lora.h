#ifndef LORA_H
#define LORA_H

#include <stdbool.h>
#include <stdint.h>

typedef struct
{
    uint8_t node_id;
    uint8_t node_target;

    int16_t soil_moisture;
    int16_t soil_temperature;
    int16_t conductivity;
    int16_t soil_ph;
    int16_t nitrogen;
    int16_t phosphorus;
    int16_t potassium;
    int16_t air_temperature;
    int16_t air_humidity;
    int16_t light_intensity;

    int32_t rssi;
    int32_t snr_quarter_db;

    uint32_t sequence;
    bool available;

} lora_latest_data_t;

typedef struct
{
    uint32_t loop_count;
    uint32_t rx_total;
    uint32_t spi_error_count;
    uint32_t crc_error_count;
    uint32_t last_op_mode;
    uint32_t stack_high_water_mark;

} lora_diag_t;

void LORA_Start(void);

bool LORA_CopyLatestData(
    lora_latest_data_t *destination
);

bool LORA_PopPacket(
    lora_latest_data_t *destination
);

uint32_t LORA_GetDroppedCount(void);

void LORA_GetDiagnostics(
    lora_diag_t *destination
);

#endif