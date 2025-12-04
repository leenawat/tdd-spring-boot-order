package io.jay.tddspringbootorderinsideout.shipping.store;

import io.jay.tddspringbootorderinsideout.shipping.domain.ShippingAddress;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "tb_shipping_address")
@Getter
@Setter
@NoArgsConstructor
public class ShippingAddressEntity {

    @Id
    @Column(length = 36)
    private String id;
    @Column(length = 100)
    private String name;
    @Column(length = 255)
    private String address;
    @Column(length = 20)
    private String zipCode;

    public ShippingAddressEntity(ShippingAddress shippingAddress) {
        BeanUtils.copyProperties(shippingAddress, this);
    }

    public ShippingAddress toDomain() {
        ShippingAddress shippingAddress = new ShippingAddress();
        BeanUtils.copyProperties(this, shippingAddress);
        return shippingAddress;
    }
}
