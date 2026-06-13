import http from "k6/http";
import { check, sleep } from "k6";

const baseUrl = __ENV.BASE_URL || "http://localhost:8080";

export const options = {
    scenarios: {
        flaky_payment: {
            executor: "per-vu-iterations",
            vus: 5,
            iterations: 3,
            exec: "flakyPaymentScenario"
        },
        failing_payment: {
            executor: "per-vu-iterations",
            vus: 2,
            iterations: 4,
            exec: "failingPaymentScenario",
            startTime: "5s"
        }
    }
};

function placeOrder(customerId) {
    return http.post(`${baseUrl}/api/v1/orders`, JSON.stringify({
        customerId,
        paymentMethod: "CARD",
        items: [
            { productId: "SKU-HEADPHONES", quantity: 1 }
        ]
    }), {
        headers: { "Content-Type": "application/json" }
    });
}

export function flakyPaymentScenario() {
    const response = placeOrder("flaky-pay-demo");
    check(response, {
        "flaky payment eventually succeeds or trips service protection": (r) => [200, 503].includes(r.status)
    });
    sleep(1);
}

export function failingPaymentScenario() {
    const response = placeOrder("fail-pay-demo");
    check(response, {
        "failing payment is rejected": (r) => r.status === 503
    });
    sleep(1);
}
