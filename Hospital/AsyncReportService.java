package Hospital;


import java.util.concurrent.*;

public class AsyncReportService {

    private final HospitalAnalytics analytics;

    public AsyncReportService(HospitalAnalytics analytics) {
        this.analytics = analytics;
    }

    public void generateAsyncReport() {

        System.out.println("\nGenerating Async Report...");

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {

            // TASK 1: Calculate appointment statistics

            Callable<String> statisticsTask = () -> {

                return """
                        APPOINTMENT STATISTICS
                        Total Appointments : %d
                        Booked Appointments: %d
                        Cancelled          : %d
                        """.formatted(
                        analytics.totalAppointments(),
                        analytics.bookedAppointments(),
                        analytics.cancelledAppointments()
                );
            };

            Future<String> statisticsFuture =
                    executor.submit(statisticsTask);

            // TASK 2: Calculate revenue asynchronously

            CompletableFuture<Double> revenueFuture =
                    CompletableFuture.supplyAsync(
                            analytics::totalRevenue,
                            executor
                    );

            // Transform revenue result

            CompletableFuture<String> formattedRevenue =
                    revenueFuture.thenApply(
                            revenue -> "Total Revenue: Rs." + revenue
                    );

            // Display revenue result

            CompletableFuture<Void> displayRevenue =
                    formattedRevenue.thenAccept(
                            System.out::println
                    );

            // Get statistics

            System.out.println(statisticsFuture.get());

            // Wait for revenue task

            displayRevenue.get();

            System.out.println(
                    "Asynchronous Report Generated Successfully!"
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            System.out.println("Report generation interrupted!");

        } catch (ExecutionException e) {

            System.out.println("Error: " + e.getMessage());

        } finally {

            executor.shutdown();
        }
    }
}

