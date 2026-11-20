package registration.ui;

import java.util.Objects;
import java.util.Scanner;

/** 콘솔 입력만 담당한다. 잘못 입력하면 올바른 값이 들어올 때까지 다시 묻는다. */
public class InputReader {
    private final Scanner scanner;

    public InputReader() {
        this(new Scanner(System.in));
    }

    public InputReader(Scanner scanner) {
        this.scanner = Objects.requireNonNull(scanner);
    }

    /** 한 줄을 읽어 앞뒤 공백을 지운다. 입력이 끝났으면 EndOfInputException 을 던진다. */
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            throw new EndOfInputException();
        }
        return scanner.nextLine().trim();
    }

    /** min~max 사이 정수를 읽는다. */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            try {
                int number = Integer.parseInt(line);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // 숫자가 아니면 아래 안내를 보여 주고 다시 묻는다.
            }
            System.out.println(min + "~" + max + " 사이의 숫자를 입력하세요.");
        }
    }
}
