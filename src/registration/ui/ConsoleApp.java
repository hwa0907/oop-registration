package registration.ui;

import registration.exception.RegistrationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 콘솔 프로그램의 진행 순서를 맡는다: 로그인 → 메인 메뉴 반복 → 종료.
 * 각 메뉴가 무슨 일을 하는지는 모르고, 고른 메뉴의 execute()만 호출한다.
 */
public class ConsoleApp {
    private final InputReader input;
    private final ConsoleView view;
    private final MenuAction login;
    private final List<MenuAction> menus = new ArrayList<>();

    public ConsoleApp(InputReader input, ConsoleView view, MenuAction login) {
        this.input = Objects.requireNonNull(input);
        this.view = Objects.requireNonNull(view);
        this.login = Objects.requireNonNull(login);
    }

    public void addMenu(MenuAction menu) {
        menus.add(Objects.requireNonNull(menu));
    }

    public void run() {
        try {
            view.printTitle("대학교 수강신청 시스템");
            while (!runSafely(login)) {
                // 로그인에 성공할 때까지 다시 시도한다.
            }
            runMainMenu();
            view.printMessage("프로그램을 종료합니다.");
        } catch (EndOfInputException e) {
            // 어느 화면에서든 입력이 끝나면(Ctrl+D) 여기로 와서 정상 종료한다.
            view.printMessage("입력이 끝나 프로그램을 종료합니다.");
        }
    }

    private void runMainMenu() {
        int choice;
        do {
            view.printTitle("메인 메뉴");
            view.printMenu(menus);
            choice = input.readInt("선택 : ", 0, menus.size());
            if (choice > 0) {
                runSafely(menus.get(choice - 1));
            }
        } while (choice != 0);
    }

    /** 메뉴를 실행한다. 오류가 나도 프로그램이 멈추지 않게 메시지만 보여 주고 false 를 돌려준다. */
    private boolean runSafely(MenuAction menu) {
        view.printSection(menu.getTitle());
        try {
            menu.execute();
            return true;
        } catch (RegistrationException e) {
            view.printError(e.getMessage());
        } catch (EndOfInputException e) {
            throw e;   // 입력 끝은 오류가 아니라 종료 신호라서 run()까지 그대로 넘긴다.
        } catch (RuntimeException e) {
            view.printError("예상하지 못한 오류가 발생했습니다: " + e.getMessage());
        }
        return false;
    }
}
