package br.com.henrique.campusbooking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.booking")
public record BookingProperties(int maxFutureReservations, int maxDaysAhead) {}
