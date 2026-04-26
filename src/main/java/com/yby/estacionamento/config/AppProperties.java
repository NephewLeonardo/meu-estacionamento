package com.yby.estacionamento.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AppProperties {

    private final int parkingCapacity;
    private final String appName;
    private final String organization;

    public AppProperties(@Value("${parking.capacity:20}") int parkingCapacity,
                         @Value("${app.name:Meu Estacionamento}") String appName,
                         @Value("${app.organization:YBY STUDIOS GROUP}") String organization) {
        this.parkingCapacity = parkingCapacity;
        this.appName = appName;
        this.organization = organization;
    }

    public int getParkingCapacity() {
        return parkingCapacity;
    }

    public String getAppName() {
        return appName;
    }

    public String getOrganization() {
        return organization;
    }
}
