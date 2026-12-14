package autotesting.nbankui.middle.tests;

import autotesting.nbankapi.iteration2.senior.assertions.AccountAssertions;
import autotesting.nbankapi.iteration2.senior.models.account.CreateAccountResponseDto;
import autotesting.nbankapi.iteration2.senior.models.admin.CreateUserRequestDto;
import autotesting.nbankapi.iteration2.senior.specs.RequestSpecs;
import autotesting.nbankapi.iteration2.senior.steps.AccountSteps;
import autotesting.nbankapi.iteration2.senior.steps.DepositSteps;
import autotesting.nbankui.middle.enums.ConfirmCheckbox;
import autotesting.nbankui.middle.enums.RecipientAccount;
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

public class TransferFromOneAccountToAnotherUiTest extends BaseUiTest {
    private static final String REGULAR_TRANSFER_AMOUNT = "100";
    private static final String SETUP_BALANCE_UI = "1000.00";
    private static final String REGULAR_SENDER_BALANCE_UI = "900.00";
    private static final String REGULAR_RECIPIENT_BALANCE_UI = "100.00";
    private static final String MAX_TRANSFER_AMOUNT_PLUS_STEP = "10000.01";
    private static final String BALANCE_ABOVE_TRANSFER_LIMIT_UI = "10010.00";
    private static final String FLOAT_TRANSFER_AMOUNT = "10.10";
    private static final String FLOAT_SENDER_BALANCE_UI = "989.90";
    private static final String FLOAT_RECIPIENT_BALANCE_UI = "10.10";
    private static final String AMOUNT_ABOVE_BALANCE = "1001";
    private static final String ZERO_TRANSFER_AMOUNT = "0";

    private static final int SETUP_DEPOSIT_AMOUNT = 1000;
    // TR-05: баланс 10010 = два депозита по лимиту и один маленький
    private static final int DEPOSIT_AT_LIMIT_AMOUNT = 5000;
    private static final int SMALL_DEPOSIT_AMOUNT = 10;
    // Опции в списке "Select Your Account": placeholder "-- Choose an account --" + счета
    private static final int ONE_ACCOUNT_OPTIONS_COUNT = 2;
    private static final int TWO_ACCOUNT_OPTIONS_COUNT = 3;

    private CreateUserRequestDto userA;
    private RequestSpecification userASpec;
    private CreateAccountResponseDto accountUserA;

    @BeforeEach
    public void setUp() {
        // Предусловия (API)
        userA = createUser();
        userASpec = RequestSpecs.authAsUser(userA.getUsername(), userA.getPassword());
        accountUserA = AccountSteps.createAccount(userASpec);
    }

    private static Stream<Arguments> validTransferCases() {
        return Stream.of(
                // caseName | amount | senderBalance | recipientBalance
                Arguments.of("regular amount", REGULAR_TRANSFER_AMOUNT,
                        REGULAR_SENDER_BALANCE_UI, REGULAR_RECIPIENT_BALANCE_UI),
                Arguments.of("float amount", FLOAT_TRANSFER_AMOUNT,
                        FLOAT_SENDER_BALANCE_UI, FLOAT_RECIPIENT_BALANCE_UI)
        );
    }

