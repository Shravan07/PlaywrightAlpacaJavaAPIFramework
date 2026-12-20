import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

public abstract class AlpacaApiTestBase {

    protected Playwright playwright;
    protected APIRequestContext apiRequestContext;

    @BeforeMethod
    public void createApiContext() throws IOException {
        Properties prop = new Properties();
        FileInputStream fis = new FileInputStream("src/test/resources/config.properties");
        prop.load(fis);

        String keyId = System.getProperty("ALPACA_API_KEY_ID")!=null ? System.getProperty("ALPACA_API_KEY_ID") : prop.getProperty("ALPACA_API_KEY_ID");
        String secretKey = System.getProperty("ALPACA_API_SECRET_KEY")!=null ? System.getProperty("ALPACA_API_SECRET_KEY") : prop.getProperty("ALPACA_API_SECRET_KEY");
        String baseUrl = System.getProperty("ALPACA_API_BASE_URL")!=null ? System.getProperty("ALPACA_API_BASE_URL") : prop.getProperty("ALPACA_API_BASE_URL");

        playwright = Playwright.create();
        try {
            APIRequest request = playwright.request();
            apiRequestContext = request.newContext(new APIRequest.NewContextOptions()
                    .setBaseURL(baseUrl)
                    .setExtraHTTPHeaders(Map.of(
                            "APCA-API-KEY-ID", keyId,
                            "APCA-API-SECRET-KEY", secretKey
                    )));
        } catch (RuntimeException e) {
            playwright.close();
            playwright = null;
            throw e;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void disposeApiContext() {
        if (apiRequestContext != null) {
            apiRequestContext.dispose();
            apiRequestContext = null;
        }
        if (playwright != null) {
            playwright.close();
            playwright = null;
        }
    }

}

    /* private Properties loadConfiguration() throws IOException {

        Properties prop = new Properties();
        FileInputStream fis = new FileInputStream("src/test/resources/config.properties");
        prop.load(fis);

        String keyId = System.getProperty("ALPACA_API_KEY_ID")!=null ? System.getProperty("ALPACA_API_KEY_ID") : prop.getProperty("ALPACA_API_KEY_ID");
        String secretKey = System.getProperty("ALPACA_API_SECRET_KEY")!=null ? System.getProperty("ALPACA_API_SECRET_KEY") : prop.getProperty("ALPACA_API_SECRET_KEY");
        String baseUrl = System.getProperty("ALPACA_API_BASE_URL")!=null ? System.getProperty("ALPACA_API_BASE_URL") : prop.getProperty("ALPACA_API_BASE_URL");

       Properties config = new Properties();
        try (InputStream input = AlpacaApiTestBase.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException(
                        "Could not find config.properties on the test classpath. Copy config.properties.example to config.properties.");
            }
            config.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties.", e);
        }
        return config; */


    /* private String requiredSetting(Properties config, String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = config.getProperty(name);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Set " + name + " in config.properties or as an environment variable.");
        }
        return value;
    }
}   */
