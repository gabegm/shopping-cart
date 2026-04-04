package com.shoppingcart.aspect;

import com.shoppingcart.repository.AuditRepository;
import com.shoppingcart.repository.UserRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Logs all successful admin write operations to the audits table.
 * Read-only (GET) methods are skipped.
 */
@Aspect
@Component
public class AuditAspect {

    private final AuditRepository auditRepository;
    private final UserRepository  userRepository;

    public AuditAspect(AuditRepository auditRepository, UserRepository userRepository) {
        this.auditRepository = auditRepository;
        this.userRepository  = userRepository;
    }

    @AfterReturning(
            pointcut = "within(@org.springframework.security.access.prepost.PreAuthorize *)" +
                    " && (@annotation(org.springframework.web.bind.annotation.PostMapping)" +
                    "  || @annotation(org.springframework.web.bind.annotation.PutMapping)" +
                    "  || @annotation(org.springframework.web.bind.annotation.PatchMapping)" +
                    "  || @annotation(org.springframework.web.bind.annotation.DeleteMapping))"
    )
    public void logAdminWrite(JoinPoint jp) {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) return;

            String className   = jp.getTarget().getClass().getSimpleName();
            String methodName  = jp.getSignature().getName();
            String description = className + "." + methodName;

            UUID userId = null;
            try {
                if (!"anonymousUser".equals(auth.getPrincipal())) {
                    userId = userRepository.findIdByUsername(auth.getName()).orElse(null);
                }
            } catch (Exception ignored) { /* non-critical */ }

            auditRepository.create(description, className, userId);
        } catch (Exception ignored) { /* never break the request */ }
    }
}
