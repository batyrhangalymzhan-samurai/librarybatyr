package com.example.library.service;

import com.example.library.dto.ReaderRequest;
import com.example.library.dto.ReaderResponse;
import com.example.library.entity.Reader;
import com.example.library.exception.ConflictException;
import com.example.library.exception.NotFoundException;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.ReaderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReaderService {

    private final ReaderRepository readerRepository;
    private final LoanRepository loanRepository;

    public ReaderService(ReaderRepository readerRepository, LoanRepository loanRepository) {
        this.readerRepository = readerRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional
    public ReaderResponse create(ReaderRequest request) {
        if (readerRepository.existsByEmail(request.email())) {
            throw new ConflictException("Читатель с email " + request.email() + " уже существует");
        }
        Reader reader = new Reader();
        apply(reader, request);
        return toResponse(readerRepository.save(reader));
    }

    @Transactional(readOnly = true)
    public List<ReaderResponse> getAll() {
        return readerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReaderResponse getById(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public ReaderResponse update(Long id, ReaderRequest request) {
        Reader reader = find(id);
        if (readerRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new ConflictException("Читатель с email " + request.email() + " уже существует");
        }
        apply(reader, request);
        return toResponse(readerRepository.save(reader));
    }

    @Transactional
    public void delete(Long id) {
        Reader reader = find(id);
        if (loanRepository.existsByReaderIdAndReturnDateIsNull(id)) {
            throw new ConflictException("Нельзя удалить читателя: есть невозвращённые выдачи");
        }
        readerRepository.delete(reader);
    }

    private Reader find(Long id) {
        return readerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Читатель с id " + id + " не найден"));
    }

    private void apply(Reader reader, ReaderRequest request) {
        reader.setFullName(request.fullName());
        reader.setEmail(request.email());
        reader.setPhone(request.phone());
    }

    private ReaderResponse toResponse(Reader r) {
        return new ReaderResponse(r.getId(), r.getFullName(), r.getEmail(), r.getPhone());
    }
}
