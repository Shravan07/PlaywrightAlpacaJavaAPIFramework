import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.APIRequestContext;
import org.testng.Assert;

import java.util.List;

public final class OrderVerifyTest {

    private OrderVerifyTest() {
    }

    public static void verifyOrderAppearsInOrders(APIRequestContext apiRequestContext, String clientOrderId) {
        APIResponse ordersResponse = null;
        try {
            ordersResponse = apiRequestContext.get("/v2/orders?status=all&limit=500");
            Assert.assertTrue(ordersResponse.ok(),
                    "Could not retrieve orders: HTTP " + ordersResponse.status() + " " + ordersResponse.text());

            List<String> clientOrderIds = JsonPath.read(ordersResponse.text(), "$[*].client_order_id");
            Assert.assertTrue(clientOrderIds.contains(clientOrderId),
                    "Submitted order with client_order_id " + clientOrderId + " was NOT found in the Orders list");
        } finally {
            if (ordersResponse != null) {
                ordersResponse.dispose();
            }
        }
    }
}
