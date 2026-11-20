package registration;

import registration.ui.ConsoleApp;
import registration.ui.ConsoleView;
import registration.ui.InputReader;
import registration.ui.MenuAction;

/** 프로그램 진입점: 필요한 객체를 만들어 연결하고 ConsoleApp 을 실행한다. */
public class Main {

    public static void main(String[] args) {
        InputReader input = new InputReader();
        ConsoleView view = new ConsoleView();

        // TODO 13주차: LoginMenu 와 저장소·서비스를 만들고 메뉴 6종을 addMenu()로 등록한다.
        MenuAction login = new MenuAction() {
            @Override
            public String getTitle() {
                return "로그인";
            }

            @Override
            public void execute() {
                view.printMessage("로그인 메뉴는 13주차에 연결합니다.");
            }
        };

        ConsoleApp app = new ConsoleApp(input, view, login);
        app.run();
    }
}
