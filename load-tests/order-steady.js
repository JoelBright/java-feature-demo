import http from "k6/http";
import { check, sleep } from "k6";

const baseUrl = __ENV.BASE_URL || "http://localhost:8080";

export const options = {
    scenarios: {
        steady_orders: {
            executor: "ramping-vus",
            stages: [
                { duration: "30s", target: 20 },
                { duration: "1m", target: 20 },
                { duration: "30s", target: 0 }
            ]
        }
    },
    thresholds: {
        http_req_failed: ["rate<0.05"],
        http_req_duration: ["p(95)<1200", "avg<600"]
    }
};

function buildPayload() {
    return JSON.stringify({
        customerId: `steady-user-${__VU}-${__ITER}`,
        paymentMethod: "CARD",
        items: [
            { productId: "SKU-HEADPHONES", quantity: 1 },
            { productId: "SKU-DESK", quantity: 1 }
        ]
    });
}

export default function () {
    const response = http.post(`${baseUrl}/api/v1/orders`, buildPayload(), {
        headers: { "Content-Type": "application/json" }
    });

    check(response, {
        "steady order accepted": (r) => r.status === 200,
        "steady order has confirmed status": (r) => r.body.includes("CONFIRMED")
    });

    sleep(1);
}
