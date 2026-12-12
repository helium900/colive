package com.colive.repository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import com.colive.entities.Accommodation;
public interface AccommodationRepository extends JpaRepository<Accommodation,Long> {
    @Query("select a from Accommodation a where lower(a.location) like lower(concat('%', :location, '%')) and (:budget is null or a.monthlyRent <= :budget) order by a.createdAt desc")
    List<Accommodation> search(@Param("location") String location, @Param("budget") BigDecimal budget);
    List<Accommodation> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
