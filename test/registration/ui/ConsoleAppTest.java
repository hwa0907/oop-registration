package registration.ui;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * ConsoleApp·InputReader 테스트: 입력이 끝나면(Ctrl+D) 오류 없이 정상 종료되는지 확인한다.
 * 외부 라이브러리 없이 main 으로 실행하고, 실패가 있으면 종료 코드 1로 끝난다.
 */
public class ConsoleAppTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        check("빈 입력에서 readLine 은 EndOfInputException",
                throwsEndOfInput(() -> reader("").readLine("> ")));

        String out = runApp("");
        check("로그인 화면에서 입력이 끝나도 정상 종료", out.contains("입력이 끝나 프로그램을 종료합니다."));

        out = runApp("abc\n");
        check("메인 메뉴에서 입력이 끝나도 정상 종료", out.contains("입력이 끝나 프로그램을 종료합니다."));

        out = runApp("1\n");
        check("메뉴 실행 중 입력이 끝나도 정상 종료", out.contains("입력이 끝나 프로그램을 종료합니다."));

        out = runApp("1\n홍길동\n0\n");
        check("평소처럼 0을 고르면 종료", out.contains("안녕하세요, 홍길동") && out.contains("프로그램을 종료합니다."));

        System.out.println();
        System.out.println("통과 " + passed + "개 / 실패 " + failed + "개");
        if (failed > 0) {
            System.exit(1);
        }
    }

    /** 주어진 입력으로 프로그램을 실행하고 화면 출력을 돌려준다. 예외가 밖으로 나오면 테스트 실패다. */
    private static String runApp(String inputText) {
        InputReader input = reader(inputText);
        ConsoleView view = new ConsoleView();
        MenuAction login = new MenuAction() {
            @Override
            public String getTitle() {
                return "로그인";
            }

            @Override
            public void execute() {
            }
        };
        ConsoleApp app = new ConsoleApp(input, view, login);
        app.addMenu(new MenuAction() {
            @Override
            public String getTitle() {
                return "인사";
            }

            @Override
            public void execute() {
                String name = input.readLine("이름 : ");
                view.printMessage("안녕하세요, " + name);
            }
        });

        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            app.run();
        } catch (RuntimeException e) {
            return "예외 발생: " + e;
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static InputReader reader(String text) {
        return new InputReader(new Scanner(new StringReader(text)));
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "[통과] " : "[실패] ") + name);
    }

    private static boolean throwsEndOfInput(Runnable action) {
        PrintStream original = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try {
            action.run();
            return false;
        } catch (EndOfInputException e) {
            return true;
        } finally {
            System.setOut(original);
        }
    }
}
