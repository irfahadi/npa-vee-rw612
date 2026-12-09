package com.nxp.example.smartgreenhouse.services.lora;

public final class LoRaNative {

    public static final int SNAPSHOT_SIZE = 15;

    public static final int INDEX_SEQUENCE = 0;
    public static final int INDEX_NODE_ID = 1;
    public static final int INDEX_NODE_TARGET = 2;
    public static final int INDEX_SOIL_MOISTURE = 3;
    public static final int INDEX_SOIL_TEMPERATURE = 4;
    public static final int INDEX_CONDUCTIVITY = 5;
    public static final int INDEX_SOIL_PH = 6;
    public static final int INDEX_NITROGEN = 7;
    public static final int INDEX_PHOSPHORUS = 8;
    public static final int INDEX_POTASSIUM = 9;
    public static final int INDEX_AIR_TEMPERATURE = 10;
    public static final int INDEX_AIR_HUMIDITY = 11;
    public static final int INDEX_LIGHT_INTENSITY = 12;
    public static final int INDEX_RSSI = 13;
    public static final int INDEX_SNR_QUARTER_DB = 14;

    public static final int DIAG_SIZE = 6;
    public static final int DIAG_INDEX_LOOP_COUNT = 0;
    public static final int DIAG_INDEX_RX_TOTAL = 1;
    public static final int DIAG_INDEX_SPI_ERRORS = 2;
    public static final int DIAG_INDEX_CRC_ERRORS = 3;
    public static final int DIAG_INDEX_LAST_OP_MODE = 4;
    public static final int DIAG_INDEX_STACK_MIN_WORDS = 5;

    private LoRaNative() {}

    public static boolean readLatest(int[] destination) {
        if (destination == null) {
            throw new NullPointerException("Destination tidak boleh null.");
        }

        if (destination.length < SNAPSHOT_SIZE) {
            throw new IllegalArgumentException("Destination harus memiliki minimal " + SNAPSHOT_SIZE + " elemen.");
        }

        return readLatestNative(destination);
    }

    public static boolean popNext(int[] destination) {
        if (destination == null) {
            throw new NullPointerException("Destination tidak boleh null.");
        }

        if (destination.length < SNAPSHOT_SIZE) {
            throw new IllegalArgumentException("Destination harus memiliki minimal " + SNAPSHOT_SIZE + " elemen.");
        }

        return popNextNative(destination);
    }

    public static int getDroppedCount() {
        return getDroppedCountNative();
    }

    public static boolean readDiagnostics(int[] destination) {
        if (destination == null) {
            throw new NullPointerException("Destination tidak boleh null.");
        }

        if (destination.length < DIAG_SIZE) {
            throw new IllegalArgumentException("Destination harus memiliki minimal " + DIAG_SIZE + " elemen.");
        }

        try {
            return readDiagnosticsNative(destination);
        } catch (LinkageError error) {
            return false;
        }
    }

    private static native boolean readLatestNative(
            int[] destination
    );

    private static native boolean popNextNative(
            int[] destination
    );

    private static native int getDroppedCountNative();

    private static native boolean readDiagnosticsNative(
            int[] destination
    );
}