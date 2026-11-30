package com.parking.parkinglot.common;

public class UserDto {

    Long id;
    String email;
    String username;

    public UserDto(Long id, String username, String email) {
        this.email = email;
        this.username = username;
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }
}
