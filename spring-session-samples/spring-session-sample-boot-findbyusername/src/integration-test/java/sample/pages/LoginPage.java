/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.pages;

import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.DefaultElementLocatorFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Eddú Meléndez
 * @author Rob Winch
 */
public class LoginPage extends BasePage {

	public LoginPage(WebDriver driver) {
		super(driver);
	}

	public void assertAt() {
		assertThat(getDriver().getTitle()).isEqualTo("Spring Session Sample - Log In");
	}

	public Form form() {
		return new Form(getDriver());
	}

	public class Form {

		@FindBy(name = "username")
		private WebElement username;

		@FindBy(name = "password")
		private WebElement password;

		@FindBy(tagName = "button")
		private WebElement button;

		public Form(SearchContext context) {
			PageFactory.initElements(new DefaultElementLocatorFactory(context), this);
		}

		public <T> T login(Class<T> page) {
			this.username.sendKeys("user");
			this.password.sendKeys("password");
			this.button.click();
			return PageFactory.initElements(getDriver(), page);
		}

	}

}
