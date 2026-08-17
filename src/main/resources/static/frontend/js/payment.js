const BASE_URL = "http://localhost:9090";

const updatePaymentForm = document.getElementById("updatePaymentForm");
const paymentTableBody = document.getElementById("paymentTableBody");

function getData(response) {
    return response.data !== undefined ? response.data : response;
}

function displayPayments(payments) {
    paymentTableBody.innerHTML = "";

    if (!Array.isArray(payments)) {
        payments = [payments];
    }

    payments.forEach(payment => {
        const order = payment.order || {};

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${payment.id ?? ""}</td>
            <td>${order.id ?? payment.orderId ?? ""}</td>
            <td>₹${payment.amount ?? 0}</td>
            <td>${payment.method ?? ""}</td>
            <td><span class="status-badge ${payment.status === "SUCCESS" ? "status-success" : payment.status === "FAILED" ? "status-danger" : "status-warning"}">${payment.status ?? ""}</span></td>
            <td>${payment.paymentDate ?? ""}</td>
        `;

        paymentTableBody.appendChild(row);
    });
}

async function searchPayment(url) {
    try {
        const response = await fetch(url);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Payment not found");
        }

        displayPayments(getData(result));
    } catch (error) {
        alert(error.message);
    }
}

document.getElementById("searchPaymentIdBtn").addEventListener("click", function() {
    const id = document.getElementById("searchPaymentId").value;

    if (!id) {
        alert("Enter payment ID");
        return;
    }

    searchPayment(`${BASE_URL}/payments/${id}`);
});

document.getElementById("searchPaymentOrderBtn").addEventListener("click", function() {
    const orderId = document.getElementById("searchPaymentOrder").value;

    if (!orderId) {
        alert("Enter order ID");
        return;
    }

    searchPayment(`${BASE_URL}/payments/order/${orderId}`);
});

document.getElementById("searchPaymentStatusBtn").addEventListener("click", function() {
    const status = document.getElementById("searchPaymentStatus").value;

    if (!status) {
        alert("Select payment status");
        return;
    }

    searchPayment(`${BASE_URL}/payments/status/${status}`);
});

document.getElementById("searchPaymentMethodBtn").addEventListener("click", function() {
    const method = document.getElementById("searchPaymentMethod").value;

    if (!method) {
        alert("Select payment method");
        return;
    }

    searchPayment(`${BASE_URL}/payments/method/${method}`);
});

updatePaymentForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const id = document.getElementById("updatePaymentId").value;
    const status = document.getElementById("updatePaymentStatus").value;

    try {
        const response = await fetch(`${BASE_URL}/payments/${id}/status`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                status: status
            })
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to update payment status");
        }

        alert(result.message || "Payment status updated successfully");

        updatePaymentForm.reset();

        loadPayments();
    } catch (error) {
        alert(error.message);
    }
});

async function loadPayments() {
    try {
        const response = await fetch(`${BASE_URL}/payments`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to load payments");
        }

        displayPayments(getData(result));
    } catch (error) {
        alert(error.message);
    }
}

document.getElementById("loadPaymentsBtn").addEventListener("click", loadPayments);

loadPayments();