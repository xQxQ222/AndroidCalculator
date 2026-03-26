package com.example.calculatorlr1;

public class MemoryHolder {

    private static MemoryHolder memoryHolder;

    private double value;

    private MemoryHolder() {
        value = 0;
    }

    public static MemoryHolder getInstance() {
        if (memoryHolder == null) {
            memoryHolder = new MemoryHolder();
        }
        return memoryHolder;
    }

    public void saveValue(double value) {
        this.value = value;
    }

    public double getMemoryValue() {
        return value;
    }

    public void addToMemory(double value) {
        this.value += value;
    }

    public void subtractFromMemory(double value) {
        this.value -= value;
    }

    public void clear() {
        value = 0;
    }
}
