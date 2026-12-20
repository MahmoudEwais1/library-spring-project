package com.library.library.dto;

import com.library.library.Entities.Member;
import java.time.LocalDate;

public record MemberResponse(Long id, String name, String email, LocalDate joinedOn) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getName(), member.getEmail(), member.getJoinedOn());
    }
}
