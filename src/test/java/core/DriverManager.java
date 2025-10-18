package core;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;

public class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    public static void initDriver(String browser) {
        WebDriver webDriver = null;

        switch (browser == null ? "chrome" : browser.toLowerCase()) {
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                webDriver = new FirefoxDriver();
            }
            default -> {
                WebDriverManager.chromedriver().setup();
                // mode headless otomatis kalau jalan di CI
                if ("true".equals(System.getenv("GITHUB_ACTIONS"))) {
                    ChromeOptions opt = new ChromeOptions();
                    opt.addArguments("--headless=new", "--disable-gpu",
                            "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
                    webDriver = new ChromeDriver(opt);
                } else {
                    webDriver = new ChromeDriver();
                }
            }
        }
        DRIVER.set(webDriver);
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver d = DRIVER.get();
        if (d != null) {
            d.quit();
            DRIVER.remove();
        }
    }
}
