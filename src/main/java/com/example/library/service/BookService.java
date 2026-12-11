package com.example.library.service;

import com.example.library.dto.BookRequest;
import com.example.library.dto.BookResponse;
import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.exception.BadRequestException;
import com.example.library.exception.ConflictException;
import com.example.library.exception.NotFoundException;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final LoanRepository loanRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository,
                       LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        Author author = findAuthor(request.authorId());
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new ConflictException("Книга с isbn " + request.isbn() + " уже существует");
        }
        Book book = new Book();
        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setPublishYear(request.publishYear());
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies(request.totalCopies());
        book.setAuthor(author);
        return toResponse(bookRepository.save(book));
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> getAll(String title, Long authorId, Pageable pageable) {
        Specification<Book> spec = Specification.where(null);
        if (title != null && !title.isBlank()) {
            String pattern = "%" + title.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")), pattern));
        }
        if (authorId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("author").get("id"), authorId));
        }
        return bookRepository.findAll(spec, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = find(id);
        Author author = findAuthor(request.authorId());
        if (bookRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new ConflictException("Книга с isbn " + request.isbn() + " уже существует");
        }
        long onHand = loanRepository.countByBookIdAndReturnDateIsNull(id);
        if (request.totalCopies() < onHand) {
            throw new BadRequestException(
                    "totalCopies не может быть меньше числа экземпляров на руках: " + onHand);
        }
        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setPublishYear(request.publishYear());
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies((int) (request.totalCopies() - onHand));
        book.setAuthor(author);
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = find(id);
        if (loanRepository.existsByBookIdAndReturnDateIsNull(id)) {
            throw new ConflictException("Нельзя удалить книгу: есть невозвращённые выдачи");
        }
        bookRepository.delete(book);
    }

    private Book find(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Книга с id " + id + " не найдена"));
    }

    private Author findAuthor(Long authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new NotFoundException("Автор с id " + authorId + " не найден"));
    }

    private BookResponse toResponse(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getIsbn(), b.getPublishYear(),
                b.getTotalCopies(), b.getAvailableCopies(),
                b.getAuthor().getId(), b.getAuthor().getFullName());
    }
}
