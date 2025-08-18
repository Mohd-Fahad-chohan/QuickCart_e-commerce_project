package com.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.demo.model.Favorite;
import com.demo.model.Product;
import com.demo.model.UserDtls;
import com.demo.repositiry.FavoriteRepository;

@Service
public class FavoriteService {
    @Autowired
    private FavoriteRepository favoriteRepository;

    public List<Favorite> getFavoritesByUser(UserDtls user) {
        return favoriteRepository.findByUser(user);
    }

    public void addFavorite(UserDtls user, Product product) {
        if (!favoriteRepository.existsByUserAndProduct(user, product)) {
            Favorite fav = new Favorite();
            fav.setUser(user);
            fav.setProduct(product);
            favoriteRepository.save(fav);
        }
    }

    public void removeFavorite(UserDtls user, Product product) {
        favoriteRepository.deleteByUserAndProduct(user, product);
    }
}
