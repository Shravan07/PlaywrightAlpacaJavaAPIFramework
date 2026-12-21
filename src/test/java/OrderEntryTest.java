import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.UUID;

public class OrderEntryTest extends AlpacaApiTestBase {

    @Test
    public void orderEntry() {
        String clientOrderId = "pw-" + UUID.randomUUID();
        Map<String, Object> createOrderPayload = Map.of(
                "symbol", "MSFT",
                "qty", "19",
                "type", "limit",
                "limit_price", "333.00",
                "extended_hours", true,
                "time_in_force", "day",
                "side", "buy",
                "client_order_id", clientOrderId
        );

        APIResponse orderEntryResponse = null;
        try {
            orderEntryResponse = apiRequestContext.post("/v2/orders",
                    RequestOptions.create().setData(createOrderPayload));
            Assert.assertTrue(orderEntryResponse.ok(),
                    "Order submission failed: HTTP " + orderEntryResponse.status() + " " + orderEntryResponse.text());

            String body = orderEntryResponse.text();
            String orderId = JsonPath.read(body, "$.id");
            String returnedClientOrderId = JsonPath.read(body, "$.client_order_id");
            Assert.assertEquals(returnedClientOrderId, clientOrderId,
                    "Response should include the submitted client order ID");
            //OrderVerifyTest.verifyOrderAppearsInOrders(apiRequestContext, clientOrderId);
            OrderVerifyTest.verifyOrderAppearsInOrders(apiRequestContext, returnedClientOrderId);
            System.out.println("Paper order created with ID: " + orderId);
            System.out.println("Paper order created with client order ID: " + returnedClientOrderId);

        } finally {
            if (orderEntryResponse != null) {
                orderEntryResponse.dispose();
            }
        }
    }

}
