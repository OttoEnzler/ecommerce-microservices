package com.ecommerce.user.infrastructure.persistence.mapper;

import com.ecommerce.user.domain.model.*;
import com.ecommerce.user.infrastructure.persistence.entity.AddressEmbeddable;
import com.ecommerce.user.infrastructure.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserPersistenceMapper {

    public UserEntity toEntity(User user) {
        List<AddressEmbeddable> addresses = user.getAddresses().stream()
                .map(a -> new AddressEmbeddable(a.street(), a.city(), a.state(), a.zipCode(), a.country()))
                .collect(Collectors.toList());

        return UserEntity.builder()
                .id(user.getId().value())
                .email(user.getEmail().value())
                .password(user.getPassword().value())
                .fullName(user.getFullName())
                .role(user.getRole())
                .addresses(addresses)
                .active(user.isActive())
                .build();
    }

    public User toDomain(UserEntity entity) {
        List<Address> addresses = entity.getAddresses() == null
                ? List.of()
                : entity.getAddresses().stream()
                        .map(a -> new Address(a.getStreet(), a.getCity(), a.getState(), a.getZipCode(), a.getCountry()))
                        .collect(Collectors.toList());

        return User.reconstitute(
                new UserId(entity.getId()),
                new Email(entity.getEmail()),
                EncodedPassword.fromHash(entity.getPassword()),
                entity.getFullName(),
                entity.getRole(),
                addresses,
                entity.isActive()
        );
    }
}
