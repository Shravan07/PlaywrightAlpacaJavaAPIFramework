import com.microsoft.playwright.APIResponse;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends AlpacaApiTestBase {

    @Test
    public void verifyApiAuthentication() {
        APIResponse accountResponse = null;
        try {
            accountResponse = apiRequestContext.get("/v2/account");
            Assert.assertEquals(accountResponse.status(), 200,
                    "Account request should succeed; response: " + accountResponse.text());
        } finally {
            if (accountResponse != null) {
                accountResponse.dispose();
            }
        }
    }
}
