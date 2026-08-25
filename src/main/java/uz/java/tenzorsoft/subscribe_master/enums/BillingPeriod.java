// entity/BillingPeriod.java
package  uz.java.tenzorsoft.subscribe_master.enums;

import java.time.LocalDateTime;

public enum BillingPeriod {
    WEEKLY {
        @Override
        public LocalDateTime next(LocalDateTime from) {
            return from.plusWeeks(1);
        }
    },
    MONTHLY {
        @Override
        public LocalDateTime next(LocalDateTime from) {
            return from.plusMonths(1);
        }
    },
    YEARLY {
        @Override
        public LocalDateTime next(LocalDateTime from) {
            return from.plusYears(1);
        }
    };

    public abstract LocalDateTime next(LocalDateTime from);
}