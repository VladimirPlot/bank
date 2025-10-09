package gigabank.accountmanagement.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.UUID;

@Getter
@EqualsAndHashCode(exclude = "id")
@ToString
public class Category {
    private final String id;
    private final String name;

    public Category(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
    }
}
