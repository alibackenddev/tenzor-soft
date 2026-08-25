package uz.java.tenzorsoft.subscribe_master.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity

@Table(name = "permissions")
public class Permission extends BaseEntity {

    private String name;

    @Column(unique = true)
    @Getter
    private String code;

}
