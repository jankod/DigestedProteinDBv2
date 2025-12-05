package hr.ja.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

@Table("app_user")
@Getter
@Setter
public class User implements Persistable<UUID> {

    @Id
    private UUID id;

    private String username;

    private String name;

    @JsonIgnore
    private String hashedPassword;

    @MappedCollection(idColumn = "USER_ID")
    private Set<UserRole> roles = new HashSet<>();

    @Transient
    private boolean newAggregate = true;

    public User() {
    }

    @PersistenceCreator
    public User(UUID id, String username, String name, String hashedPassword, Set<UserRole> roles) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.hashedPassword = hashedPassword;
        if (roles != null) {
            this.roles = roles;
        }
        this.newAggregate = false;
    }

    @Override
    public boolean isNew() {
        return newAggregate;
    }
}
