package registration.exception;

/** 정원 또는 대기 인원이 마감되었을 때 */
public class CapacityException extends RegistrationException {
    public CapacityException(String message) {
        super(message);
    }
}
