package tests;

import core.ConfigReader;
import core.DriverManager;
import core.TestUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.Properties;

public class LoginTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private Properties config; //

    // DataProvider: ambil data dari Excel
    @DataProvider(name = "loginCredentials")
    public Object[][] loginCredentials() {
        return TestUtils.getTestData("src/test/resources/data/LoginData.xlsx", "LoginData");
    }

    // Init driver + load config env + buka URL dari properties
    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)

    public void setUp(@Optional("chrome") String browser) {
// --- Day-30: dynamic env (default: staging) ---
        String env = System.getProperty("env", "staging");
        config = ConfigReader.loadProperties(env);

        DriverManager.initDriver(browser);
        driver = DriverManager.getDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        wait = new WebDriverWait(driver, Duration.ofSeconds(8));

        // URL dari properties (fallback ke resonance bila key berbeda)
        String url = config.getProperty("app.url",
                config.getProperty("test.url", "https://resonance.dibimbing.id"));
        driver.get(url);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    // Jalankan 1x per baris data
    @Test(dataProvider = "loginCredentials",
            description = "Data-driven login test (success vs failure) dengan dukungan environment properties")
    public void testLoginScenarios(String username, String password, String loginStatus) {

        // alau kolom Excel kosong, pakai kredensial dari properties
        String user = (username == null || username.isBlank())
                ? config.getProperty("app.username",
                config.getProperty("test.username", ""))
                : username;

        String pass = (password == null || password.isBlank())
                ? config.getProperty("app.password",
                config.getProperty("test.password", ""))
                : password;

        // isi kredensial
        driver.findElement(By.id("input-email-login")).clear();
        driver.findElement(By.id("input-email-login")).sendKeys(user);
        driver.findElement(By.id("input-password-login")).clear();
        driver.findElement(By.id("input-password-login")).sendKeys(pass);
        driver.findElement(By.id("btn-login")).click();

        // verifikasi hasil
        if ("success".equalsIgnoreCase(loginStatus)) {
            wait.until(ExpectedConditions.urlContains("https://resonance.dibimbing.id/"));
            Assert.assertTrue(
                    driver.getCurrentUrl().contains("https://resonance.dibimbing.id/"),
                    "Login sukses: user harus berada di halaman dashboard"
            );
        } else if ("failure".equalsIgnoreCase(loginStatus)) {
            WebElement error = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-status='error']"))
            );
            Assert.assertTrue(error.isDisplayed(),
                    "Login gagal: pesan error harus ditampilkan");
        } else {
            Assert.fail("Nilai expected tidak dikenali: " + loginStatus);
        }
    }
}
