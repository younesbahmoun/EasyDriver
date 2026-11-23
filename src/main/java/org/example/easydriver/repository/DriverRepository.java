package org.example.easydriver.repository;

import org.example.easydriver.entity.Driver;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Long id);

    @Query("""
        SELECT d FROM Driver d
        WHERE LOWER(d.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(d.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(CONCAT(d.firstName, ' ', d.lastName)) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(d.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
    """)
    Page<Driver> searchByNameOrEmail(@Param("keyword") String keyword, Pageable pageable);
}

