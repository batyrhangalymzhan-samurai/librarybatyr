package com.example.library.repository;

import com.example.library.entity.Loan;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    long countByReaderIdAndReturnDateIsNull(Long readerId);

    long countByBookIdAndReturnDateIsNull(Long bookId);

    boolean existsByReaderIdAndReturnDateIsNull(Long readerId);

    boolean existsByBookIdAndReturnDateIsNull(Long bookId);

    boolean existsByReaderIdAndReturnDateIsNullAndDueDateBefore(Long readerId, LocalDate date);

    List<Loan> findByReturnDateIsNullAndDueDateBefore(LocalDate date);

    List<Loan> findByReaderId(Long readerId);

    List<Loan> findByReaderIdAndReturnDateIsNull(Long readerId);

    List<Loan> findByReaderIdAndReturnDateIsNotNull(Long readerId);

    List<Loan> findByReturnDateIsNull();

    List<Loan> findByReturnDateIsNotNull();
}
