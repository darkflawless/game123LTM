package com.example.myGame.common;

import java.util.Random;
import java.io.Serializable;

/**
 * Deterministic random number generator with fixed seed
 * Ensures same sequence of random numbers across all clients
 */
public class DeterministicRandom implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final long FIXED_SEED = 12345L; // Fixed seed for deterministic behavior
    private transient Random random; // transient to avoid serialization issues
    
    public DeterministicRandom() {
        this.random = new Random(FIXED_SEED);
    }
    
    public DeterministicRandom(long seed) {
        this.random = new Random(seed);
    }
    
    /**
     * Custom serialization to handle transient Random
     */
    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.random = new Random(FIXED_SEED); // Reinitialize with fixed seed
    }
    
    /**
     * Reset random with same seed for deterministic replay
     */
    public void reset() {
        this.random = new Random(FIXED_SEED);
    }
    
    /**
     * Reset with specific seed
     */
    public void reset(long seed) {
        this.random = new Random(seed);
    }
    
    /**
     * Get next float between 0.0 and 1.0
     */
    public float nextFloat() {
        if (random == null) random = new Random(FIXED_SEED);
        return random.nextFloat();
    }
    
    /**
     * Get next float between min and max
     */
    public float nextFloat(float min, float max) {
        if (random == null) random = new Random(FIXED_SEED);
        return min + random.nextFloat() * (max - min);
    }
    
    /**
     * Get next int between 0 and max (exclusive)
     */
    public int nextInt(int max) {
        return random.nextInt(max);
    }
    
    /**
     * Get next int between min and max (inclusive)
     */
    public int nextInt(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
    
    /**
     * Get next boolean
     */
    public boolean nextBoolean() {
        return random.nextBoolean();
    }
    
    /**
     * Get current seed state for debugging
     */
    public void logState(String context) {
        System.out.println("[DETERMINISTIC_RANDOM] " + context + " - Next preview: " + 
            random.nextFloat() + " (This call consumes the value!)");
    }
}