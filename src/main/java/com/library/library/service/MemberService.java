package com.library.library.service;

import com.library.library.Entities.Member;
import com.library.library.dto.MemberRequest;
import com.library.library.dto.MemberResponse;
import com.library.library.exception.ConflictException;
import com.library.library.exception.ResourceNotFoundException;
import com.library.library.repository.LoanRepository;
import com.library.library.repository.MemberRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MemberService {
    private final MemberRepository members;
    private final LoanRepository loans;

    public MemberService(MemberRepository members, LoanRepository loans) {
        this.members = members;
        this.loans = loans;
    }

    public List<MemberResponse> findAll() {
        return members.findAll(Sort.by("id")).stream().map(MemberResponse::from).toList();
    }

    public MemberResponse findById(Long id) {
        return MemberResponse.from(requireMember(id));
    }

    @Transactional
    public MemberResponse create(MemberRequest request) {
        Member member = new Member();
        member.setName(request.name());
        member.setEmail(request.email());
        member.setJoinedOn(request.joinedOn() != null ? request.joinedOn() : LocalDate.now());
        return MemberResponse.from(members.save(member));
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = members.findForUpdate(id).orElseThrow(() -> notFound(id));
        member.setName(request.name());
        member.setEmail(request.email());
        if (request.joinedOn() != null) {
            member.setJoinedOn(request.joinedOn());
        }
        return MemberResponse.from(members.save(member));
    }

    @Transactional
    public void delete(Long id) {
        Member member = members.findForUpdate(id).orElseThrow(() -> notFound(id));
        if (loans.existsByMemberId(id)) {
            throw new ConflictException("Cannot delete member with existing loans");
        }
        members.delete(member);
    }

    private Member requireMember(Long id) {
        return members.findById(id).orElseThrow(() -> notFound(id));
    }

    private ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Member not found: " + id);
    }
}
