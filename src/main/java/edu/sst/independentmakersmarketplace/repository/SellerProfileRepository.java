package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {

    Optional<SellerProfile> findByEmailIgnoreCase(String email);

    @Query(value = "select distinct p from SellerProfile p join p.categories c "
            + "where lower(c) = lower(:tag)",
            countQuery = "select count(distinct p) from SellerProfile p join p.categories c "
                    + "where lower(c) = lower(:tag)")
    Page<SellerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}