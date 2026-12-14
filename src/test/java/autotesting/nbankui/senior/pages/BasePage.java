package autotesting.nbankui.senior.pages;

import autotesting.nbankui.senior.elements.ProfileHeader;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.Alert;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.switchTo;
import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
public abstract class BasePage<T extends BasePage> {
    protected final ElementsCollection pageTitles = $$("h1");
    protected final ElementsCollection buttons = $$("button");
    protected final ProfileHeader profileHeader = new ProfileHeader($(".profile-header"));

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
        profileHeader.checkName(expectedName);
        profileHeader.checkUsername(username);
        return (T) this;
    }
}
