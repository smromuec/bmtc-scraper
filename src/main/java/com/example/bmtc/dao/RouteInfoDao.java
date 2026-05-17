package com.example.bmtc.dao;

import com.example.bmtc.config.DatabaseConfig;
import com.example.bmtc.entity.RouteInfo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for RouteInfo entity.
 * Provides methods to read and write RouteInfo records to/from the database.
 */
public class RouteInfoDao {

    /**
     * Inserts a new RouteInfo record into the database.
     *
     * @param routeInfo The RouteInfo object to insert
     * @return The generated ID of the inserted record
     * @throws SQLException if a database access error occurs
     */
    public int insert(RouteInfo routeInfo) throws SQLException {
        String sql = "INSERT INTO bmtc_scraper.Route_Info " +
                "(RouteId, RouteNo, RouteName, FromStationId, FromStation, " +
                "ToStationId, ToStation, IsActive) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, routeInfo.getRouteId());
            statement.setString(2, routeInfo.getRouteNo());
            statement.setString(3, routeInfo.getRouteName());
            statement.setInt(4, routeInfo.getFromStationId());
            statement.setString(5, routeInfo.getFromStation());
            statement.setInt(6, routeInfo.getToStationId());
            statement.setString(7, routeInfo.getToStation());
            statement.setBoolean(8, routeInfo.getIsActive());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating route info failed, no rows affected.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Creating route info failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Retrieves a RouteInfo record by its ID.
     *
     * @param id The ID of the record to retrieve
     * @return The RouteInfo object, or null if not found
     * @throws SQLException if a database access error occurs
     */
    public RouteInfo findById(int id) throws SQLException {
        String sql = "SELECT Id, RouteId, RouteNo, RouteName, FromStationId, FromStation, " +
                "ToStationId, ToStation, IsActive, LastUpdated, CreatedAt " +
                "FROM bmtc_scraper.Route_Info WHERE Id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToRouteInfo(resultSet);
                }
                return null;
            }
        }
    }

    /**
     * Retrieves all active RouteInfo records from the database.
     *
     * @return List of all active RouteInfo objects
     * @throws SQLException if a database access error occurs
     */
    public List<RouteInfo> findAllActive() throws SQLException {
        String sql = "SELECT Id, RouteId, RouteNo, RouteName, FromStationId, FromStation, " +
                "ToStationId, ToStation, IsActive, LastUpdated, CreatedAt " +
                "FROM bmtc_scraper.Route_Info WHERE IsActive = 1";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            List<RouteInfo> routeInfos = new ArrayList<>();
            while (resultSet.next()) {
                routeInfos.add(mapResultSetToRouteInfo(resultSet));
            }
            return routeInfos;
        }
    }

    /**
     * Updates an existing RouteInfo record in the database.
     *
     * @param routeInfo The RouteInfo object with updated values
     * @return true if the update was successful, false otherwise
     * @throws SQLException if a database access error occurs
     */
    public boolean update(RouteInfo routeInfo) throws SQLException {
        String sql = "UPDATE bmtc_scraper.Route_Info SET " +
                "RouteId = ?, RouteNo = ?, RouteName = ?, FromStationId = ?, FromStation = ?, " +
                "ToStationId = ?, ToStation = ?, IsActive = ?, LastUpdated = GETDATE() " +
                "WHERE Id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, routeInfo.getRouteId());
            statement.setString(2, routeInfo.getRouteNo());
            statement.setString(3, routeInfo.getRouteName());
            statement.setInt(4, routeInfo.getFromStationId());
            statement.setString(5, routeInfo.getFromStation());
            statement.setInt(6, routeInfo.getToStationId());
            statement.setString(7, routeInfo.getToStation());
            statement.setBoolean(8, routeInfo.getIsActive());
            statement.setInt(9, routeInfo.getId());

            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * Deletes a RouteInfo record from the database by its ID.
     *
     * @param id The ID of the record to delete
     * @return true if the deletion was successful, false otherwise
     * @throws SQLException if a database access error occurs
     */
    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM bmtc_scraper.Route_Info WHERE Id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * Maps a ResultSet to a RouteInfo object.
     *
     * @param resultSet The ResultSet to map
     * @return The mapped RouteInfo object
     * @throws SQLException if a database access error occurs
     */
    private RouteInfo mapResultSetToRouteInfo(ResultSet resultSet) throws SQLException {
        RouteInfo routeInfo = new RouteInfo();
        routeInfo.setId(resultSet.getInt("Id"));
        routeInfo.setRouteId(resultSet.getInt("RouteId"));
        routeInfo.setRouteNo(resultSet.getString("RouteNo"));
        routeInfo.setRouteName(resultSet.getString("RouteName"));
        routeInfo.setFromStationId(resultSet.getInt("FromStationId"));
        routeInfo.setFromStation(resultSet.getString("FromStation"));
        routeInfo.setToStationId(resultSet.getInt("ToStationId"));
        routeInfo.setToStation(resultSet.getString("ToStation"));
        routeInfo.setIsActive(resultSet.getBoolean("IsActive"));
        routeInfo.setLastUpdated(resultSet.getTimestamp("LastUpdated"));
        routeInfo.setCreatedAt(resultSet.getTimestamp("CreatedAt"));
        return routeInfo;
    }
}