package com.example.bmtc.example;

import com.example.bmtc.config.DatabaseConfig;
import com.example.bmtc.dao.RouteInfoDao;
import com.example.bmtc.entity.RouteInfo;

import java.sql.Timestamp;
import java.util.List;
import java.util.logging.Logger;

/**
 * Example class demonstrating how to use the database configuration, entity, and DAO
 * to read and write RouteInfo records to/from Azure SQL Server database.
 */
public class DatabaseExample {

    // Logger for this class
    private static final Logger LOGGER = Logger.getLogger(DatabaseExample.class.getName());

    public static void main(String[] args) {
        // Database configuration is loaded automatically from application.properties
        // No need to call setConnectionParameters here unless you want to override values.

        try {
            RouteInfoDao routeInfoDao = new RouteInfoDao();

            // Example 1: Insert a new route
            LOGGER.info("Inserting a new route...");
            RouteInfo newRoute = new RouteInfo();
            newRoute.setRouteId(12345);
            newRoute.setRouteNo("89-C UP");
            newRoute.setRouteName("KBS-CVN");
            newRoute.setFromStationId(1);
            newRoute.setFromStation("Kempegowda Bus Station");
            newRoute.setToStationId(2);
            newRoute.setToStation("Kengeri");
            newRoute.setIsActive(true);

            int routeId = routeInfoDao.insert(newRoute);
            LOGGER.info("Inserted route with ID: {0}", routeId);

            // Example 2: Read the route we just inserted
            LOGGER.info("\nReading route by ID...");
            RouteInfo retrievedRoute = routeInfoDao.findById(routeId);
            if (retrievedRoute != null) {
                LOGGER.info("Retrieved route: {0}", retrievedRoute);
            } else {
                LOGGER.info("Route not found.");
            }

            // Example 3: Update the route
            LOGGER.info("\nUpdating route...");
            retrievedRoute.setRouteName("KBS-CVN Updated");
            boolean updateSuccess = routeInfoDao.update(retrievedRoute);
            LOGGER.info("Update successful: {0}", updateSuccess);

            // Example 4: Read all active routes
            LOGGER.info("\nReading all active routes...");
            List<RouteInfo> activeRoutes = routeInfoDao.findAllActive();
            LOGGER.info("Found {0} active routes:", activeRoutes.size());
            for (RouteInfo route : activeRoutes) {
                LOGGER.info("  - {0}", route);
            }

            // Example 5: Delete the route (commented out for safety)
            // LOGGER.info("\nDeleting route...");
            // boolean deleteSuccess = routeInfoDao.deleteById(routeId);
            // LOGGER.info("Delete successful: {0}", deleteSuccess);

        } catch (Exception e) {
            LOGGER.severe("Database error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Shutdown the connection pool when the application is done.
            // In a long-running application, you would shut down the pool when the application terminates.
            DatabaseConfig.shutdown();
        }
    }
}