package org.example.easydriver.support;

import org.example.easydriver.entity.User;
import org.example.easydriver.enums.Role;

/**
 * Factory for mock {@link User} instances used across tests.
 *
 * <p>Drivers and passengers are now backed by the {@link User} entity (see migration
 * {@code 008-create-users.yaml}). This helper centralises the mock user fixtures so tests
 * do not duplicate the same driver/passenger identities.
 */
public final class MockUsers {

    private MockUsers() {
    }

    public static User driverUser() {
        return User.builder()
                .id(1L)
                .firstName("Younes")
                .lastName("Bahmoun")
                .email("driver@test.com")
                .phone("0612345678")
                .password("password")
                .role(Role.DRIVER)
                .build();
    }

    public static User passengerUser() {
        return User.builder()
                .id(2L)
                .firstName("Salma")
                .lastName("Test")
                .email("passenger@test.com")
                .phone("0698765432")
                .password("password")
                .role(Role.PASSENGER)
                .build();
    }
}
