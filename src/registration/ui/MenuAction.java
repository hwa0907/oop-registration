package registration.ui;

/**
 * 메뉴 항목 하나의 규약.
 * ConsoleApp 은 어떤 메뉴인지 몰라도 getTitle()로 보여 주고 execute()로 실행한다. (다형성)
 * 새 메뉴는 이 인터페이스를 구현한 클래스를 추가해서 등록하면 되고, ConsoleApp 은 고치지 않는다. (개방-폐쇄 원칙)
 */
public interface MenuAction {

    /** 메뉴 목록에 표시할 이름 */
    String getTitle();

    /** 메뉴를 골랐을 때 할 일 */
    void execute();
}
