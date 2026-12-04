package autotesting.nbankui.middle.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exactValue;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class EditProfilePage extends BasePage<EditProfilePage> {
    private static final String EDIT_PROFILE_TEXT = "Edit Profile";
    private static final String SAVE_CHANGES_BUTTON_TEXT = "Save Changes";

    private final SelenideElement pageTitle = pageTitles.findBy(text(EDIT_PROFILE_TEXT));
    private final SelenideElement newNameInput = $("input[placeholder='Enter new name']");
    private final SelenideElement saveChangesButton = buttons.findBy(text(SAVE_CHANGES_BUTTON_TEXT));

    @Override
    public String url() {
        return "/edit-profile";
    }

    @Override
    public EditProfilePage checkIsOpened() {
        pageTitle.shouldBe(visible);
        return this;
    }

    @Override
    public EditProfilePage checkIsNotOpened() {
        pageTitle.shouldNot(exist);
        return this;
    }

    public EditProfilePage checkFormIsDisplayed(String currentName) {
        pageTitle.shouldBe(visible);
        newNameInput.shouldBe(visible).shouldHave(exactValue(currentName));
        saveChangesButton.shouldBe(visible);
        return this;
    }

    public EditProfilePage enterName(String name) {
        newNameInput.setValue(name);
        newNameInput.shouldHave(exactValue(name));
        return this;
    }

    public EditProfilePage clickSaveChanges() {
        saveChangesButton.click();
        return this;
    }
}
