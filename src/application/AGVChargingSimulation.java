package application;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

class ChargingStation {
    private final int id;
    public static final String RESET = "\u001B[0m";
    public static final String GREEN = "\u001B[32m";

    public ChargingStation(int id) {
        this.id = id;
    }

    public void charge(String agv) {
        System.out.println(agv + " started charging at station " + id);
        try {
            // Simulate variable charging time (e.g., 2-5 seconds)
            //Thread.sleep(ThreadLocalRandom.current().nextInt(6000, 10000));
        	Thread.sleep(60000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println(GREEN+agv + " finished charging at station " + id+RESET);
    }
}

class ChargeTask implements Runnable {
    private final BlockingQueue<ChargingStation> stations;
    private final String agv;
    private final long maxWaitTime;
	public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String BLUE = "\u001B[34m";
    public ChargeTask(BlockingQueue<ChargingStation> stations, String agv, long maxWaitTime) {
        this.stations = stations;
        this.agv = agv;
        this.maxWaitTime = maxWaitTime;
    }

    @Override
    public void run() {
        long startWait = System.currentTimeMillis();
        System.out.println(BLUE+agv + " arrived and waiting for charging station..."+RESET);
        try {
            // Wait for an available station up to maxWaitTime
            ChargingStation station = stations.poll(maxWaitTime, TimeUnit.MILLISECONDS);
            if (station == null) {
                long waited = System.currentTimeMillis() - startWait;
                System.out.println(RED+agv + " left the queue after waiting " + (waited / 1000) + " seconds."+RESET);
                return;
            }
            long waited = System.currentTimeMillis() - startWait;
            System.out.println(agv + " waited " + (waited / 1000) + " seconds before charging.");
            station.charge(agv);
            // Return the station to the queue
            stations.put(station);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

public class AGVChargingSimulation {
    public static void main(String[] args) throws InterruptedException {
        int numStations = 2; // N available charging stations
        int numAGVs = 6;    // K AGVs arriving
        int maxConcurrentTasks = 5; // M tasks running in parallel

        BlockingQueue<ChargingStation> stations = new ArrayBlockingQueue<>(numStations);
        for (int i = 1; i <= numStations; i++) {
            stations.add(new ChargingStation(i));
        }

        ExecutorService executor = Executors.newFixedThreadPool(maxConcurrentTasks);

        long maxWaitTime = 1 * 60 * 1000; // 1 minutes in milliseconds
        AtomicInteger agvCounter = new AtomicInteger(1);

        // Simulate AGVs arriving at random intervals
        for (int i = 0; i < numAGVs; i++) {
            String agvName = "AGV-" + agvCounter.getAndIncrement();
            executor.submit(new ChargeTask(stations, agvName, maxWaitTime));

            // Random arrival interval between 0.5 to 2 seconds (for demo; adjust for real simulation)
            Thread.sleep(ThreadLocalRandom.current().nextInt(500, 2000));
        }

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.MINUTES);
        System.out.println("Simulation finished.");
    }
}
