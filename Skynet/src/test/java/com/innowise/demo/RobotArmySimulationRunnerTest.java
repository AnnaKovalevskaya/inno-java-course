package com.innowise.demo;

import com.innowise.demo.RobotArmySimulationRunner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RobotArmySimulationRunnerTest {

    @Test
    public void testSimulationRuns() throws InterruptedException {
        int days = 100;
        RobotArmySimulationRunner runner = new RobotArmySimulationRunner(days);
        runner.runSimulation();

        int worldRobots = runner.getFaction1().getRobotsBuilt();
        int wednesdayRobots = runner.getFaction2().getRobotsBuilt();

        assertTrue(worldRobots >= 0);
        assertTrue(wednesdayRobots >= 0);
        assertTrue(worldRobots > 0 || wednesdayRobots > 0);
    }
}