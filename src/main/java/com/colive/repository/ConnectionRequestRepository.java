package com.colive.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.colive.entities.ConnectionRequest;
public interface ConnectionRequestRepository extends JpaRepository<ConnectionRequest,Long> {
    Optional<ConnectionRequest> findByPairKey(String key);
    List<ConnectionRequest> findByReceiverIdOrderByCreatedAtDesc(Long id);
    List<ConnectionRequest> findBySenderIdOrderByCreatedAtDesc(Long id);
}
