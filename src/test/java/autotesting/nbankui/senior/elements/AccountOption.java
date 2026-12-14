package autotesting.nbankui.senior.elements;

import com.codeborne.selenide.SelenideElement;
import lombok.Getter;

@Getter
public class AccountOption extends BaseElement {
    private final String accountNumber;
    private final String balance;

    public AccountOption(SelenideElement element) {
        super(element);
        String text = element.getText();
        accountNumber = text.split(" ")[0];
        balance = text.split(" ")[2].replace("$", "").replace(")", "");
    }
}
