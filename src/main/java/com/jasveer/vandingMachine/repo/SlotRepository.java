package com.jasveer.vandingMachine.repo;


import com.jasveer.vandingMachine.entity.Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SlotRepository extends JpaRepository<Slot, Long> {
    Optional<Slot> findByCode(String code);
    boolean existsByCode(String code);
    @Query("SELECT DISTINCT s FROM Slot s LEFT JOIN FETCH s.items")
    List<Slot> findAllWithItems();
}
