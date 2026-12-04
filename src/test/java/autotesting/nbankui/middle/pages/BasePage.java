package autotesting.nbankui.middle.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.Alert;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.switchTo;
import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
public abstract class BasePage<T extends BasePage> {
    protected static final String CHOOSE_ACCOUNT_OPTION_TEXT = "-- Choose an account --";

    protected final ElementsCollection pageTitles = $$("h1");
    protected final ElementsCollection buttons = $$("button");
    protected final SelenideElement profileHeader = $(".profile-header");
    protected final SelenideElement userName = $(".user-name");
    protected final SelenideElement userUsername = $(".user-username");
    protected final SelenideElement accountSelect = $(".account-selector");
    protected final ElementsCollection accountOptions = accountSelect.$$("option");
    protected final SelenideElement enterAmountInput = $("input[placeholder='Enter amount']");

    public abstract String url();

    public abstract T checkIsOpened();

    public abstract T checkIsNotOpened();

    public T open() {
        return Selenide.open(url(), (Class<T>) this.getClass());
    }

    public T refresh() {
        Selenide.refresh();
        return (T) this;
    }

    public <P extends BasePage> P getPage(Class<P> pageClass) {
        return Selenide.page(pageClass);
    }

    public T checkAlertMessageAndAccept(String expectedMessage) {
        Alert alert = switchTo().alert();
        String alertText = alert.getText();
        log.info("Alert: {}", alertText);
        assertThat(alertText).isEqualTo(expectedMessage);
        alert.accept();
        return (T) this;
    }

    public T checkHeader(String expectedName, String username) {
        userName.shouldHave(exactText(expectedName));
        userUsername.shouldHave(exactText("@" + username));
        return (T) this;
    }

    protected String accountOption(String accountNumber, String balance) {
        return "%s (Balance: $%s)".formatted(accountNumber, balance);
    }
}
