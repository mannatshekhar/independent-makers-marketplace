package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query(value = "select distinct p from Product p join p.tags t "
            + "where lower(t) = lower(:tag)",
            countQuery = "select count(distinct p) from Product p join p.tags t "
                    + "where lower(t) = lower(:tag)")
    Page<Product> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<Product> findByOwner_Id(Long ownerId, Pageable pageable);
}