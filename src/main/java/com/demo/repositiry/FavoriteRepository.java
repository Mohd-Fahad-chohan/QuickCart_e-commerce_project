package com.demo.repositiry;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.model.Favorite;
import com.demo.model.Product;
import com.demo.model.UserDtls;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUser(UserDtls user);
    boolean existsByUserAndProduct(UserDtls user, Product product);
    void deleteByUserAndProduct(UserDtls user, Product product);
}
