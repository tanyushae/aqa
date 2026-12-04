package autotesting.nbankui.middle.tests;

import autotesting.nbankui.middle.pages.BasePage;
import autotesting.nbankui.middle.pages.DepositPage;
import autotesting.nbankui.middle.pages.EditProfilePage;
import autotesting.nbankui.middle.pages.LoginPage;
import autotesting.nbankui.middle.pages.TransferPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

public class UnauthorizedAccessUiTest extends BaseUiTest {
    private static Stream<Arguments> protectedPagesCases() {
        return Stream.of(
                // caseName | page
                Arguments.of("deposit page", new DepositPage()),
                Arguments.of("edit profile page", new EditProfilePage()),
                Arguments.of("transfer page", new TransferPage())
        );
    }

    @DisplayName("UI-AUTH-01. Доступ к страницам без входа")
    @ParameterizedTest(name = "{0}")
    @MethodSource("protectedPagesCases")
    public void shouldRedirectToLoginPageWhenUserIsNotLoggedIn(String caseName, BasePage<?> page) {
        // Шаг 1
        page.open();
        webdriver().shouldNotHave(urlContaining(page.url()));
        new LoginPage().checkFormIsDisplayed();
        page.checkIsNotOpened();
    }
}
