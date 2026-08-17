const BASE_URL = "http://localhost:9090";

const orderForm = document.getElementById("orderForm");
const updateOrderForm = document.getElementById("updateOrderForm");
const orderItemForm = document.getElementById("orderItemForm");
const orderTableBody = document.getElementById("orderTableBody");

function getData(response) {
    return response.data !== undefined ? response.data : response;
}

function showMessage(message, success = true) {
    const element = document.getElementById("orderMessage");

    if (element) {
        element.textContent = message;
        element.style.color = success ? "green" : "red";
    }
}

function displayOrders(orders) {
    orderTableBody.innerHTML = "";

    if (!Array.isArray(orders)) {
        orders = [orders];
    }

    orders.forEach(order => {
        const customer = order.customer || {};
        const restaurant = order.restaurant || {};

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${order.id ?? ""}</td>
            <td>${customer.name ?? customer.id ?? ""}</td>
            <td>${restaurant.name ?? restaurant.id ?? ""}</td>
            <td>₹${order.totalAmount ?? 0}</td>
            <td><span class="status-badge ${String(order.status ?? "").toLowerCase().includes("cancel") ? "status-danger" : String(order.status ?? "").toLowerCase().includes("deliver") ? "status-success" : "status-warning"}">${order.status ?? ""}</span></td>
            <td>${order.orderDate ?? ""}</td>
            <td>
                <button class="danger-btn" onclick="cancelOrder(${order.id})">
                    Cancel
                </button>
            </td>
        `;

        orderTableBody.appendChild(row);
    });
}

orderForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const quantity = Number(document.getElementById("orderQuantity").value);

    if (quantity < 1) {
        showMessage("Quantity must be at least 1", false);
        return;
    }

    const order = {
        customer: {
            id: Number(document.getElementById("orderCustomerId").value)
        },
        restaurant: {
            id: Number(document.getElementById("orderRestaurantId").value)
        },
        orderItems: [
            {
                quantity: quantity,
                menuItem: {
                    id: Number(document.getElementById("orderMenuItemId").value)
                }
            }
        ],
        payment: {
            method: document.getElementById("orderPaymentMethod").value
        }
    };

    try {
        const response = await fetch(`${BASE_URL}/orders`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(order)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to place order");
        }

        showMessage(result.message || "Order placed successfully");
        orderForm.reset();
        loadOrders();
    } catch (error) {
        showMessage(error.message, false);
    }
});

async function loadOrders() {
    try {
        const response = await fetch(`${BASE_URL}/orders`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to load orders");
        }

        displayOrders(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
}

document.getElementById("loadOrdersBtn").addEventListener("click", loadOrders);

document.getElementById("searchOrderCustomerBtn").addEventListener("click", async function() {
    const customerId = document.getElementById("searchOrderCustomer").value;

    if (!customerId) {
        showMessage("Enter customer ID", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/orders/customer/${customerId}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "No orders found");
        }

        displayOrders(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchOrderStatusBtn").addEventListener("click", async function() {
    const status = document.getElementById("searchOrderStatus").value;

    if (!status) {
        showMessage("Select order status", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/orders/status/${status}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "No orders found");
        }

        displayOrders(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchOrderDateBtn").addEventListener("click", async function() {
    const date = document.getElementById("searchOrderDate").value;

    if (!date) {
        showMessage("Select order date", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/orders/date/${date}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "No orders found");
        }

        displayOrders(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchOrderRestaurantBtn").addEventListener("click", async function() {
    const restaurantId = document.getElementById("searchOrderRestaurant").value;

    if (!restaurantId) {
        showMessage("Enter restaurant ID", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/orders/restaurant/${restaurantId}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "No orders found");
        }

        displayOrders(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

updateOrderForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const id = document.getElementById("updateOrderId").value;
    const status = document.getElementById("updateOrderStatus").value;

    try {
        const response = await fetch(`${BASE_URL}/orders/${id}/status`, {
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
            throw new Error(result.message || "Failed to update order status");
        }

        showMessage(result.message || "Order status updated successfully");
        updateOrderForm.reset();
        loadOrders();
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("cancelOrderBtn").addEventListener("click", async function() {
    const id = document.getElementById("cancelOrderId").value;

    if (!id) {
        showMessage("Enter order ID", false);
        return;
    }

    await cancelOrder(id);
});

async function cancelOrder(id) {
    if (!confirm("Are you sure you want to cancel this order?")) {
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/orders/${id}/cancel`, {
            method: "PUT"
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Order cannot be cancelled");
        }

        showMessage(result.message || "Order cancelled successfully");
        loadOrders();
    } catch (error) {
        showMessage(error.message, false);
    }
}

orderItemForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const orderId = document.getElementById("orderItemOrderId").value;
    const menuItemId = document.getElementById("orderItemMenuId").value;
    const quantity = Number(document.getElementById("orderItemQuantity").value);

    if (quantity < 1) {
        showMessage("Quantity must be at least 1", false);
        return;
    }

    const orderItem = {
        quantity: quantity,
        menuItem: {
            id: Number(menuItemId)
        }
    };

    try {
        const response = await fetch(`${BASE_URL}/orders/${orderId}/items`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(orderItem)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Unable to add item");
        }

        showMessage(result.message || "Item added to order successfully");
        orderItemForm.reset();
        loadOrders();
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("viewOrderItemsBtn").addEventListener("click", async function() {
    const orderId = document.getElementById("viewOrderItemsId").value;

    if (!orderId) {
        showMessage("Enter order ID", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/orders/${orderId}/items`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "No order items found");
        }

        const items = getData(result);

        if (Array.isArray(items)) {
            alert(
                items.map(item =>
                    `Item ID: ${item.id}, Quantity: ${item.quantity}, Subtotal: ${item.subtotal}`
                ).join("\n")
            );
        } else {
            alert(JSON.stringify(items, null, 2));
        }
    } catch (error) {
        showMessage(error.message, false);
    }
});

loadOrders();