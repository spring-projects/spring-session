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
public class HomePage extends BasePage {

	@FindBy(css = "input[type='submit']")
	private WebElement button;

	public HomePage(WebDriver driver) {
		super(driver);
	}

	public static HomePage go(WebDriver driver) {
		get(driver, "/");
		return PageFactory.initElements(driver, HomePage.class);
	}

	public LoginPage unauthenticated() {
		return LoginPage.go(getDriver());
	}

	public void assertAt() {
		assertThat(getDriver().getTitle()).isEqualTo("Secured Content");
	}

	public LoginPage logout() {
		this.button.click();
		return LoginPage.go(getDriver());
	}

}
