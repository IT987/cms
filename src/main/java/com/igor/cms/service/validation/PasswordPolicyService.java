package com.igor.cms.service.validation;

import com.igor.cms.config.PasswordPolicy;
import com.igor.cms.exception.PasswordValidationException;
import org.springframework.stereotype.Service;

@Service
public class PasswordPolicyService {

    private final PasswordPolicy policy;

    public PasswordPolicyService(PasswordPolicy policy) {
        this.policy = policy;
    }

    public void validate(String password, String firstName, String lastName) {

        if (password == null || password.length() < policy.getMinLength()) {
            throw new PasswordValidationException(
                    "Password must be at least " + policy.getMinLength() + " characters"
            );
        }

        if (policy.isRequireUppercase() && !password.matches(".*[A-Z].*")) {
            throw new PasswordValidationException("Password must contain uppercase letter");
        }

        if (policy.isRequireLowercase() && !password.matches(".*[a-z].*")) {
            throw new PasswordValidationException("Password must contain lowercase letter");
        }

        if (policy.isRequireDigit() && !password.matches(".*\\d.*")) {
            throw new PasswordValidationException("Password must contain digit");
        }

        if (policy.isRequireSpecial() && !password.matches(".*[^A-Za-z0-9].*")) {
            throw new PasswordValidationException("Password must contain special character");
        }

        String lower = password.toLowerCase();

        if (firstName != null && lower.contains(firstName.toLowerCase())) {
            throw new PasswordValidationException("Password cannot contain first name");
        }

        if (lastName != null && lower.contains(lastName.toLowerCase())) {
            throw new PasswordValidationException("Password cannot contain last name");
        }
    }
}