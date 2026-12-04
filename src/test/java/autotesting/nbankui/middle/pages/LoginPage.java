package autotesting.nbankui.middle.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class LoginPage extends BasePage<LoginPage> {
    private static final String LOGIN_TEXT = "Login";

    private final SelenideElement pageTitle = pageTitles.findBy(text(LOGIN_TEXT));
    private final SelenideElement usernameInput = $("input[placeholder='Username']");
    private final SelenideElement passwordInput = $("input[placeholder='Password']");
    private final SelenideElement loginButton = buttons.findBy(exactText(LOGIN_TEXT));

    @Override
    public String url() {
        return "/login";
    }

    @Override
    public LoginPage checkIsOpened() {
        pageTitle.shouldBe(visible);
        return this;
    }

    @Override
    public LoginPage checkIsNotOpened() {
        pageTitle.shouldNot(exist);
        return this;
    }

    public LoginPage checkFormIsDisplayed() {
        pageTitle.shouldBe(visible);
        usernameInput.shouldBe(visible);
        passwordInput.shouldBe(visible);
        loginButton.shouldBe(visible);
        return this;
    }
}

