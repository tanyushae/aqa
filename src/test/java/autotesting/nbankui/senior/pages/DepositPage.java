package autotesting.nbankui.senior.pages;

import autotesting.nbankui.senior.elements.AccountSelector;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.withText;
import static com.codeborne.selenide.Selenide.$;

public class DepositPage extends BasePage<DepositPage> {
    private static final String DEPOSIT_MONEY_TEXT = "Deposit Money";
    private static final String SELECT_ACCOUNT_TEXT = "Select Account:";
    private static final String ENTER_AMOUNT_TEXT = "Enter Amount:";
    private static final String DEPOSIT_BUTTON_TEXT = "Deposit";

    private final AccountSelector accountSelector = new AccountSelector($(".account-selector"));
    private final SelenideElement enterAmountInput = $("input[placeholder='Enter amount']");
    private final SelenideElement pageTitle = pageTitles.findBy(text(DEPOSIT_MONEY_TEXT));
    private final SelenideElement accountSelectText = $(withText(SELECT_ACCOUNT_TEXT));
    private final SelenideElement enterAmountText = $(withText(ENTER_AMOUNT_TEXT));
    private final SelenideElement depositButton = buttons.findBy(text(DEPOSIT_BUTTON_TEXT));

    @Override
    public String url() {
        return "/deposit";
    }

    @Override
    public DepositPage checkIsOpened() {
        pageTitle.shouldBe(visible);
        return this;
    }

    @Override
    public DepositPage checkIsNotOpened() {
        pageTitle.shouldNot(exist);
        return this;
    }

    public DepositPage checkFormIsDisplayed(String accountNumber, String balance) {
        pageTitle.shouldBe(visible);
        accountSelectText.shouldBe(visible);
        accountSelector.checkIsDisplayed();
        accountSelector.checkHasAccount(accountNumber, balance);
        enterAmountText.shouldBe(visible);
        enterAmountInput.shouldBe(visible).shouldBe(empty);
        depositButton.shouldBe(visible);
        return this;
    }

    public DepositPage selectAccount(String accountNumber, String balance) {
        accountSelector.selectAccount(accountNumber, balance);
        return this;
    }

    public DepositPage enterAmount(String amount) {
        enterAmountInput.setValue(amount);
        enterAmountInput.shouldHave(value(amount));
        return this;
    }

    public DepositPage clickDeposit() {
        depositButton.click();
        return this;
    }

    public DepositPage doubleClickDeposit() {
        depositButton.doubleClick();
        return this;
    }

    public DepositPage checkAccountBalance(String accountNumber, String balance) {
        accountSelector.checkAccountBalance(accountNumber, balance);
        return this;
    }
}
