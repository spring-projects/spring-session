/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.pages;

import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Eddú Meléndez
 */
public class HomePage extends BasePage {

	public HomePage(WebDriver driver) {
		super(driver);
	}

	public static LoginPage go(WebDriver driver) {
		get(driver, "/");
		return PageFactory.initElements(driver, LoginPage.class);
	}

	public void assertAt() {
		assertThat(getDriver().getTitle()).isEqualTo("Spring Session Sample - Secured Content");
	}

	public void containCookie(String cookieName) {
		Set<Cookie> cookies = getDriver().manage().getCookies();
		assertThat(cookies).extracting("name").contains(cookieName);
	}

	public void doesNotContainCookie(String cookieName) {
		Set<Cookie> cookies = getDriver().manage().getCookies();
		assertThat(cookies).extracting("name").doesNotContain(cookieName);
	}

	public LoginPage logout() {
		WebElement logout = getDriver().findElement(By.cssSelector("input[type=\"submit\"]"));
		logout.click();
		return PageFactory.initElements(getDriver(), LoginPage.class);
	}

}
