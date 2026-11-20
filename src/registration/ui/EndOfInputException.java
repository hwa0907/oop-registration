package registration.ui;

/**
 * 더 이상 읽을 입력이 없을 때(Ctrl+D, 입력 파일의 끝) 던진다.
 * 업무 오류가 아니므로 RegistrationException 과 구분하고, ConsoleApp 이 받아서 프로그램을 정상 종료한다.
 */
public class EndOfInputException extends RuntimeException {

    public EndOfInputException() {
        super("입력이 끝났습니다.");
    }
}
