package autotesting.nbankui.middle.tests;

import autotesting.nbankapi.iteration2.senior.models.admin.CreateUserRequestDto;
import autotesting.nbankapi.iteration2.senior.specs.RequestSpecs;
import autotesting.nbankapi.iteration2.senior.steps.UserSteps;
import autotesting.nbankui.middle.AlertMessage;
import autotesting.nbankui.middle.pages.UserDashboard;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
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

    private CreateUserRequestDto user;
    private RequestSpecification userSpec;

    @BeforeEach
    public void setUp() {
        // Предусловия (API)
        user = createUser();
        userSpec = RequestSpecs.authAsUser(user.getUsername(), user.getPassword());
    }

    @DisplayName("UI-NAME-01. Успешное изменение имени")
    @Test
    public void shouldUpdateNameWhenNameIsValid() {
        // Предусловия (UI)
        loginAndOpenDashboard(NONAME_TEXT)
                // Шаг 1
                .goToEditProfile()
                .checkFormIsDisplayed(EMPTY_NAME)
                // Шаг 2
                .enterName(VALID_PROFILE_NAME)
                // Шаг 3-4
                .clickSaveChanges()
                .checkAlertMessageAndAccept(AlertMessage.NAME_UPDATED_SUCCESS.getMessage())
                .checkHeader(VALID_PROFILE_NAME, user.getUsername())
                // Шаг 5
                .refresh()
                .checkHeader(VALID_PROFILE_NAME, user.getUsername());
        // Шаг 6: проверка имени на сервере через API
        softly.assertThat(UserSteps.getProfile(userSpec).getName()).isEqualTo(VALID_PROFILE_NAME);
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

    @DisplayName("UI-NAME-02. Невалидное имя")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidNameCases")
    public void shouldNotUpdateNameWhenNameIsInvalid(String caseName, String newName, String expectedMessage) {
        // Предусловия (UI)
        loginAndOpenDashboard(NONAME_TEXT)
                // Шаг 1
                .goToEditProfile()
                .checkFormIsDisplayed(EMPTY_NAME)
                // Шаг 2
                .enterName(newName)
                // Шаг 3-4
                .clickSaveChanges()
                .checkAlertMessageAndAccept(expectedMessage)
                .checkHeader(NONAME_TEXT, user.getUsername())
                // Шаг 5
                .refresh()
                .checkHeader(NONAME_TEXT, user.getUsername());
        // Шаг 6: проверка имени на сервере через API
        softly.assertThat(UserSteps.getProfile(userSpec).getName()).isEqualTo(NO_NAME_IN_API);
    }

    @DisplayName("UI-NAME-03. Новое имя совпадает с текущим")
    @Test
    public void shouldNotUpdateNameWhenNameIsSameAsCurrent() {
        // Предусловия (API)
        UserSteps.updateProfileName(userSpec, VALID_PROFILE_NAME);
        // Предусловия (UI)
        loginAndOpenDashboard(VALID_PROFILE_NAME)
                // Шаг 1
                .goToEditProfile()
                .checkFormIsDisplayed(VALID_PROFILE_NAME)
                // Шаг 2
                .enterName(VALID_PROFILE_NAME)
                // Шаг 3-4
                .clickSaveChanges()
                .checkAlertMessageAndAccept(AlertMessage.NAME_THE_SAME.getMessage())
                .checkHeader(VALID_PROFILE_NAME, user.getUsername())
                // Шаг 5
                .refresh()
                .checkHeader(VALID_PROFILE_NAME, user.getUsername());
        // Шаг 6: проверка имени на сервере через API
        softly.assertThat(UserSteps.getProfile(userSpec).getName()).isEqualTo(VALID_PROFILE_NAME);
    }

    private UserDashboard loginAndOpenDashboard(String expectedName) {
        authAsUser(user);
        return new UserDashboard().open()
                .checkIsOpened()
                .checkHeader(expectedName, user.getUsername());
    }
}
