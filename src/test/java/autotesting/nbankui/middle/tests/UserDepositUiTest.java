package autotesting.nbankui.middle.tests;

import autotesting.nbankapi.iteration2.senior.assertions.AccountAssertions;
import autotesting.nbankapi.iteration2.senior.models.account.CreateAccountResponseDto;
import autotesting.nbankapi.iteration2.senior.models.admin.CreateUserRequestDto;
import autotesting.nbankapi.iteration2.senior.specs.RequestSpecs;
import autotesting.nbankapi.iteration2.senior.steps.AccountSteps;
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

public class UserDepositUiTest extends BaseUiTest {
    // Суммы: строки, как их вводят в поле и как они показываются в сообщении
    private static final String REGULAR_DEPOSIT_AMOUNT = "100";
    private static final String FLOAT_DEPOSIT_AMOUNT = "12.34";
    private static final String MAX_DEPOSIT_AMOUNT_PLUS_STEP = "5000.01";
    private static final String ZERO_DEPOSIT_AMOUNT = "0";

    // Баланс в списке счетов после депозита (всегда с двумя знаками)
    private static final String REGULAR_DEPOSIT_BALANCE_UI = "100.00";
    private static final String FLOAT_DEPOSIT_BALANCE_UI = "12.34";

    private CreateUserRequestDto user;
    private RequestSpecification userSpec;
    private CreateAccountResponseDto account;

    @BeforeEach
    public void setUp() {
        // Предусловия (API)
        user = createUser();
        userSpec = RequestSpecs.authAsUser(user.getUsername(), user.getPassword());
        account = AccountSteps.createAccount(userSpec);
        // Предусловия (UI)
        authAsUser(user);
        new UserDashboard().open()
                .checkIsOpened()
                .checkHeader(NONAME_TEXT, user.getUsername());
    }

    private static Stream<Arguments> validDepositCases() {
        return Stream.of(
                // caseName | amount | expectedBalanceUi
                Arguments.of("regular amount", REGULAR_DEPOSIT_AMOUNT, REGULAR_DEPOSIT_BALANCE_UI),
                Arguments.of("float amount", FLOAT_DEPOSIT_AMOUNT, FLOAT_DEPOSIT_BALANCE_UI)
        );
    }

    @DisplayName("UI-DEP-01. Успешный депозит")
    @ParameterizedTest(name = "{0}")
    @MethodSource("validDepositCases")
    public void shouldDepositWhenAmountIsValid(String caseName, String amount, String expectedBalanceUi) {
        // Шаг 1
        new UserDashboard().goToDeposit()
                .checkFormIsDisplayed(account.getAccountNumber(), ZERO_BALANCE_UI)
                // Шаг 2
                .selectAccount(account.getAccountNumber(), ZERO_BALANCE_UI)
                // Шаг 3
                .enterAmount(amount)
                // Шаг 4-5
                .clickDeposit()
                .checkAlertMessageAndAccept(AlertMessage.DEPOSIT_SUCCESS.format(amount, account.getAccountNumber()))
                .getPage(UserDashboard.class).checkIsOpened()
                // Шаг 6
                .goToDeposit()
                .checkAccountBalance(account.getAccountNumber(), expectedBalanceUi);
        // Шаг 7: проверка баланса на сервере через API
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userSpec),
                account.getId(), Double.parseDouble(amount));
    }

    private static Stream<Arguments> invalidDepositCases() {
        return Stream.of(
                // caseName | amount | expectedMessage
                Arguments.of("max amount plus 0.01", MAX_DEPOSIT_AMOUNT_PLUS_STEP,
                        AlertMessage.DEPOSIT_ABOVE_LIMIT.getMessage()),
                Arguments.of("zero amount", ZERO_DEPOSIT_AMOUNT,
                        AlertMessage.DEPOSIT_INVALID_AMOUNT.getMessage())
        );
    }

    @DisplayName("UI-DEP-02. Депозит некорректной суммы")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidDepositCases")
    public void shouldNotDepositWhenAmountIsInvalid(String caseName, String amount, String expectedMessage) {
        // Шаг 1
        new UserDashboard().goToDeposit()
                .checkFormIsDisplayed(account.getAccountNumber(), ZERO_BALANCE_UI)
                // Шаг 2
                .selectAccount(account.getAccountNumber(), ZERO_BALANCE_UI)
                // Шаг 3
                .enterAmount(amount)
                // Шаг 4-5
                .clickDeposit()
                .checkAlertMessageAndAccept(expectedMessage)
                .checkIsOpened()
                // Шаг 6
                .refresh()
                .checkAccountBalance(account.getAccountNumber(), ZERO_BALANCE_UI);
        // Шаг 7: проверка баланса на сервере через API
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userSpec),
                account.getId(), Double.parseDouble(ZERO_BALANCE_UI));
    }

    @DisplayName("UI-DEP-03. Двойной клик по кнопке Deposit")
    @Test
    public void shouldDepositOnceWhenDoubleClickButton() {
        // Шаг 1
        new UserDashboard().goToDeposit()
                .checkFormIsDisplayed(account.getAccountNumber(), ZERO_BALANCE_UI)
                // Шаг 2
                .selectAccount(account.getAccountNumber(), ZERO_BALANCE_UI)
                // Шаг 3
                .enterAmount(REGULAR_DEPOSIT_AMOUNT)
                // Шаг 4-5
                .doubleClickDeposit()
                .checkAlertMessageAndAccept(AlertMessage.DEPOSIT_SUCCESS.format(
                        REGULAR_DEPOSIT_AMOUNT, account.getAccountNumber()))
                .getPage(UserDashboard.class).checkIsOpened()
                // Шаг 6
                .goToDeposit()
                .checkAccountBalance(account.getAccountNumber(), REGULAR_DEPOSIT_BALANCE_UI);
        // Шаг 7: проверка баланса на сервере через API
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userSpec),
                account.getId(), Double.parseDouble(REGULAR_DEPOSIT_BALANCE_UI));
    }
}
