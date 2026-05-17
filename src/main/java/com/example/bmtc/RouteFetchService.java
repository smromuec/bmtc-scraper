package com.example.bmtc;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.example.bmtc.dao.RouteInfoDao;
import com.example.bmtc.entity.RouteInfo;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * Service to fetch all routes from the BMTC API and save them to the database.
 * Uses parallel processing for efficient database operations.
 */
public class RouteFetchService {

    // Logger for this class
    private static final Logger LOGGER = Logger.getLogger(RouteFetchService.class.getName());

    private static final String API_URL = "https://bmtcmobileapi.karnataka.gov.in/WebAPI/GetAllRouteList";
    private static final Gson GSON = new Gson();
    private static final int THREAD_POOL_SIZE = 10; // Adjust based on your needs

    /**
     * Fetches all routes from the API and saves them to the database.
     * Uses parallel processing for database operations.
     */
    public void fetchAndSaveAllRoutes() {
        List<RouteInfo> routes = fetchRoutesFromApi();
        if (routes == null || routes.isEmpty()) {
            LOGGER.info("No routes fetched from API.");
            return;
        }

        LOGGER.info("Fetched {0} routes from API. Saving to database...", routes.size());
        saveRoutesToDatabase(routes);
        LOGGER.info("Finished saving routes to database.");
    }

    /**
     * Fetches routes from the BMTC API.
     *
     * @return List of RouteInfo objects, or null if an error occurred
     */
    private List<RouteInfo> fetchRoutesFromApi() {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(API_URL);

            // Add headers as seen in the cURL command
            httpPost.addHeader("Accept", "application/json, text/plain, */*");
            httpPost.addHeader("Accept-Language", "en-GB,en-US;q=0.9,en;q=0.8,hi;q=0.7");
            httpPost.addHeader("Connection", "keep-alive");
            httpPost.addHeader("Content-Length", "0");
            httpPost.addHeader("Content-Type", "application/json");
            httpPost.addHeader("Origin", "https://nammabmtcapp.karnataka.gov.in");
            httpPost.addHeader("Referer", "https://nammabmtcapp.karnataka.gov.in/");
            httpPost.addHeader("Sec-Fetch-Dest", "empty");
            httpPost.addHeader("Sec-Fetch-Mode", "cors");
            httpPost.addHeader("Sec-Fetch-Site", "same-site");
            httpPost.addHeader("User-Agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36");
            httpPost.addHeader("deviceType", "WEB");
            httpPost.addHeader("lan", "en");
            httpPost.addHeader("sec-ch-ua", "\"Google Chrome\";v=\"147\", \"Not.A/Brand\";v=\"8\", \"Chromium\";v=\"147\"");
            httpPost.addHeader("sec-ch-ua-mobile", "?0");
            httpPost.addHeader("sec-ch-ua-platform", "\"macOS\"");

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    String result = EntityUtils.toString(entity);
                    JsonObject jsonObject = GSON.fromJson(result, JsonObject.class);

                    if (jsonObject.has("data")) {
                        JsonArray dataArray = jsonObject.getAsJsonArray("data");
                        List<RouteInfo> routes = new ArrayList<>();

                        for (JsonElement element : dataArray) {
                            JsonObject routeObj = element.getAsJsonObject();
                            RouteInfo route = convertJsonToRouteInfo(routeObj);
                            if (route != null) {
                                routes.add(route);
                            }
                        }

                        return routes;
                    } else {
                        LOGGER.severe("API response does not contain 'data' field: " + result);
                        return null;
                    }
                } else {
                    LOGGER.severe("Empty response from API");
                    return null;
                }
            }
        } catch (Exception e) {
            LOGGER.severe("Error fetching routes from API: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Converts a JSON object to a RouteInfo entity.
     *
     * @param routeObj JSON object representing a route
     * @return RouteInfo object, or null if conversion failed
     */
    private RouteInfo convertJsonToRouteInfo(JsonObject routeObj) {
        try {
            RouteInfo route = new RouteInfo();

            // Map fields from JSON to RouteInfo
            // Note: The API doesn't return all fields that RouteInfo expects,
            // so we'll set what we can and leave others as null/default

            if (routeObj.has("routeid")) {
                route.setRouteId(routeObj.get("routeid").getAsInt());
            }

            if (routeObj.has("routeno")) {
                route.setRouteNo(routeObj.get("routeno").getAsString());
            }

            if (routeObj.has("routename")) {
                route.setRouteName(routeObj.get("routename").getAsString());
            }

            if (routeObj.has("fromstationid")) {
                route.setFromStationId(routeObj.get("fromstationid").getAsInt());
            }

            if (routeObj.has("fromstation")) {
                route.setFromStation(routeObj.get("fromstation").getAsString());
            }

            if (routeObj.has("tostationid")) {
                route.setToStationId(routeObj.get("tostationid").getAsInt());
            }

            if (routeObj.has("tostation")) {
                route.setToStation(routeObj.get("tostation").getAsString());
            }

            // Set IsActive to true by default (API doesn't provide this info)
            route.setIsActive(true);

            // Set IDs to null as they are auto-generated by the database
            route.setId(null);

            // Set timestamps to null (will be set by database on insert)
            route.setCreatedAt(null);
            route.setLastUpdated(null);

            return route;
        } catch (Exception e) {
            LOGGER.severe("Error converting JSON to RouteInfo: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Saves a list of routes to the database using parallel processing.
     *
     * @param routes List of RouteInfo objects to save
     */
    private void saveRoutesToDatabase(List<RouteInfo> routes) {
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        List<Runnable> tasks = new ArrayList<>();

        // Create a task for each route
        for (final RouteInfo route : routes) {
            tasks.add(() -> {
                try {
                    RouteInfoDao routeInfoDao = new RouteInfoDao();
                    int generatedId = routeInfoDao.insert(route);
                } catch (Exception e) {
                    LOGGER.severe("Error saving route " + route.getRouteNo() + ": " + e.getMessage());
                }
            });
        }

        // Execute all tasks
        for (Runnable task : tasks) {
            executorService.submit(task);
        }

        // Shutdown and wait for completion
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Main method for testing the service.
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        RouteFetchService service = new RouteFetchService();
        service.fetchAndSaveAllRoutes();
    }
}