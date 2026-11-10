package com.fitness.auth;

import com.fitness.member.Member;
import com.fitness.member.MemberService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class AuthService {
    private final AdminRepository repository;
    private final MemberService memberService;

    public AuthService(AdminRepository repository, MemberService memberService) {
        this.repository = repository;
        this.memberService = memberService;
    }

    @PostConstruct
    void createDefaultAdmin() {
        if (repository.findAll().isEmpty()) {
            repository.save(new Admin("A001", "System Admin", "admin", hash("admin123")));
        }
    }

    public Optional<Admin> authenticate(String username, String password) {
        return repository.findByUsername(username.trim())
                .filter(admin -> admin.getPasswordHash().equals(hash(password)));
    }

    public Optional<Member> authenticateMember(String memberId, String phone) {
        return memberService.findById(memberId.trim().toUpperCase())
                .filter(member -> member.getPhone().equals(phone.trim()));
    }

    private static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
