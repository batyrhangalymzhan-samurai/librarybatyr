package com.example.library.service;

import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.entity.Author;
import com.example.library.exception.ConflictException;
import com.example.library.exception.NotFoundException;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    public AuthorService(AuthorRepository authorRepository, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        Author author = new Author();
        apply(author, request);
        return toResponse(authorRepository.save(author));
    }

    @Transactional(readOnly = true)
    public List<AuthorResponse> getAll() {
        return authorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AuthorResponse getById(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = find(id);
        apply(author, request);
        return toResponse(authorRepository.save(author));
    }

    @Transactional
    public void delete(Long id) {
        Author author = find(id);
        if (bookRepository.existsByAuthorId(id)) {
            throw new ConflictException("Нельзя удалить автора: у него есть книги");
        }
        authorRepository.delete(author);
    }

    private Author find(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Автор с id " + id + " не найден"));
    }

    private void apply(Author author, AuthorRequest request) {
        author.setFullName(request.fullName());
        author.setBirthYear(request.birthYear());
    }

    private AuthorResponse toResponse(Author a) {
        return new AuthorResponse(a.getId(), a.getFullName(), a.getBirthYear());
    }
}
