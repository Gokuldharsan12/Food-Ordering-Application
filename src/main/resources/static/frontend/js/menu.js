const BASE_URL = "http://localhost:9090";

const menuForm = document.getElementById("menuForm");
const updateMenuForm = document.getElementById("updateMenuForm");
const menuTableBody = document.getElementById("menuTableBody");

function getData(response) {
    return response.data !== undefined ? response.data : response;
}

function showMessage(message, success = true) {
    const element = document.getElementById("menuMessage");

    if (element) {
        element.textContent = message;
        element.style.color = success ? "green" : "red";
    }
}

function displayMenuItems(items) {
    menuTableBody.innerHTML = "";

    if (!Array.isArray(items)) {
        items = [items];
    }

    items.forEach(item => {
        const restaurant = item.restaurant || {};

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${item.id ?? ""}</td>
            <td>${item.name ?? ""}</td>
            <td>₹${item.price ?? 0}</td>
            <td><span class="availability-badge ${item.availability ? "available" : "unavailable"}">${item.availability ? "Available" : "Unavailable"}</span></td>
            <td>${restaurant.name ?? restaurant.id ?? ""}</td>
            <td>
                <button class="danger-btn" onclick="deleteMenuItem(${item.id})">
                    Delete
                </button>
            </td>
        `;

        menuTableBody.appendChild(row);
    });
}

menuForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const price = Number(document.getElementById("menuItemPrice").value);
    const availability = document.getElementById("menuItemAvailability").value;
    const restaurantId = Number(document.getElementById("menuRestaurantId").value);

    if (price < 0) {
        showMessage("Price cannot be negative", false);
        return;
    }

    if (availability !== "true") {
        showMessage("Menu item cannot be added if it is unavailable", false);
        return;
    }

    const menuItem = {
        name: document.getElementById("menuItemName").value,
        price: price,
        availability: true,
        restaurant: {
            id: restaurantId
        }
    };

    try {
        const response = await fetch(`${BASE_URL}/menu-items`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(menuItem)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to add menu item");
        }

        showMessage(result.message || "Menu item added successfully");
        menuForm.reset();
        loadMenuItems();
    } catch (error) {
        showMessage(error.message, false);
    }
});

async function loadMenuItems() {
    try {
        const response = await fetch(`${BASE_URL}/menu-items`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to load menu items");
        }

        displayMenuItems(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
}

document.getElementById("loadMenuBtn").addEventListener("click", loadMenuItems);

updateMenuForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const id = document.getElementById("updateMenuId").value;
    const price = Number(document.getElementById("updateMenuPrice").value);
    const availability = document.getElementById("updateMenuAvailability").value === "true";

    if (price < 0) {
        showMessage("Price cannot be negative", false);
        return;
    }

    const menuItem = {
        price: price,
        availability: availability
    };

    try {
        const response = await fetch(`${BASE_URL}/menu-items/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(menuItem)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to update menu item");
        }

        showMessage(result.message || "Menu item updated successfully");
        updateMenuForm.reset();
        loadMenuItems();
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchMenuNameBtn").addEventListener("click", async function() {
    const name = document.getElementById("searchMenuName").value.trim();

    if (!name) {
        showMessage("Enter menu item name", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/menu-items/name/${encodeURIComponent(name)}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Menu item not found");
        }

        displayMenuItems(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchMenuRestaurantBtn").addEventListener("click", async function() {
    const restaurantId = document.getElementById("searchMenuRestaurantId").value;

    if (!restaurantId) {
        showMessage("Enter restaurant ID", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/restaurants/${restaurantId}/menu-items`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "No menu items found");
        }

        displayMenuItems(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("sortMenuBtn").addEventListener("click", async function() {
    try {
        const response = await fetch(`${BASE_URL}/menu-items/sort/price`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to sort menu items");
        }

        displayMenuItems(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

async function deleteMenuItem(id) {
    if (!confirm("Are you sure you want to delete this menu item?")) {
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/menu-items/${id}`, {
            method: "DELETE"
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to delete menu item");
        }

        showMessage(result.message || "Menu item deleted successfully");
        loadMenuItems();
    } catch (error) {
        showMessage(error.message, false);
    }
}

loadMenuItems();