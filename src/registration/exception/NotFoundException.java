package registration.exception;

/** 과목, 학생, 신청 내역을 찾을 수 없을 때 */
public class NotFoundException extends RegistrationException {
    public NotFoundException(String message) {
        super(message);
    }
}
