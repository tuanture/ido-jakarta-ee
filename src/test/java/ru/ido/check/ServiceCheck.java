package ru.ido.check;

import jakarta.ejb.*;
import jakarta.annotation.PostConstruct;
import ru.ido.model.*;
import ru.ido.service.*;
import java.util.logging.Logger;

@Singleton
@Startup
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ServiceCheck {
    @EJB private Scenarios scenarios;
    @EJB private DataService data;

    @PostConstruct
    public void verify() {
        scenarios.success();
        reject("проверьте даты отпуска", () -> scenarios.invalidLeave());
        reject("уже проведён", () -> scenarios.repeat());
        reject("недостаточно мест", () -> scenarios.full());
        reject("уже записан", () -> scenarios.duplicate());
        if (data.find(Enrollment.class, 1L).getStatus() != EnrollmentStatus.ACTIVE ||
                data.list(EducationOrder.class).stream().anyMatch(o -> o.getNumber().startsWith("TEST-"))) {
            throw new IllegalStateException("Rollback failed");
        }
        Logger.getLogger("ido.check").info("IDO_EJB_CHECK_OK");
    }

    private void reject(String expected, Runnable action) {
        try {
            action.run();
            throw new IllegalStateException("Expected rejection: " + expected);
        } catch (BusinessException ex) {
            if (!ex.getMessage().contains(expected)) throw ex;
        }
    }
}
