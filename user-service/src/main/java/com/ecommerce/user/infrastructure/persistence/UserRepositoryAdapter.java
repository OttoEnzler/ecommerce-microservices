package com.ecommerce.user.infrastructure.persistence;

import com.ecommerce.user.domain.model.Email;
import com.ecommerce.user.domain.model.Role;
import com.ecommerce.user.domain.model.User;
import com.ecommerce.user.domain.model.UserId;
import com.ecommerce.user.domain.repository.UserRepository;
import com.ecommerce.user.infrastructure.persistence.entity.UserEntity;
import com.ecommerce.user.infrastructure.persistence.mapper.UserPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository repo;
    private final UserPersistenceMapper mapper;

    public UserRepositoryAdapter(SpringDataUserRepository repo, UserPersistenceMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);
        UserEntity saved = repo.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(UserId id) {
        return repo.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return repo.findByEmail(email.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return repo.existsByEmail(email.value());
    }

    @Override
    public long countByRole(Role role) {
        return repo.countByRole(role);
    }
}
