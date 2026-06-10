package com.ecommerce.user.domain.model;

import com.ecommerce.user.domain.exception.MaxAddressesException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class User {

    private static final int MAX_ADDRESSES = 5;

    private UserId id;
    private Email email;
    private EncodedPassword password;
    private String fullName;
    private Role role;
    private List<Address> addresses;
    private boolean active;

    private User() {
    }

    public static User create(Email email, EncodedPassword password, String fullName, Role role) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name must not be blank");
        }
        User user = new User();
        user.id = UserId.newId();
        user.email = email;
        user.password = password;
        user.fullName = fullName;
        user.role = role;
        user.addresses = new ArrayList<>();
        user.active = true;
        return user;
    }

    public static User reconstitute(UserId id, Email email, EncodedPassword password,
                                     String fullName, Role role,
                                     List<Address> addresses, boolean active) {
        User user = new User();
        user.id = id;
        user.email = email;
        user.password = password;
        user.fullName = fullName;
        user.role = role;
        user.addresses = new ArrayList<>(addresses);
        user.active = active;
        return user;
    }

    public void changePassword(EncodedPassword newPassword) {
        this.password = newPassword;
    }

    public void addAddress(Address address) {
        if (addresses.size() >= MAX_ADDRESSES) {
            throw new MaxAddressesException();
        }
        addresses.add(address);
    }

    public void removeAddress(int index) {
        if (index < 0 || index >= addresses.size()) {
            throw new IllegalArgumentException(
                    "Address index out of range: " + index + " (size=" + addresses.size() + ")");
        }
        addresses.remove(index);
    }

    public void updateProfile(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name must not be blank");
        }
        this.fullName = fullName;
    }

    public void deactivate() {
        this.active = false;
    }

    // Getters

    public UserId getId() {
        return id;
    }

    public Email getEmail() {
        return email;
    }

    public EncodedPassword getPassword() {
        return password;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() {
        return role;
    }

    public List<Address> getAddresses() {
        return Collections.unmodifiableList(addresses);
    }

    public boolean isActive() {
        return active;
    }
}
