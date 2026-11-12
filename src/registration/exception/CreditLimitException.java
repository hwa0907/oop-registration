package registration.exception;

/** 학기당 최대 신청 학점을 넘을 때 */
public class CreditLimitException extends RegistrationException {
    public CreditLimitException(String message) {
        super(message);
    }
}
