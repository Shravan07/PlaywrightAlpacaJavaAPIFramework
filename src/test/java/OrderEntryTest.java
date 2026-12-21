import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

public class OrderEntryTest extends AlpacaApiTestBase {

    @Test
    public void orderEntry() {
        String clientOrderId = "pw-" + UUID.randomUUID();
        Map<String, Object> createOrderPayload = Map.of(
                "symbol", "MSFT",
                "qty", "6",
                "type", "limit",
                "limit_price", "366.00",
                "extended_hours", true,
                "time_in_force", "day",
                "side", "buy",
                "client_order_id", clientOrderId
        );
        for (Map.Entry<String, Object> parameter : createOrderPayload.entrySet()) {
            Allure.parameter(parameter.getKey(), parameter.getValue());
        }
        addAttachment("Order request payload", "application/json",
                toJson(createOrderPayload), "json");

        APIResponse orderEntryResponse = null;
        try {
            orderEntryResponse = apiRequestContext.post("/v2/orders",
                    RequestOptions.create().setData(createOrderPayload));
            String body = orderEntryResponse.text();
            addAttachment("Order API response (HTTP " + orderEntryResponse.status() + ")",
                    "application/json", body, "json");
            Assert.assertTrue(orderEntryResponse.ok(),
                    "Order submission failed: HTTP " + orderEntryResponse.status() + " " + body);

            String orderId = JsonPath.read(body, "$.id");
            String returnedClientOrderId = JsonPath.read(body, "$.client_order_id");
            addAttachment("Order summary", "text/plain",
                    "client_order_id: " + returnedClientOrderId + System.lineSeparator()
                            + "order_id: " + orderId, "txt");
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

    private static String toJson(Map<String, Object> values) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            if (!first) {
                json.append(',');
            }
            json.append('"').append(escapeJson(entry.getKey())).append("\":");
            Object value = entry.getValue();
            if (value instanceof String) {
                json.append('"').append(escapeJson((String) value)).append('"');
            } else {
                json.append(value);
            }
            first = false;
        }
        return json.append('}').toString();
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static void addAttachment(String name, String contentType, String content, String extension) {
        Allure.getLifecycle().addAttachment(name, contentType,
                new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)),
                AttachmentOptions.withFileExtension(extension));
    }
}
