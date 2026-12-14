package autotesting.nbankui.middle.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;

public class UserDashboard extends BasePage<UserDashboard> {
    private static final String USER_DASHBOARD_TEXT = "User Dashboard";
    private static final String DEPOSIT_MONEY_TEXT = "Deposit Money";
    private static final String MAKE_A_TRANSFER_TEXT = "Make a Transfer";

    private final SelenideElement pageTitle = pageTitles.findBy(text(USER_DASHBOARD_TEXT));
    private final SelenideElement depositMoneyButton = buttons.findBy(text(DEPOSIT_MONEY_TEXT));
    private final SelenideElement makeTransferButton = buttons.findBy(text(MAKE_A_TRANSFER_TEXT));

    @Override
    public String url() {
        return "/dashboard";
    }

    @Override
    public UserDashboard checkIsOpened() {
        pageTitle.shouldBe(visible);
        return this;
    }

    @Override
    public UserDashboard checkIsNotOpened() {
        pageTitle.shouldNot(exist);
        return this;
    }

    public DepositPage goToDeposit() {
        depositMoneyButton.click();
        return new DepositPage();
    }

    public EditProfilePage goToEditProfile() {
        profileHeader.click();
        return new EditProfilePage();
    }

    public TransferPage goToTransfer() {
        makeTransferButton.click();
        return new TransferPage();
    }
}
