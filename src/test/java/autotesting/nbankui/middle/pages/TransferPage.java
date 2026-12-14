package autotesting.nbankui.middle.pages;

import autotesting.nbankui.middle.enums.ConfirmCheckbox;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.checked;
import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.withText;
import static com.codeborne.selenide.Selenide.$;

public class TransferPage extends BasePage<TransferPage> {
    private static final String MAKE_A_TRANSFER_TEXT = "Make a Transfer";
    private static final String NEW_TRANSFER_BUTTON_TEXT = "New Transfer";
    private static final String TRANSFER_AGAIN_BUTTON_TEXT = "Transfer Again";
    private static final String SELECT_ACCOUNT_TEXT = "Select Your Account:";
    private static final String RECIPIENT_NAME_TEXT = "Recipient Name:";
    private static final String RECIPIENT_ACCOUNT_NUMBER_TEXT = "Recipient Account Number:";
    private static final String AMOUNT_TEXT = "Amount:";
    private static final String CONFIRM_DETAILS_TEXT = "Confirm details are correct";
    private static final String SEND_TRANSFER_BUTTON_TEXT = "Send Transfer";

    private final SelenideElement pageTitle = pageTitles.findBy(text(MAKE_A_TRANSFER_TEXT));
    private final SelenideElement newTransferButton = buttons.findBy(text(NEW_TRANSFER_BUTTON_TEXT));
    private final SelenideElement transferAgainButton = buttons.findBy(text(TRANSFER_AGAIN_BUTTON_TEXT));
    private final SelenideElement accountSelectText = $(withText(SELECT_ACCOUNT_TEXT));
    private final SelenideElement recipientNameText = $(withText(RECIPIENT_NAME_TEXT));
    private final SelenideElement recipientNameInput =
            $("input[placeholder='Enter recipient name']");
    private final SelenideElement recipientAccountNumberText = $(withText(RECIPIENT_ACCOUNT_NUMBER_TEXT));
    private final SelenideElement recipientAccountNumberInput =
            $("input[placeholder='Enter recipient account number']");
    private final SelenideElement amountText = $(withText(AMOUNT_TEXT));
    private final SelenideElement confirmDetailsText = $(withText(CONFIRM_DETAILS_TEXT));
    private final SelenideElement confirmCheckbox = $("input[id=confirmCheck]");
    private final SelenideElement sendTransferButton = buttons.findBy(text(SEND_TRANSFER_BUTTON_TEXT));

    @Override
    public String url() {
        return "/transfer";
    }

    @Override
    public TransferPage checkIsOpened() {
        pageTitle.shouldBe(visible);
        return this;
    }

    @Override
    public TransferPage checkIsNotOpened() {
        pageTitle.shouldNot(exist);
        return this;
    }

    public TransferPage checkFormIsDisplayed() {
        pageTitle.shouldBe(visible);
        newTransferButton.shouldBe(visible);
        transferAgainButton.shouldBe(visible);
        accountSelectText.shouldBe(visible);
        accountSelect.shouldBe(visible);
        recipientNameText.shouldBe(visible);
        recipientNameInput.shouldBe(visible).shouldBe(empty);
        recipientAccountNumberText.shouldBe(visible);
        recipientAccountNumberInput.shouldBe(visible).shouldBe(empty);
        amountText.shouldBe(visible);
        enterAmountInput.shouldBe(visible).shouldBe(empty);
        confirmDetailsText.shouldBe(visible);
        confirmCheckbox.shouldBe(visible).shouldNotBe(checked);
        sendTransferButton.shouldBe(visible);
        return this;
    }

    public TransferPage checkAccountOptionsCount(int expectedCount) {
        accountOptions.shouldHave(size(expectedCount));
        accountOptions.findBy(exactText(CHOOSE_ACCOUNT_OPTION_TEXT)).should(exist);
        return this;
    }

    public TransferPage selectAccount(String accountNumber, String balance) {
        String option = accountOption(accountNumber, balance);
        accountSelect.selectOption(option);
        accountSelect.getSelectedOption().shouldHave(exactText(option));
        return this;
    }

    public TransferPage enterRecipientAccountNumber(String recipientAccountNumber) {
        recipientAccountNumberInput.setValue(recipientAccountNumber);
        recipientAccountNumberInput.shouldHave(value(recipientAccountNumber));
        return this;
    }

    public TransferPage enterAmount(String amount) {
        enterAmountInput.setValue(amount);
        enterAmountInput.shouldHave(value(amount));
        return this;
    }

    public TransferPage clickConfirmCheckbox() {
        confirmCheckbox.click();
        confirmCheckbox.shouldBe(checked);
        return this;
    }

    public TransferPage checkConfirmCheckboxIsNotChecked() {
        confirmCheckbox.shouldNotBe(checked);
        return this;
    }

    public TransferPage setConfirmCheckbox(ConfirmCheckbox state) {
        return state.apply(this);
    }

    public TransferPage clickSendTransfer() {
        sendTransferButton.click();
        return this;
    }

    public TransferPage checkFormIsCleared() {
        accountSelect.getSelectedOption().shouldHave(exactText(CHOOSE_ACCOUNT_OPTION_TEXT));
        recipientNameInput.shouldBe(empty);
        recipientAccountNumberInput.shouldBe(empty);
        enterAmountInput.shouldBe(empty);
        confirmCheckbox.shouldNotBe(checked);
        return this;
    }

    public TransferPage checkAccountBalance(String accountNumber, String balance) {
        accountOptions.findBy(exactText(accountOption(accountNumber, balance))).should(exist);
        return this;
    }
}
