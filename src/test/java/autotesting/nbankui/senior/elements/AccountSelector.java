package autotesting.nbankui.senior.elements;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static org.assertj.core.api.Assertions.assertThat;

public class AccountSelector extends BaseElement {
    private static final String CHOOSE_ACCOUNT_OPTION_TEXT = "-- Choose an account --";
    private final ElementsCollection accountOptions = findAll("option");

    public AccountSelector(SelenideElement element) {
        super(element);
    }

    private String accountOption(String accountNumber, String balance) {
        return "%s (Balance: $%s)".formatted(accountNumber, balance);
    }

    private List<AccountOption> getAccountOptions() {
        return generatePageElements(
                accountOptions.excludeWith(exactText(CHOOSE_ACCOUNT_OPTION_TEXT)), AccountOption::new);
    }

    public void selectAccount(String accountNumber, String balance) {
        String option = accountOption(accountNumber, balance);
        element.selectOption(option);
        element.getSelectedOption().shouldHave(exactText(option));
    }

    public void checkIsDisplayed() {
        element.shouldBe(visible);
        accountOptions.findBy(exactText(CHOOSE_ACCOUNT_OPTION_TEXT)).should(exist);
    }

    public void checkHasAccount(String accountNumber, String balance) {
        accountOptions.findBy(exactText(accountOption(accountNumber, balance))).should(exist);
    }

    public void checkOptionsCount(int expectedCount) {
        accountOptions.shouldHave(size(expectedCount));
        accountOptions.findBy(exactText(CHOOSE_ACCOUNT_OPTION_TEXT)).should(exist);
    }

    public void checkAccountBalance(String accountNumber, String balance) {
        accountOptions.findBy(text(accountNumber + " ")).should(exist);
        AccountOption option = getAccountOptions().stream()
                .filter(o -> o.getAccountNumber().equals(accountNumber))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "AccountNumber " + accountNumber + " not found in the list"));
        assertThat(option.getBalance()).isEqualTo(balance);
    }

    public void checkNothingSelected() {
        element.getSelectedOption().shouldHave(exactText(CHOOSE_ACCOUNT_OPTION_TEXT));
    }
}
