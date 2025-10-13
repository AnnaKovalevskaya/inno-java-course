package com.innowise.demo.faction;

import com.innowise.demo.factory.Factory;
import com.innowise.demo.model.PartType;

import java.util.*;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.BrokenBarrierException;
import java.util.logging.Logger;

public class Faction implements Runnable {
    private static final Logger logger = Logger.getLogger(Faction.class.getName());

    private final String name;
    private final Factory factory;
    private final CyclicBarrier barrier;
    private final int days;
    private final int factionId;

    private final Map<PartType, Integer> inventory = new EnumMap<>(PartType.class);
    private int robotsBuilt = 0;

    public Faction(String name, Factory factory, CyclicBarrier barrier, int days, int factionId) {
        this.name = name;
        this.factory = factory;
        this.barrier = barrier;
        this.days = days;
        this.factionId = factionId;
        for (PartType pt : PartType.values()) {
            inventory.put(pt, 0);
        }
    }

    private void addPartsToInventory(List<PartType> parts) {
        synchronized (inventory) {
            for (PartType part : parts) {
                inventory.put(part, inventory.get(part) + 1);
            }
        }
    }

    private void buildRobots() {
        int possible;
        synchronized (inventory) {

            boolean canBuild = true;
            for (PartType pt : PartType.values()) {
                if (inventory.getOrDefault(pt, 0) < 1) {
                    canBuild = false;
                    break;
                }
            }
            if (!canBuild) {
                logger.fine(() -> name + " cannot build robots today. Inventory: " + inventory);
                return;
            }

            possible = inventory.values().stream().min(Integer::compareTo).orElse(0);
            if (possible > 0) {
                robotsBuilt += possible;
                for (PartType pt : PartType.values()) {
                    inventory.put(pt, inventory.get(pt) - possible);
                }
            }
        }
        if (possible > 0) {
            logger.info(() -> name + " built " + possible + " robots. Total: " + robotsBuilt);
        }
    }

    @Override
    public void run() {
        try {
            for (int day = 0; day < days; day++) {
                try {
                    barrier.await(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (java.util.concurrent.TimeoutException e) {
                    logger.severe("Timeout waiting at barrier in " + Thread.currentThread().getName());
                    return;
                }

                List<PartType> taken;
                try {
                    taken = factory.takeParts(5, factionId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.warning(name + " interrupted while waiting to take parts");
                    return;
                }
                addPartsToInventory(taken);

                try {
                    barrier.await(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (java.util.concurrent.TimeoutException e) {
                    logger.severe("Timeout waiting at barrier in " + Thread.currentThread().getName());
                    return;
                }
                buildRobots();
                try {
                    barrier.await(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (java.util.concurrent.TimeoutException e) {
                    logger.severe("Timeout waiting at barrier in " + Thread.currentThread().getName());
                    return;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warning(name + " thread interrupted");
        } catch (BrokenBarrierException e) {
            logger.severe(name + " barrier broken");
        }
    }

    public int getRobotsBuilt() {
        return robotsBuilt;
    }

    public String getName() {
        return name;
    }
}