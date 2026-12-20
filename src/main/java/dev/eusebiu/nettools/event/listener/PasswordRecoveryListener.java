package dev.eusebiu.nettools.event.listener;

import dev.eusebiu.nettools.event.TemporaryPasswordEvent;
import dev.eusebiu.nettools.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordRecoveryListener {

    private final EmailService emailService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTemporaryPassword(TemporaryPasswordEvent event) {
        try {
            this.emailService.sendTemporaryPasswordEmail(
                    event.email(), event.temporaryPassword(), event.minutes()
            );
            log.info("Temporary password email sent");
        } catch (RuntimeException ex) {
            log.error("Failed to send temporary password email: {}", ex.getClass().getSimpleName());
        }
    }
}
