/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.pages;

import org.openqa.selenium.WebDriver;

/**
 * @author Pool Dolorier
 */
public abstract class BasePage {

	private WebDriver driver;

	public BasePage(WebDriver driver) {
		this.driver = driver;
	}

	public WebDriver getDriver() {
		return this.driver;
	}

	public static void get(WebDriver driver, String get) {
		String baseUrl = "http://localhost:" + System.getProperty("app.port");
		driver.get(baseUrl + get);
	}

}
