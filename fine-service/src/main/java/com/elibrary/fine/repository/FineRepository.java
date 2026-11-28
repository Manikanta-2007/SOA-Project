package com.elibrary.fine.repository;

import com.elibrary.fine.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {

    List<Fine> findAllByBorrowId(Long borrowId);
}