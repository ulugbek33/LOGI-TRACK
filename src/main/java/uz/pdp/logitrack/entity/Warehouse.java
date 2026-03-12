package uz.pdp.logitrack.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.logitrack.entity.template.AbsLongEntity;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
public class Warehouse extends AbsLongEntity {

    private String name;

    private String location;

    private Integer capacity;

    private Boolean active;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private User manager;
}
