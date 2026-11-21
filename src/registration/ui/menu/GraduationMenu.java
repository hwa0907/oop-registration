package registration.ui.menu;

import registration.graduation.RequirementStatus;
import registration.service.GraduationService;
import registration.ui.ConsoleView;
import registration.ui.MenuAction;
import registration.ui.StudentSession;

import java.util.Objects;

/** 6. 졸업요건 확인: 요건마다 이수 완료분과 이번 학기 신청분까지 더한 예상치를 보여 준다. */
public class GraduationMenu implements MenuAction {
    private final ConsoleView view;
    private final GraduationService graduationService;
    private final StudentSession session;

    public GraduationMenu(ConsoleView view, GraduationService graduationService, StudentSession session) {
        this.view = Objects.requireNonNull(view);
        this.graduationService = Objects.requireNonNull(graduationService);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public String getTitle() {
        return "졸업요건 확인";
    }

    @Override
    public void execute() {
        view.printMessage("항목 : 이수 → 이번 학기 포함 / 기준");
        for (RequirementStatus status : graduationService.check(session.getStudent())) {
            view.printMessage("  " + status.name() + " : " + status.earned() + " → " + status.expected()
                    + " / " + status.required() + status.unit() + "  " + stateOf(status));
        }
    }

    private String stateOf(RequirementStatus status) {
        if (status.isSatisfied()) {
            return "[충족]";
        }
        if (status.isExpectedToSatisfy()) {
            return "[이번 학기 이수하면 충족]";
        }
        return "[" + (status.required() - status.expected()) + status.unit() + " 부족]";
    }
}
