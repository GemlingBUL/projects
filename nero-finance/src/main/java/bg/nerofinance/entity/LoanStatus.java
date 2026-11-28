package bg.nerofinance.entity;

/**
 * Жизнен цикъл на кредита:
 * SUBMITTED -> APPROVED или REJECTED
 * APPROVED  -> DISBURSED (парите са изплатени)
 * DISBURSED -> OVERDUE (има просрочена вноска) или REPAID (всичко е платено)
 * OVERDUE   -> DISBURSED (просрочието е платено) или REPAID
 */
public enum LoanStatus {
    SUBMITTED,
    APPROVED,
    REJECTED,
    DISBURSED,
    OVERDUE,
    REPAID
}
