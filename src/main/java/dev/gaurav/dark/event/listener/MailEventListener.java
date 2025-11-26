package dev.gaurav.dark.event.listener;

import dev.gaurav.dark.event.LoginSuccessEvent;
import dev.gaurav.dark.util.MailUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class MailEventListener {
    private final MailUtil mailUtil;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleLoginSuccess(LoginSuccessEvent event) {
        mailUtil.send(event.email(), event.username(), "Login Alert");
    }

}
