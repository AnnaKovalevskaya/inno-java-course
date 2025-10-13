package com.innowise.demo.factory;

import com.innowise.demo.model.PartType;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.BrokenBarrierException;
import java.util.logging.Logger;

public class Factory implements Runnable {
    private static final Logger logger = Logger.getLogger(Factory.class.getName());

    private final List<PartType> partsForFaction1 = Collections.synchronizedList(new ArrayList<>());
    private final List<PartType> partsForFaction2 = Collections.synchronizedList(new ArrayList<>());

    private final CyclicBarrier barrier;
    private final int days;
    private final Object partsLock = new Object();
    private int nextFactionToTake = 1;

    public Factory(CyclicBarrier barrier, int days) {
        this.barrier = barrier;
        this.days = days;
    }

    private void produceAndDistributeParts() {
        List<PartType> allParts = new ArrayList<>();
        int count = ThreadLocalRandom.current().nextInt(1, 11);
        for (int i = 0; i < count; i++) {
            allParts.add(PartType.values()[ThreadLocalRandom.current().nextInt(PartType.values().length)]);
        }

        synchronized (partsLock) {
            partsForFaction1.clear();
            partsForFaction2.clear();
            for (int i = 0; i < allParts.size(); i++) {
                if (i % 2 == 0) {
                    partsForFaction1.add(allParts.get(i));
                } else {
                    partsForFaction2.add(allParts.get(i));
                }
            }
        }

        logger.info(() -> "Produced " + count + " parts, distributed: Faction1=" + partsForFaction1.size() + ", Faction2=" + partsForFaction2.size());
    }

    public List<PartType> takeParts(int maxCount, int factionId) throws InterruptedException {
        synchronized (partsLock) {
            while (factionId != nextFactionToTake) {
                partsLock.wait();
            }
            List<PartType> source = (factionId == 1) ? partsForFaction1 : partsForFaction2;
            int takeCount = Math.min(maxCount, source.size());
            List<PartType> taken = new ArrayList<>(source.subList(0, takeCount));
            source.subList(0, takeCount).clear();
            nextFactionToTake = (nextFactionToTake == 1) ? 2 : 1;
            partsLock.notifyAll();
            return taken;
        }
    }

    @Override
    public void run() {
        try {
            for (int day = 0; day < days; day++) {
                produceAndDistributeParts();
                try {
                    barrier.await(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (java.util.concurrent.TimeoutException e) {
                    logger.severe("Timeout waiting at barrier in " + Thread.currentThread().getName());
                    return;
                }
                try {
                    barrier.await(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (java.util.concurrent.TimeoutException e) {
                    logger.severe("Timeout waiting at barrier in " + Thread.currentThread().getName());
                    return;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warning("Factory thread interrupted");
        } catch (BrokenBarrierException e) {
            logger.severe("Barrier broken in Factory");
        }
    }
}
