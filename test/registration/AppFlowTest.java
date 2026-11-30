package registration;

import registration.ui.InputReader;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * 전체 흐름 테스트: Main 이 만든 프로그램에 키보드 입력을 흉내 낸 문자열을 넣고, 화면 출력을 확인한다.
 * 조회 → 신청 → 대기 → 장바구니 → 취소 → 졸업요건 순서로 시연 시나리오를 그대로 따라간다.
 */
public class AppFlowTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        String script = String.join("\n",
                "99999999",          // 없는 학번 → 다시 로그인
                "20231234",          // 김민준
                "3", "",             // 과목 코드에 엔터만 → 입력 안내
                "3", "cs201",        // 수강신청 CS201 (정원 2명 중 1)
                "1", "20230007",     // 학생 바꾸기: 최유나
                "3", "CS201",        // CS201 신청 → 정원 마감
                "1", "20221111",     // 학생 바꾸기: 이서연
                "2", "3", "오세훈",    // 과목 조회: 교수명 검색
                "3", "CS201", "y",   // 정원 마감 → 대기 신청
                "3", "CS201",        // 대기 중에 다시 신청 → 대기 질문 없이 순번 안내
                "2", "0",            // 과목 조회에서 0으로 돌아가기
                "4",                 // 장바구니
                "1", "GE102",        //   담기 (이미 이수한 과목)
                "1", "CS301",        //   담기
                "3",                 //   일괄 신청
                "0",                 //   돌아가기
                "5", "0",            // 신청 내역 확인 후 0으로 돌아가기
                "5", "CS201",        // 신청 내역에서 CS201 대기 취소
                "5", "cs301",        // CS301 수강 취소
                "6",                 // 졸업요건
                "0") + "\n";

        String out = run(script);

        check("없는 학번이면 다시 로그인", out.contains("학번 99999999인 학생이 없습니다."));
        check("로그인 성공", out.contains("김민준님, 환영합니다."));
        check("빈 과목 코드 입력 안내", out.contains("[오류] 과목 코드를 입력하세요.") && !out.contains("과목 코드 을(를)"));
        check("신청 내역에서 0은 돌아가기", !out.contains("과목 코드 0을(를)"));
        check("수강신청 성공", out.contains("객체지향프로그래밍 신청 완료 (3/18학점)"));
        check("정원 2명 마감", out.contains("정원이 마감되었습니다. (2/2명)"));
        check("교수명 검색", out.contains("CS202 자료구조") && out.contains("CS301 알고리즘"));
        check("대기 신청", out.contains("객체지향프로그래밍 대기 1번으로 신청했습니다."));
        check("이미 대기 중이면 다시 묻지 않음",
                out.contains("이미 객체지향프로그래밍 대기 1번입니다.") && !out.contains("이미 대기 중입니다."));
        check("과목 조회에서 0은 돌아가기", out.contains("0. 돌아가기") && !out.contains("1~3 사이의 숫자"));
        check("장바구니 일괄 신청: 이미 이수 실패", out.contains("[실패] GE102") && out.contains("이미 이수한 과목"));
        check("장바구니 일괄 신청: 성공", out.contains("[성공] CS301 신청 완료"));
        check("대기 현황 표시", out.contains("CS201 객체지향프로그래밍 | 대기 1번"));
        check("대기 취소", out.contains("객체지향프로그래밍 대기 신청을 취소했습니다."));
        check("수강 취소", out.contains("알고리즘 수강 신청을 취소했습니다."));
        check("졸업요건 표시", out.contains("전공필수 : 6 → 6 / 12학점"));
        check("정상 종료", out.contains("프로그램을 종료합니다.") && !out.contains("예상하지 못한 오류"));

        System.out.println();
        System.out.println("통과 " + passed + "개 / 실패 " + failed + "개");
        if (failed > 0) {
            System.out.println("----- 실제 출력 -----");
            System.out.println(out);
            System.exit(1);
        }
    }

    private static String run(String script) {
        InputReader input = new InputReader(new Scanner(new StringReader(script)));
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            Main.createApp(input).run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "[통과] " : "[실패] ") + name);
    }
}
