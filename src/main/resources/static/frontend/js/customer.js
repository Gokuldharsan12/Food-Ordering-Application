const BASE_URL = "http://localhost:9090";

const customerForm = document.getElementById("customerForm");
const updateCustomerForm = document.getElementById("updateCustomerForm");
const loadCustomersBtn = document.getElementById("loadCustomersBtn");
const customerTableBody = document.getElementById("customerTableBody");

function getData(response) {
    return response.data !== undefined ? response.data : response;
}

function showMessage(message, success = true) {
    const element = document.getElementById("customerMessage");

    if (element) {
        element.textContent = message;
        element.style.color = success ? "green" : "red";
    }
}

function displayCustomers(customers) {
    customerTableBody.innerHTML = "";

    if (!Array.isArray(customers)) {
        customers = [customers];
    }

    customers.forEach(customer => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${customer.id ?? ""}</td>
            <td>${customer.name ?? ""}</td>
            <td>${customer.email ?? ""}</td>
            <td>${customer.contact ?? ""}</td>
            <td>${customer.address ?? ""}</td>
            <td>
                <button class="danger-btn" onclick="deleteCustomer(${customer.id})">
                    Delete
                </button>
            </td>
        `;

        customerTableBody.appendChild(row);
    });
}

customerForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const customer = {
        name: document.getElementById("customerName").value,
        email: document.getElementById("customerEmail").value,
        contact: document.getElementById("customerContact").value,
        address: document.getElementById("customerAddress").value
    };

    if (!/^[0-9]{10}$/.test(customer.contact)) {
        showMessage("Contact number must contain exactly 10 digits", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/customers`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(customer)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to create customer");
        }

        showMessage(result.message || "Customer created successfully");
        customerForm.reset();
        loadCustomers();
    } catch (error) {
        showMessage(error.message, false);
    }
});

async function loadCustomers() {
    try {
        const response = await fetch(`${BASE_URL}/customers`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to load customers");
        }

        displayCustomers(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
}

loadCustomersBtn.addEventListener("click", loadCustomers);

async function deleteCustomer(id) {
    if (!confirm("Are you sure you want to delete this customer?")) {
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/customers/${id}`, {
            method: "DELETE"
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Customer cannot be deleted");
        }

        showMessage(result.message || "Customer deleted successfully");
        loadCustomers();
    } catch (error) {
        showMessage(error.message, false);
    }
}

updateCustomerForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const id = document.getElementById("updateCustomerId").value;

    const customer = {
        name: document.getElementById("updateCustomerName").value,
        email: document.getElementById("updateCustomerEmail").value,
        contact: document.getElementById("updateCustomerContact").value,
        address: document.getElementById("updateCustomerAddress").value
    };

    if (customer.contact && !/^[0-9]{10}$/.test(customer.contact)) {
        showMessage("Contact number must contain exactly 10 digits", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/customers/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(customer)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to update customer");
        }

        showMessage(result.message || "Customer updated successfully");
        updateCustomerForm.reset();
        loadCustomers();
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchCustomerNameBtn").addEventListener("click", async function() {
    const name = document.getElementById("searchCustomerName").value.trim();

    if (!name) {
        showMessage("Enter customer name", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/customers/name/${encodeURIComponent(name)}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Customer not found");
        }

        displayCustomers(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchCustomerEmailBtn").addEventListener("click", async function() {
    const email = document.getElementById("searchCustomerEmail").value.trim();

    if (!email) {
        showMessage("Enter customer email", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/customers/email/${encodeURIComponent(email)}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Customer not found");
        }

        displayCustomers(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchCustomerContactBtn").addEventListener("click", async function() {
    const contact = document.getElementById("searchCustomerContact").value.trim();

    if (!/^[0-9]{10}$/.test(contact)) {
        showMessage("Enter a valid 10 digit contact number", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/customers/contact/${contact}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Customer not found");
        }

        displayCustomers(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

loadCustomers();