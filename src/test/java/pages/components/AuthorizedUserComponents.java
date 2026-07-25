package pages.components;

import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.WebElementCondition;
import dto.enums.Gender;
import dto.users.User;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;

public class AuthorizedUserComponents {
    WebElementCondition[] valid = {enabled, visible, clickable};

    public void clickOnUserAccountLink(){
        $(UserProfileSelectors.HEADERS_ACCOUNT_LINK_SELECTOR).click();
    }

    public void verifyProfileLinkContainsEmail(String email) {
        $(Selectors.byLinkText(email)).shouldBe(valid).shouldHave(text(email));
    }

    public void verifyProfileFieldsContainsUserData(User user) {
        if (user.getGender() != null) {
            if (user.getGender().equals(Gender.MALE)) $(UserProfileSelectors.MALE_GENDER_SELECTOR).shouldBe(selected);
            else $(UserProfileSelectors.FEMALE_GENDER_SELECTOR).shouldBe(selected);
        } else {
            $(UserProfileSelectors.MALE_GENDER_SELECTOR).shouldNotBe(selected);
            $(UserProfileSelectors.FEMALE_GENDER_SELECTOR).shouldNotBe(selected);
        }
        $(UserProfileSelectors.FIRST_NAME_SELECTOR).shouldHave(value(user.getFirstName()));
        $(UserProfileSelectors.LAST_NAME_SELECTOR).shouldHave(value(user.getLastName()));
        $(UserProfileSelectors.EMAIL_SELECTOR).shouldHave(value(user.getEmail()));
    }
}