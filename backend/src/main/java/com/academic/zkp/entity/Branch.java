package com.academic.zkp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
    name = "branches",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_branch_company_name_loc", columnNames = {"company_id", "branch_name", "location"})
    },
    indexes = {
        @Index(name = "idx_branch_company", columnList = "company_id")
    }
)
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Long branchId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "branch_name", nullable = false, length = 100)
    private String branchName;

    @Column(name = "location", nullable = false, length = 100)
    private String location;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @PrePersist
    @PreUpdate
    protected void normalize() {
        if (this.branchName != null) {
            this.branchName = this.branchName.trim();
        }
        if (this.location != null) {
            this.location = this.location.trim();
        }
        if (this.email != null) {
            this.email = this.email.trim().toLowerCase();
        }
        if (this.phone != null) {
            this.phone = this.phone.trim();
        }
    }
}
