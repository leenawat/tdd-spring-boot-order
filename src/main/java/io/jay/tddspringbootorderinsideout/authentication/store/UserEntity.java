package io.jay.tddspringbootorderinsideout.authentication.store;

import io.jay.tddspringbootorderinsideout.order.domain.Order;
import io.jay.tddspringbootorderinsideout.authentication.domain.User;
import io.jay.tddspringbootorderinsideout.authentication.domain.UserRole;
import io.jay.tddspringbootorderinsideout.order.store.OrderEntity;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity(name = "users")
@Table(name = "tb_user")
@Getter
@Setter
public class UserEntity {

    private static final Logger logger = LoggerFactory.getLogger(UserEntity.class);

    @Id
    @Column(name = "user_id", length = 36)
    private String id;
    @Column(length = 100)
    private String name;
    @Column(unique = true, length = 255)
    private String email;
    @Column(length = 20)
    private String phone;
    @Column(length = 255)
    private String password;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tb_user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role", length = 20)
    private List<UserRole> roles;

    @OneToMany(mappedBy = "userEntity", orphanRemoval = true)
    private List<OrderEntity> orders = new ArrayList<>();

    public UserEntity(User user) {
        BeanUtils.copyProperties(user, this);
    }

    public UserEntity() {
        this.id = UUID.randomUUID().toString();
        this.roles = new ArrayList<>();
    }

    public User toDomain() {
        logger.debug("toDomain: Converting UserEntity to domain for email: {}", this.email);
        User user = new User();
        BeanUtils.copyProperties(this, user);
        
        // For authentication purposes, we don't need to load orders
        // and this prevents LazyInitializationException during JWT validation
        if (this.orders != null) {
            try {
                logger.debug("toDomain: Attempting to access orders collection");
                logger.debug("toDomain: Orders collection is accessible, size: {}", this.orders.size());
                if (this.orders.size() > 0) {
                    for (OrderEntity orderEntity : this.orders) {
                        Order order = new Order();
                        BeanUtils.copyProperties(orderEntity, order);
                        user.getOrders().add(order);
                    }
                }
            } catch (Exception e) {
                logger.warn("toDomain: Could not access orders collection for user: {} (this is normal during auth). Orders will be empty. Exception: {}",
                    this.email, e.getClass().getSimpleName());
                // Don't throw exception - just continue with empty orders list
                // This prevents authentication failure due to lazy loading issues
            }
        } else {
            logger.debug("toDomain: Orders collection is null");
        }
        
        logger.debug("toDomain: Successfully converted UserEntity to domain for email: {}", this.email);
        return user;
    }
}
