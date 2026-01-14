package com.yatra_automation;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String args[]) throws InterruptedException {

		ChromeOptions option = new ChromeOptions();
		option.addArguments("--start-maximized");
		option.addArguments("--disable-notifications");

		WebDriver driver = new ChromeDriver(option);
		WebDriverWait wd = new WebDriverWait(driver, Duration.ofSeconds(10));
		driver.get("https://www.yatra.com");

		By poupLocator = By.xpath("//div[contains(@class,\"style_popup\")][1]");
		try {
			WebElement LoginPOP_UP = wd.until(ExpectedConditions.visibilityOfElementLocated(poupLocator));

			WebElement CancelPop_Up = LoginPOP_UP.findElement(By.xpath("//img[@alt=\"cross\"]"));

			CancelPop_Up.click();

		} catch (Exception e) {
			System.out.println("Pop Up Is Not Shown:");
		}

		By DepartureDateLocator = By.xpath(" //div[@aria-label=\"Departure Date inputbox\" and @role=\"button\"]");
		WebElement DepartureDateButton = wd.until(ExpectedConditions.elementToBeClickable(DepartureDateLocator));
		DepartureDateButton.click();

		WebElement CurrentMonth = SelectCalenderMonthFromCalender(wd, 0);
		WebElement NextMonth = SelectCalenderMonthFromCalender(wd, 1);

		Thread.sleep(2000);

		String CurrentMonth_LowestPrice = getLowestPrice(CurrentMonth);
		String NextMonth_LowestPrice = getLowestPrice(NextMonth);
		System.out.println(CurrentMonth_LowestPrice);
		System.out.println(NextMonth_LowestPrice);

		compareTwoMonthsPrices(CurrentMonth_LowestPrice, NextMonth_LowestPrice);

	}

	public static String getLowestPrice(WebElement MonthWithLowestPrice) {
		By PriceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");
		List<WebElement> CurrentdatePrice = MonthWithLowestPrice.findElements(PriceLocator);

		int LowestPrice = Integer.MAX_VALUE;
		WebElement priceElement = null;
		for (WebElement price : CurrentdatePrice) {
			String prices = price.getText();
			prices = prices.replace("₹", "").replace(",", "").trim();

			if (prices.equals("") || prices.equals("--")) {
				continue;
			}

			int PriceInt = Integer.parseInt(prices);
			if (PriceInt < LowestPrice) {
				LowestPrice = PriceInt;
				priceElement = price;
			}
		}

		WebElement DateWithLowestPrice = priceElement.findElement(By.xpath(".//../.."));
		String result = DateWithLowestPrice.getAttribute("aria-label") + "---Price Is Rs" + LowestPrice;
		return result;
	}

	public static WebElement SelectCalenderMonthFromCalender(WebDriverWait wd, int index) {
		By CalenderMonthLocator = By.xpath("//div[@class=\"react-datepicker__month-container\"]");
		List<WebElement> calenderMonthsList = wd
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(CalenderMonthLocator));
		System.out.println(calenderMonthsList.size());

		WebElement MonthCalenderWebElement = calenderMonthsList.get(index);
		return MonthCalenderWebElement;
	}

	public static void compareTwoMonthsPrices(String currentMonthPrice, String nextMonthPrice) {
		int CurrentMonthRsIndex = currentMonthPrice.indexOf("Rs");
		int NextMonthRsIndex = nextMonthPrice.indexOf("Rs");

		String currentPrice = currentMonthPrice.substring(CurrentMonthRsIndex + 2);
		String nextPrice = nextMonthPrice.substring(NextMonthRsIndex + 2);

		int current = Integer.parseInt(currentPrice);
		int next = Integer.parseInt(nextPrice);

		if (current < next) {
			System.out.println("The Lowest Price Under Two Months Is" + current);
		} else if (current == next) {
			System.out.println("Both Month Have Same Lowest Price");
		} else {
			System.out.println("The Lowest Price Under Two Months Is" + next);
		}

	}
}
