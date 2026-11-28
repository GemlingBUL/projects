package bg.nerofinance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DisbursedReport(LocalDate from, LocalDate to, BigDecimal totalDisbursed) {
}
