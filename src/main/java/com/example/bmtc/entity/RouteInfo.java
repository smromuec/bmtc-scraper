package com.example.bmtc.entity;

import java.sql.Timestamp;

/**
 * Entity class representing the Route_Info table in Azure SQL Server database.
 * This class maps to the bmtc_scraper.Route_Info table.
 */
public class RouteInfo {

    // Fields corresponding to table columns
    private Integer id;
    private Integer routeId;
    private String routeNo;
    private String routeName;
    private Integer fromStationId;
    private String fromStation;
    private Integer toStationId;
    private String toStation;
    private Boolean isActive;
    private Timestamp lastUpdated;
    private Timestamp createdAt;

    // Default constructor
    public RouteInfo() {
    }

    // Constructor with all fields
    public RouteInfo(Integer id, Integer routeId, String routeNo, String routeName,
                     Integer fromStationId, String fromStation, Integer toStationId,
                     String toStation, Boolean isActive, Timestamp lastUpdated,
                     Timestamp createdAt) {
        this.id = id;
        this.routeId = routeId;
        this.routeNo = routeNo;
        this.routeName = routeName;
        this.fromStationId = fromStationId;
        this.fromStation = fromStation;
        this.toStationId = toStationId;
        this.toStation = toStation;
        this.isActive = isActive;
        this.lastUpdated = lastUpdated;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getRouteId() {
        return routeId;
    }

    public void setRouteId(Integer routeId) {
        this.routeId = routeId;
    }

    public String getRouteNo() {
        return routeNo;
    }

    public void setRouteNo(String routeNo) {
        this.routeNo = routeNo;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public Integer getFromStationId() {
        return fromStationId;
    }

    public void setFromStationId(Integer fromStationId) {
        this.fromStationId = fromStationId;
    }

    public String getFromStation() {
        return fromStation;
    }

    public void setFromStation(String fromStation) {
        this.fromStation = fromStation;
    }

    public Integer getToStationId() {
        return toStationId;
    }

    public void setToStationId(Integer toStationId) {
        this.toStationId = toStationId;
    }

    public String getToStation() {
        return toStation;
    }

    public void setToStation(String toStation) {
        this.toStation = toStation;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Timestamp getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Timestamp lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "RouteInfo{" +
                "id=" + id +
                ", routeId=" + routeId +
                ", routeNo='" + routeNo + '\'' +
                ", routeName='" + routeName + '\'' +
                ", fromStationId=" + fromStationId +
                ", fromStation='" + fromStation + '\'' +
                ", toStationId=" + toStationId +
                ", toStation='" + toStation + '\'' +
                ", isActive=" + isActive +
                ", lastUpdated=" + lastUpdated +
                ", createdAt=" + createdAt +
                '}';
    }
}