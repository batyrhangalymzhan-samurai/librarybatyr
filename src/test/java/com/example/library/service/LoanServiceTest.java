package com.example.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.library.dto.LoanRequest;
import com.example.library.dto.LoanResponse;
import com.example.library.entity.Book;
import com.example.library.entity.Loan;
import com.example.library.entity.Reader;
import com.example.library.exception.ConflictException;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.ReaderRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private ReaderRepository readerRepository;

    @InjectMocks
    private LoanService loanService;

    private Reader reader;
    private Book book;

    @BeforeEach
    void setUp() {
        reader = new Reader();
        reader.setId(1L);
        book = new Book();
        book.setId(10L);
        book.setTotalCopies(5);
        book.setAvailableCopies(5);
    }

    private void stubReaderAndBook() {
        when(readerRepository.findById(1L)).thenReturn(Optional.of(reader));
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book));
    }

    @Test
    void issue_noAvailableCopies_throwsConflict() {
        stubReaderAndBook();
        book.setAvailableCopies(0);

        assertThrows(ConflictException.class, () -> loanService.issue(new LoanRequest(1L, 10L)));
        verify(loanRepository, never()).save(any());
    }

    @Test
    void issue_readerHasThreeActiveLoans_throwsConflict() {
        stubReaderAndBook();
        when(loanRepository.countByReaderIdAndReturnDateIsNull(1L)).thenReturn(3L);

        assertThrows(ConflictException.class, () -> loanService.issue(new LoanRequest(1L, 10L)));
        verify(loanRepository, never()).save(any());
    }

    @Test
    void issue_readerHasOverdueLoan_throwsConflict() {
        stubReaderAndBook();
        when(loanRepository.existsByReaderIdAndReturnDateIsNullAndDueDateBefore(anyLong(), any(LocalDate.class)))
                .thenReturn(true);

        assertThrows(ConflictException.class, () -> loanService.issue(new LoanRequest(1L, 10L)));
        verify(loanRepository, never()).save(any());
    }

    @Test
    void issue_success_decreasesCopiesAndSetsDueDate() {
        stubReaderAndBook();
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.issue(new LoanRequest(1L, 10L));

        assertEquals(4, book.getAvailableCopies());
        assertEquals(LocalDate.now().plusDays(14), response.dueDate());
    }

    @Test
    void returnLoan_alreadyReturned_throwsConflict() {
        Loan loan = new Loan();
        loan.setId(100L);
        loan.setBook(book);
        loan.setReader(reader);
        loan.setReturnDate(LocalDate.now().minusDays(1));
        when(loanRepository.findById(100L)).thenReturn(Optional.of(loan));

        assertThrows(ConflictException.class, () -> loanService.returnLoan(100L));
        assertEquals(5, book.getAvailableCopies());
    }

    @Test
    void returnLoan_success_increasesCopies() {
        book.setAvailableCopies(4);
        Loan loan = new Loan();
        loan.setId(100L);
        loan.setBook(book);
        loan.setReader(reader);
        loan.setLoanDate(LocalDate.now().minusDays(3));
        loan.setDueDate(LocalDate.now().plusDays(11));
        when(loanRepository.findById(100L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.returnLoan(100L);

        assertEquals(5, book.getAvailableCopies());
        assertEquals(LocalDate.now(), response.returnDate());
    }
}
