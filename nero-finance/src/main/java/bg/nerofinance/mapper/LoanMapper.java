package bg.nerofinance.mapper;

import bg.nerofinance.dto.InstallmentResponse;
import bg.nerofinance.dto.LoanResponse;
import bg.nerofinance.entity.Installment;
import bg.nerofinance.entity.Loan;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class LoanMapper {

    public LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getClient().getId(),
                loan.getClient().getFullName(),
                loan.getProduct().getId(),
                loan.getProduct().getName(),
                loan.getPromotion() != null ? loan.getPromotion().getName() : null,
                loan.getAmount(),
                loan.getTermMonths(),
                loan.getAnnualInterestRate(),
                loan.getMonthlyPayment(),
                loan.getTotalToRepay(),
                remaining(loan),
                loan.getStatus(),
                loan.getRejectionReason(),
                loan.getCreatedAt(),
                loan.getDisbursedAt());
    }

    public InstallmentResponse toResponse(Installment installment) {
        return new InstallmentResponse(
                installment.getNumber(),
                installment.getDueDate(),
                installment.getAmount(),
                installment.getPaidAmount(),
                installment.isPaid());
    }

    /** Остатък има смисъл само след като парите са изплатени. */
    private BigDecimal remaining(Loan loan) {
        return switch (loan.getStatus()) {
            case DISBURSED, OVERDUE, REPAID -> loan.getRemainingAmount();
            case SUBMITTED, APPROVED, REJECTED -> null;
        };
    }
}
