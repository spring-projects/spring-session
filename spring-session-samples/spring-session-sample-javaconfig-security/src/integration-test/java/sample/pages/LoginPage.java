/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Pool Dolorier
 */
public class LoginPage extends BasePage {

	@FindBy(name = "username")
	private WebElement username;

	@FindBy(name = "password")
	private WebElement password;

	@FindBy(tagName = "button")
	private WebElement button;

	public LoginPage(WebDriver driver) {
		super(driver);
	}

	public static LoginPage go(WebDriver driver) {
		get(driver, "/");
		return PageFactory.initElements(driver, LoginPage.class);
	}

	public void assertAt() {
		assertThat(getDriver().getTitle()).isEqualTo("Please sign in");
	}

	public HomePage login(String user, String password) {
		this.username.sendKeys(user);
		this.password.sendKeys(password);
		this.button.click();
		return HomePage.go(getDriver());
	}

}
