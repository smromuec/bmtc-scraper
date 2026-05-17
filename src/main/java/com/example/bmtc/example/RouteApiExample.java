package com.example.bmtc.example;

import com.example.bmtc.RouteFetchService;
import java.util.logging.Logger;

/**
 * Example class demonstrating how to fetch all routes from the BMTC API
 * and save them to the database using parallel processing.
 */
public class RouteApiExample {

    // Logger for this class
    private static final Logger LOGGER = Logger.getLogger(RouteApiExample.class.getName());

    public static void main(String[] args) {
        LOGGER.info("Starting BMTC Route API fetch example...");

        // Create and run the route fetch service
        RouteFetchService service = new RouteFetchService();
        service.fetchAndSaveAllRoutes();

        LOGGER.info("Route API fetch example completed.");
    }
}