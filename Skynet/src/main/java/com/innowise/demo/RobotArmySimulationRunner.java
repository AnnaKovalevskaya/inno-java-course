package com.innowise.demo;

import com.innowise.demo.factory.Factory;
import com.innowise.demo.faction.Faction;

import java.util.concurrent.CyclicBarrier;
import java.util.logging.Logger;

public class RobotArmySimulationRunner {
  private static final Logger logger = Logger.getLogger(RobotArmySimulationRunner.class.getName());

  private final int days;
  private final Factory factory;
  private final Faction faction1;
  private final Faction faction2;
  private final CyclicBarrier barrier;

  public RobotArmySimulationRunner(int days) {
    this.days = days;
    this.barrier = new CyclicBarrier(3);
    this.factory = new Factory(barrier, days);
    this.faction1 = new Faction("World", factory, barrier, days, 1);
    this.faction2 = new Faction("Wednesday", factory, barrier, days, 2);
  }

  public Faction getFaction1() {
    return faction1;
  }

  public Faction getFaction2() {
    return faction2;
  }

  public void runSimulation() throws InterruptedException {
    Thread factoryThread = new Thread(factory, "Factory");
    Thread faction1Thread = new Thread(faction1, faction1.getName());
    Thread faction2Thread = new Thread(faction2, faction2.getName());

    factoryThread.start();
    faction1Thread.start();
    faction2Thread.start();

    factoryThread.join();
    faction1Thread.join();
    faction2Thread.join();

    int robots1 = faction1.getRobotsBuilt();
    int robots2 = faction2.getRobotsBuilt();

    String winner;
    if (robots1 > robots2) {
      winner = faction1.getName();
    } else if (robots2 > robots1) {
      winner = faction2.getName();
    } else {
      winner = "Tie";
    }

    logger.info(() -> "Winner: " + winner + ", " + faction1.getName() + " robots: " + robots1 + ", " + faction2.getName() + " robots: " + robots2);
  }
}