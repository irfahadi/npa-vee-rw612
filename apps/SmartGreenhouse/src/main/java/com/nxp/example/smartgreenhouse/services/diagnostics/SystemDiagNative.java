package com.nxp.example.smartgreenhouse.services.diagnostics;

/**
 * Native bridge to read FreeRTOS heap and CPU load diagnostics from the RW612 BSP.
 */
public final class SystemDiagNative {

    private static final int DEFAULT_TOTAL_NATIVE_HEAP_BYTES = 115712;

    private SystemDiagNative() {
    }

    public static int getFreeNativeHeapBytes() {
        try {
            return getFreeNativeHeapNative();
        } catch (LinkageError error) {
            return -1;
        }
    }

    public static int getMinFreeNativeHeapBytes() {
        try {
            return getMinFreeNativeHeapNative();
        } catch (LinkageError error) {
            return -1;
        }
    }

    public static int getTotalNativeHeapBytes() {
        try {
            return getTotalNativeHeapNative();
        } catch (LinkageError error) {
            return DEFAULT_TOTAL_NATIVE_HEAP_BYTES;
        }
    }

    public static int getCpuLoadPercent() {
        try {
            return getCpuLoadPercentNative();
        } catch (LinkageError error) {
            return -1;
        }
    }

    private static native int getFreeNativeHeapNative();

    private static native int getMinFreeNativeHeapNative();

    private static native int getTotalNativeHeapNative();

    private static native int getCpuLoadPercentNative();
}
