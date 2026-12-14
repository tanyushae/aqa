package autotesting.nbankui.senior.elements;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exactText;

public class ProfileHeader extends BaseElement {
    private final SelenideElement userName = find(".user-name");
    private final SelenideElement userUsername = find(".user-username");

    public ProfileHeader(SelenideElement element) {
        super(element);
    }

    public void checkName(String name) {
        userName.shouldHave(exactText(name));
    }

    public void checkUsername(String username) {
        userUsername.shouldHave(exactText("@" + username));
    }

    public void click() {
        element.click();
    }
}
