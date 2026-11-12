package registration.exception;

/** 수강신청 시스템에서 발생하는 모든 업무 예외의 상위 클래스 */
public class RegistrationException extends RuntimeException {
    public RegistrationException(String message) {
        super(message);
    }
}