    @DisplayName("UI-TR-01. Успешный перевод другому пользователю")
    @ParameterizedTest(name = "{0}")
    @MethodSource("validTransferCases")
    public void shouldTransferToOtherUserWhenAllDataValid(String caseName, String amount, String senderBalance,
                                                          String recipientBalance) {
        // Предусловия (API)
        DepositSteps.deposit(userASpec, accountUserA.getId(), SETUP_DEPOSIT_AMOUNT);
        CreateUserRequestDto userB = createUser();
        RequestSpecification userBSpec = RequestSpecs.authAsUser(userB.getUsername(), userB.getPassword());
        CreateAccountResponseDto accountUserB = AccountSteps.createAccount(userBSpec);
        // Предусловия (UI)
        loginAndOpenDashboard(userA)
                // Шаг 1
                .goToTransfer()
                .checkFormIsDisplayed()
                // Шаг 2
                .checkAccountOptionsCount(ONE_ACCOUNT_OPTIONS_COUNT)
                .checkAccountBalance(accountUserA.getAccountNumber(), SETUP_BALANCE_UI)
                // Шаг 3
                .selectAccount(accountUserA.getAccountNumber(), SETUP_BALANCE_UI)
                // Шаг 4
                .enterRecipientAccountNumber(accountUserB.getAccountNumber())
                // Шаг 5
                .enterAmount(amount)
                // Шаг 6
                .clickConfirmCheckbox()
                // Шаг 7-8
                .clickSendTransfer()
                .checkAlertMessageAndAccept(AlertMessage.TRANSFER_SUCCESS.format(
                        amount, accountUserB.getAccountNumber()))
                .checkIsOpened()
                .checkFormIsCleared()
                // Шаг 9
                .refresh()
                .checkAccountBalance(accountUserA.getAccountNumber(), senderBalance);
        // Шаг 10
        loginAndOpenDashboard(userB)
                .goToTransfer()
                .checkIsOpened()
                .checkAccountBalance(accountUserB.getAccountNumber(), recipientBalance);
        // Шаг 11: проверка балансов на сервере через API
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userASpec),
                accountUserA.getId(), Double.parseDouble(senderBalance));
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userBSpec),
                accountUserB.getId(), Double.parseDouble(recipientBalance));
    }

    @DisplayName("UI-TR-02. Успешный перевод на собственный счет")
    @Test
    public void shouldTransferToOwnAccountWhenAllDataValid() {
        // Предусловия (API)
        DepositSteps.deposit(userASpec, accountUserA.getId(), SETUP_DEPOSIT_AMOUNT);
        CreateAccountResponseDto secondAccountUserA = AccountSteps.createAccount(userASpec);
        // Предусловия (UI)
        loginAndOpenDashboard(userA)
                // Шаг 1
                .goToTransfer()
                .checkFormIsDisplayed()
                // Шаг 2
                .checkAccountOptionsCount(TWO_ACCOUNT_OPTIONS_COUNT)
                .checkAccountBalance(accountUserA.getAccountNumber(), SETUP_BALANCE_UI)
                .checkAccountBalance(secondAccountUserA.getAccountNumber(), ZERO_BALANCE_UI)
                // Шаг 3
                .selectAccount(accountUserA.getAccountNumber(), SETUP_BALANCE_UI)
                // Шаг 4
                .enterRecipientAccountNumber(secondAccountUserA.getAccountNumber())
                // Шаг 5
                .enterAmount(REGULAR_TRANSFER_AMOUNT)
                // Шаг 6
                .clickConfirmCheckbox()
                // Шаг 7-8
                .clickSendTransfer()
                .checkAlertMessageAndAccept(AlertMessage.TRANSFER_SUCCESS.format(
                        REGULAR_TRANSFER_AMOUNT, secondAccountUserA.getAccountNumber()))
                .checkIsOpened()
                .checkFormIsCleared()
                // Шаг 9
                .refresh()
                .checkAccountBalance(accountUserA.getAccountNumber(), REGULAR_SENDER_BALANCE_UI)
                // Шаг 10
                .checkAccountBalance(secondAccountUserA.getAccountNumber(), REGULAR_RECIPIENT_BALANCE_UI);
        // Шаг 11: проверка балансов на сервере через API
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userASpec),
                accountUserA.getId(), Double.parseDouble(REGULAR_SENDER_BALANCE_UI));
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userASpec),
                secondAccountUserA.getId(), Double.parseDouble(REGULAR_RECIPIENT_BALANCE_UI));
    }

    private static Stream<Arguments> invalidFormTransferCases() {
        return Stream.of(
                // caseName | recipient | amount | checkbox | expectedMessage
                Arguments.of("checkbox not confirmed", RecipientAccount.ANOTHER_USER, REGULAR_TRANSFER_AMOUNT,
                        ConfirmCheckbox.UNCHECKED, AlertMessage.TRANSFER_INVALID_DATA.getMessage()),
                Arguments.of("non-existent account", RecipientAccount.NON_EXISTENT, REGULAR_TRANSFER_AMOUNT,
                        ConfirmCheckbox.CHECKED, AlertMessage.TRANSFER_NOT_FOUND_ACCOUNT.getMessage())
        );
    }

    @DisplayName("UI-TR-03. Перевод с некорректно заполненной формой")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidFormTransferCases")
    public void shouldNotTransferWhenFormIsInvalid(String caseName, RecipientAccount recipient, String amount,
                                                   ConfirmCheckbox confirmCheckbox, String expectedMessage) {
        // Предусловия (API)
        DepositSteps.deposit(userASpec, accountUserA.getId(), SETUP_DEPOSIT_AMOUNT);
        CreateUserRequestDto userB = createUser();
        RequestSpecification userBSpec = RequestSpecs.authAsUser(userB.getUsername(), userB.getPassword());
        CreateAccountResponseDto accountUserB = AccountSteps.createAccount(userBSpec);
        // Предусловия (UI)
        loginAndOpenDashboard(userA)
                // Шаг 1
                .goToTransfer()
                .checkFormIsDisplayed()
                // Шаг 2
                .checkAccountOptionsCount(ONE_ACCOUNT_OPTIONS_COUNT)
                .checkAccountBalance(accountUserA.getAccountNumber(), SETUP_BALANCE_UI)
                // Шаг 3
                .selectAccount(accountUserA.getAccountNumber(), SETUP_BALANCE_UI)
                // Шаг 4
                .enterRecipientAccountNumber(recipient.accountNumber(accountUserB))
                .enterAmount(amount)
                .setConfirmCheckbox(confirmCheckbox)
                // Шаг 5-6
                .clickSendTransfer()
                .checkAlertMessageAndAccept(expectedMessage)
                .refresh()
                .checkAccountBalance(accountUserA.getAccountNumber(), SETUP_BALANCE_UI);
        // Шаг 7: проверка балансов на сервере через API
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userASpec),
                accountUserA.getId(), Double.parseDouble(SETUP_BALANCE_UI));
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userBSpec),
                accountUserB.getId(), Double.parseDouble(ZERO_BALANCE_UI));
    }

    private static Stream<Arguments> serverRejectedTransferCases() {
        return Stream.of(
                // caseName | amount | expectedMessage
                Arguments.of("amount above balance", AMOUNT_ABOVE_BALANCE,
                        AlertMessage.TRANSFER_INSUFFICIENT_FUNDS.getMessage()),
                Arguments.of("zero amount", ZERO_TRANSFER_AMOUNT,
                        AlertMessage.TRANSFER_ZERO_AMOUNT.getMessage())
        );
    }

    @DisplayName("UI-TR-04. Перевод, отклоненный сервером")
    @ParameterizedTest(name = "{0}")
    @MethodSource("serverRejectedTransferCases")
    public void shouldShowErrorAlertWhenTransferRejectedByServer(String caseName, String amount,
                                                                 String expectedMessage) {
        // Предусловия (API)
        DepositSteps.deposit(userASpec, accountUserA.getId(), SETUP_DEPOSIT_AMOUNT);
        CreateUserRequestDto userB = createUser();
        RequestSpecification userBSpec = RequestSpecs.authAsUser(userB.getUsername(), userB.getPassword());
        CreateAccountResponseDto accountUserB = AccountSteps.createAccount(userBSpec);
        // Предусловия (UI)
        loginAndOpenDashboard(userA)
                // Шаг 1
                .goToTransfer()
                .checkFormIsDisplayed()
                // Шаг 2
                .checkAccountOptionsCount(ONE_ACCOUNT_OPTIONS_COUNT)
                .checkAccountBalance(accountUserA.getAccountNumber(), SETUP_BALANCE_UI)
                // Шаг 3
                .selectAccount(accountUserA.getAccountNumber(), SETUP_BALANCE_UI)
                // Шаг 4
                .enterRecipientAccountNumber(accountUserB.getAccountNumber())
                .enterAmount(amount)
                .clickConfirmCheckbox()
                // Шаг 5-6
                .clickSendTransfer()
                .checkAlertMessageAndAccept(expectedMessage)
                .refresh()
                .checkAccountBalance(accountUserA.getAccountNumber(), SETUP_BALANCE_UI);
        // Шаг 7: проверка балансов на сервере через API
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userASpec),
                accountUserA.getId(), Double.parseDouble(SETUP_BALANCE_UI));
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userBSpec),
                accountUserB.getId(), Double.parseDouble(ZERO_BALANCE_UI));
    }

    @DisplayName("UI-TR-05. Перевод больше лимита")
    @Test
    public void shouldShowErrorAlertWhenAmountExceedsLimit() {
        // Предусловия (API)
        DepositSteps.deposit(userASpec, accountUserA.getId(), DEPOSIT_AT_LIMIT_AMOUNT);
        DepositSteps.deposit(userASpec, accountUserA.getId(), DEPOSIT_AT_LIMIT_AMOUNT);
        DepositSteps.deposit(userASpec, accountUserA.getId(), SMALL_DEPOSIT_AMOUNT);
        CreateUserRequestDto userB = createUser();
        RequestSpecification userBSpec = RequestSpecs.authAsUser(userB.getUsername(), userB.getPassword());
        CreateAccountResponseDto accountUserB = AccountSteps.createAccount(userBSpec);
        // Предусловия (UI)
        loginAndOpenDashboard(userA)
                // Шаг 1
                .goToTransfer()
                .checkFormIsDisplayed()
                // Шаг 2
                .checkAccountOptionsCount(ONE_ACCOUNT_OPTIONS_COUNT)
                .checkAccountBalance(accountUserA.getAccountNumber(), BALANCE_ABOVE_TRANSFER_LIMIT_UI)
                // Шаг 3
                .selectAccount(accountUserA.getAccountNumber(), BALANCE_ABOVE_TRANSFER_LIMIT_UI)
                // Шаг 4
                .enterRecipientAccountNumber(accountUserB.getAccountNumber())
                .enterAmount(MAX_TRANSFER_AMOUNT_PLUS_STEP)
                .clickConfirmCheckbox()
                // Шаг 5-6
                .clickSendTransfer()
                .checkAlertMessageAndAccept(AlertMessage.TRANSFER_ABOVE_LIMIT.getMessage())
                .refresh()
                .checkAccountBalance(accountUserA.getAccountNumber(), BALANCE_ABOVE_TRANSFER_LIMIT_UI);
        // Шаг 7: проверка балансов на сервере через API
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userASpec),
                accountUserA.getId(), Double.parseDouble(BALANCE_ABOVE_TRANSFER_LIMIT_UI));
        AccountAssertions.assertAccountBalance(softly, AccountSteps.getAccounts(userBSpec),
                accountUserB.getId(), Double.parseDouble(ZERO_BALANCE_UI));
    }

    private UserDashboard loginAndOpenDashboard(CreateUserRequestDto user) {
        authAsUser(user);
        return new UserDashboard().open()
                .checkIsOpened()
                .checkHeader(NONAME_TEXT, user.getUsername());
    }
}
