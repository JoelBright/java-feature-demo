import http from "k6/http";
import { check } from "k6";

const baseUrl = __ENV.BASE_URL || "http://localhost:8080";

export const options = {
    scenarios: {
        flash_sale: {
            executor: "constant-arrival-rate",
            rate: 60,
            timeUnit: "1s",
            duration: "45s",
            preAllocatedVUs: 40,
            maxVUs: 120
        }
    },
    thresholds: {
        http_req_duration: ["p(95)<1500"],
        http_req_failed: ["rate<0.20"]
    }
};

function buildPayload() {
    return JSON.stringify({
        customerId: `flash-user-${__VU}-${__ITER}`,
        paymentMethod: "CARD",
        items: [
            { productId: "SKU-LAPTOP", quantity: 1 }
        ]
    });
}

export default function () {
    const response = http.post(`${baseUrl}/api/v1/orders`, buildPayload(), {
        headers: { "Content-Type": "application/json" }
    });

    check(response, {
        "flash sale gives valid status": (r) => [200, 409, 503].includes(r.status)
    });
}
