package com.example.library.service;

import com.example.library.dto.LoanRequest;
import com.example.library.dto.LoanResponse;
import com.example.library.entity.Book;
import com.example.library.entity.Loan;
import com.example.library.entity.Reader;
import com.example.library.exception.ConflictException;
import com.example.library.exception.NotFoundException;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.ReaderRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int LOAN_DAYS = 14;

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository,
                       ReaderRepository readerRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.readerRepository = readerRepository;
    }

    @Transactional
    public LoanResponse issue(LoanRequest request) {
        Reader reader = readerRepository.findById(request.readerId())
                .orElseThrow(() -> new NotFoundException("Читатель с id " + request.readerId() + " не найден"));
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new NotFoundException("Книга с id " + request.bookId() + " не найдена"));

        if (book.getAvailableCopies() <= 0) {
            throw new ConflictException("Нет свободных экземпляров книги");
        }
        if (loanRepository.countByReaderIdAndReturnDateIsNull(reader.getId()) >= MAX_ACTIVE_LOANS) {
            throw new ConflictException("У читателя уже " + MAX_ACTIVE_LOANS + " невозвращённые книги");
        }
        LocalDate today = LocalDate.now();
        if (loanRepository.existsByReaderIdAndReturnDateIsNullAndDueDateBefore(reader.getId(), today)) {
            throw new ConflictException("У читателя есть просроченная выдача");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        Loan loan = new Loan();
        loan.setBook(book);
        loan.setReader(reader);
        loan.setLoanDate(today);
        loan.setDueDate(today.plusDays(LOAN_DAYS));
        return toResponse(loanRepository.save(loan));
    }

    @Transactional
    public LoanResponse returnLoan(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Выдача с id " + id + " не найдена"));
        if (loan.getReturnDate() != null) {
            throw new ConflictException("Книга по этой выдаче уже возвращена");
        }
        loan.setReturnDate(LocalDate.now());
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);
        return toResponse(loanRepository.save(loan));
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getAll(Long readerId, Boolean active) {
        List<Loan> loans;
        if (readerId != null && active != null) {
            loans = active
                    ? loanRepository.findByReaderIdAndReturnDateIsNull(readerId)
                    : loanRepository.findByReaderIdAndReturnDateIsNotNull(readerId);
        } else if (readerId != null) {
            loans = loanRepository.findByReaderId(readerId);
        } else if (active != null) {
            loans = active
                    ? loanRepository.findByReturnDateIsNull()
                    : loanRepository.findByReturnDateIsNotNull();
        } else {
            loans = loanRepository.findAll();
        }
        return loans.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getOverdue() {
        return loanRepository.findByReturnDateIsNullAndDueDateBefore(LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    private LoanResponse toResponse(Loan l) {
        return new LoanResponse(l.getId(), l.getBook().getId(), l.getReader().getId(),
                l.getLoanDate(), l.getDueDate(), l.getReturnDate());
    }
}
