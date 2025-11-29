package com.smartshop.repository;

import com.smartshop.entity.User;
import com.smartshop.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    
    List<Wishlist> findByUserOrderByAddedDateDesc(User user);
    
    Optional<Wishlist> findByUserAndProductId(User user, Long productId);
    
    boolean existsByUserAndProductId(User user, Long productId);
    
    void deleteByUserAndProductId(User user, Long productId);
    
    int countByUser(User user);
    
    @Query("SELECT w FROM Wishlist w WHERE w.user.id = :userId ORDER BY w.addedDate DESC")
    List<Wishlist> findWishlistByUserId(@Param("userId") Long userId);
}