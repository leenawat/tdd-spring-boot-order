package io.jay.tddspringbootorderinsideout.item.store;

import io.jay.tddspringbootorderinsideout.item.domain.Item;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class ItemEntity {

    @Id
    @Column(length = 36)
    private String id;
    @Column(length = 100)
    private String name;

    public ItemEntity(Item item) {
        BeanUtils.copyProperties(item, this);
    }

    public Item toDomain() {
        Item item = new Item();
        BeanUtils.copyProperties(this, item);
        return item;
    }
}
