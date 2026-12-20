package com.library.library.service;

import com.library.library.Entities.Book;
import com.library.library.Entities.Loan;
import com.library.library.Entities.Member;
import com.library.library.dto.LoanRequest;
import com.library.library.dto.LoanResponse;
import com.library.library.exception.ConflictException;
import com.library.library.exception.ResourceNotFoundException;
import com.library.library.repository.LoanRepository;
import com.library.library.repository.MemberRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LoanService {
    private final LoanRepository loans;
    private final MemberRepository members;
    private final EntityManager entityManager;

    public LoanService(LoanRepository loans, MemberRepository members, EntityManager entityManager) {
        this.loans = loans;
        this.members = members;
        this.entityManager = entityManager;
    }

    public List<LoanResponse> findAll() {
        return loans.findAll(Sort.by("id")).stream().map(LoanResponse::from).toList();
    }

    public LoanResponse findById(Long id) {
        return LoanResponse.from(loans.findById(id).orElseThrow(() -> loanNotFound(id)));
    }

    public List<LoanResponse> findByMember(Long id) {
        if (!members.existsById(id)) {
            throw memberNotFound(id);
        }
        return loans.findByMemberIdOrderByIdAsc(id).stream().map(LoanResponse::from).toList();
    }

    @Transactional
    public LoanResponse create(LoanRequest request) {
        // Serialize borrowing for the same book before checking available copies.
        Book book = entityManager.find(Book.class, request.bookId(), LockModeType.PESSIMISTIC_WRITE);
        if (book == null) {
            throw new ResourceNotFoundException("Book not found: " + request.bookId());
        }
        Member member = members.findForUpdate(request.memberId())
                .orElseThrow(() -> memberNotFound(request.memberId()));

        if (loans.countByBookIdAndReturnedFalse(request.bookId()) >= book.getCopies()) {
            throw new ConflictException("No copies of this book are available");
        }
        if (loans.existsByBookIdAndMemberIdAndReturnedFalse(request.bookId(), request.memberId())) {
            throw new ConflictException("Member already has an active loan for this book");
        }

        LocalDate today = LocalDate.now();
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setMember(member);
        loan.setBorrowedOn(today);
        loan.setDueOn(today.plusDays(14));
        loan.setReturned(false);
        return LoanResponse.from(loans.save(loan));
    }

    @Transactional
    public LoanResponse returnLoan(Long id) {
        Loan loan = loans.findForUpdate(id).orElseThrow(() -> loanNotFound(id));
        if (loan.isReturned()) {
            throw new ConflictException("Loan has already been returned");
        }
        loan.setReturned(true);
        return LoanResponse.from(loans.save(loan));
    }

    @Transactional
    public void delete(Long id) {
        Loan loan = loans.findForUpdate(id).orElseThrow(() -> loanNotFound(id));
        loans.delete(loan);
    }

    private ResourceNotFoundException loanNotFound(Long id) {
        return new ResourceNotFoundException("Loan not found: " + id);
    }

    private ResourceNotFoundException memberNotFound(Long id) {
        return new ResourceNotFoundException("Member not found: " + id);
    }
}
