package autotesting.nbankui.senior.tests;

import autotesting.nbankapi.iteration2.senior.steps.UserSteps;
import autotesting.nbankui.senior.AlertMessage;
import autotesting.nbankui.senior.pages.UserDashboard;
import autotesting.nbankui.senior.support.annotations.UserSession;
import autotesting.nbankui.senior.support.storage.SessionStorage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

public class UserNameUpdateUiTest extends BaseUiTest {
    private static final String VALID_PROFILE_NAME = "New Name";
    private static final String NO_NAME_IN_API = null;
    private static final String ONE_WORD_NAME = "NewName";
    private static final String EMPTY_NAME = "";

    @UserSession
    @DisplayName("UI-NAME-01. Успешное изменение имени")
    @Test
    public void shouldUpdateNameWhenNameIsValid() {
        // Предусловия (UI)
        openUserDashboard(NONAME_TEXT)
                // Шаг 1
                .goToEditProfile()
                .checkFormIsDisplayed(EMPTY_NAME)
                // Шаг 2
                .enterName(VALID_PROFILE_NAME)
                // Шаг 3-4
                .clickSaveChanges()
                .checkAlertMessageAndAccept(AlertMessage.NAME_UPDATED_SUCCESS.getMessage())
                .checkHeader(VALID_PROFILE_NAME, SessionStorage.getUser().getUsername())
                // Шаг 5
                .refresh()
                .checkHeader(VALID_PROFILE_NAME, SessionStorage.getUser().getUsername());
        // Шаг 6: проверка имени на сервере через API
        softly.assertThat(UserSteps.getProfile(SessionStorage.getSpec()).getName()).isEqualTo(VALID_PROFILE_NAME);
    }

    private static Stream<Arguments> invalidNameCases() {
        return Stream.of(
                // caseName | newName | expectedMessage
                Arguments.of("one word", ONE_WORD_NAME,
                        AlertMessage.NAME_INVALID_FORMAT.getMessage()),
                Arguments.of("empty name", EMPTY_NAME,
                        AlertMessage.NAME_EMPTY.getMessage())
        );
    }

    @UserSession
    @DisplayName("UI-NAME-02. Невалидное имя")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidNameCases")
    public void shouldNotUpdateNameWhenNameIsInvalid(String caseName, String newName, String expectedMessage) {
        // Предусловия (UI)
        openUserDashboard(NONAME_TEXT)
                // Шаг 1
                .goToEditProfile()
                .checkFormIsDisplayed(EMPTY_NAME)
                // Шаг 2
                .enterName(newName)
                // Шаг 3-4
                .clickSaveChanges()
                .checkAlertMessageAndAccept(expectedMessage)
                .checkHeader(NONAME_TEXT, SessionStorage.getUser().getUsername())
                // Шаг 5
                .refresh()
                .checkHeader(NONAME_TEXT, SessionStorage.getUser().getUsername());
        // Шаг 6: проверка имени на сервере через API
        softly.assertThat(UserSteps.getProfile(SessionStorage.getSpec()).getName()).isEqualTo(NO_NAME_IN_API);
    }

    @UserSession
    @DisplayName("UI-NAME-03. Новое имя совпадает с текущим")
    @Test
    public void shouldNotUpdateNameWhenNameIsSameAsCurrent() {
        // Предусловия (API)
        UserSteps.updateProfileName(SessionStorage.getSpec(), VALID_PROFILE_NAME);
        // Предусловия (UI)
        openUserDashboard(VALID_PROFILE_NAME)
                // Шаг 1
                .goToEditProfile()
                .checkFormIsDisplayed(VALID_PROFILE_NAME)
                // Шаг 2
                .enterName(VALID_PROFILE_NAME)
                // Шаг 3-4
                .clickSaveChanges()
                .checkAlertMessageAndAccept(AlertMessage.NAME_THE_SAME.getMessage())
                .checkHeader(VALID_PROFILE_NAME, SessionStorage.getUser().getUsername())
                // Шаг 5
                .refresh()
                .checkHeader(VALID_PROFILE_NAME, SessionStorage.getUser().getUsername());
        // Шаг 6: проверка имени на сервере через API
        softly.assertThat(UserSteps.getProfile(SessionStorage.getSpec()).getName()).isEqualTo(VALID_PROFILE_NAME);
    }

    private UserDashboard openUserDashboard(String expectedName) {
        return new UserDashboard().open()
                .checkIsOpened()
                .checkHeader(expectedName, SessionStorage.getUser().getUsername());
    }
}
