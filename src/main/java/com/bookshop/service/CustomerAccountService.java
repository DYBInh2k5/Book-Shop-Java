package com.bookshop.service;

import com.bookshop.dto.AccountUpdateForm;
import com.bookshop.dto.AccountProfileView;
import com.bookshop.dto.CustomerRegistrationForm;
import com.bookshop.model.AppUser;
import com.bookshop.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class CustomerAccountService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerAccountService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(CustomerRegistrationForm form) {
        String username = form.getUsername().trim();
        String phone = form.getPhone().trim();

        if (appUserRepository.existsByUsername(username)) {
            throw new ResponseStatusException(BAD_REQUEST, "Ten dang nhap da ton tai.");
        }
        if (appUserRepository.existsByPhone(phone)) {
            throw new ResponseStatusException(BAD_REQUEST, "So dien thoai da duoc su dung.");
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole("ROLE_CUSTOMER");
        user.setFullName(form.getFullName().trim());
        user.setPhone(phone);
        user.setAddress(form.getAddress().trim());
        return appUserRepository.save(user);
    }

    @Transactional(readOnly = true)
    public AppUser findByUsername(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Khong tim thay tai khoan."));
    }

    @Transactional(readOnly = true)
    public AccountProfileView getProfile(String username) {
        AppUser user = findByUsername(username);
        return new AccountProfileView(
                user.getUsername(),
                user.getFullName(),
                user.getPhone(),
                user.getAddress(),
                user.getRole()
        );
    }

    @Transactional
    public AppUser updateProfile(String username, AccountUpdateForm form) {
        AppUser user = findByUsername(username);
        String phone = form.getPhone().trim();
        if (appUserRepository.existsByPhoneAndUsernameNot(phone, username)) {
            throw new ResponseStatusException(BAD_REQUEST, "So dien thoai da duoc su dung.");
        }

        user.setFullName(form.getFullName().trim());
        user.setPhone(phone);
        user.setAddress(form.getAddress().trim());
        return user;
    }

    @Transactional(readOnly = true)
    public boolean usernameExists(String username) {
        return appUserRepository.existsByUsername(username.trim());
    }

    @Transactional(readOnly = true)
    public boolean phoneExists(String phone) {
        return appUserRepository.existsByPhone(phone.trim());
    }

    @Transactional(readOnly = true)
    public boolean phoneExistsForAnotherUser(String phone, String username) {
        return appUserRepository.existsByPhoneAndUsernameNot(phone.trim(), username);
    }
}
