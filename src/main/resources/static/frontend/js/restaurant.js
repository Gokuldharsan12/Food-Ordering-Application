const BASE_URL = "http://localhost:9090";

const restaurantForm = document.getElementById("restaurantForm");
const updateRestaurantForm = document.getElementById("updateRestaurantForm");
const restaurantTableBody = document.getElementById("restaurantTableBody");

function getData(response) {
    return response.data !== undefined ? response.data : response;
}

function showMessage(message, success = true) {
    const element = document.getElementById("restaurantMessage");

    if (element) {
        element.textContent = message;
        element.style.color = success ? "green" : "red";
    }
}

function displayRestaurants(restaurants) {
    restaurantTableBody.innerHTML = "";

    if (!Array.isArray(restaurants)) {
        restaurants = [restaurants];
    }

    restaurants.forEach(restaurant => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${restaurant.id ?? ""}</td>
            <td>${restaurant.name ?? ""}</td>
            <td>${restaurant.location ?? ""}</td>
            <td>${restaurant.rating ?? ""}</td>
            <td>${restaurant.venue ?? ""}</td>
            <td>
                <button class="danger-btn" onclick="deleteRestaurant(${restaurant.id})">
                    Delete
                </button>
            </td>
        `;

        restaurantTableBody.appendChild(row);
    });
}

restaurantForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const restaurant = {
        name: document.getElementById("restaurantName").value,
        location: document.getElementById("restaurantLocation").value,
        rating: Number(document.getElementById("restaurantRating").value),
        venue: document.getElementById("restaurantVenue").value
    };

    try {
        const response = await fetch(`${BASE_URL}/restaurants`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(restaurant)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to add restaurant");
        }

        showMessage(result.message || "Restaurant added successfully");
        restaurantForm.reset();
        loadRestaurants();
    } catch (error) {
        showMessage(error.message, false);
    }
});

async function loadRestaurants() {
    try {
        const response = await fetch(`${BASE_URL}/restaurants`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to load restaurants");
        }

        displayRestaurants(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
}

document.getElementById("loadRestaurantsBtn").addEventListener("click", loadRestaurants);

async function deleteRestaurant(id) {
    if (!confirm("Are you sure you want to delete this restaurant?")) {
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/restaurants/${id}`, {
            method: "DELETE"
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to delete restaurant");
        }

        showMessage(result.message || "Restaurant deleted successfully");
        loadRestaurants();
    } catch (error) {
        showMessage(error.message, false);
    }
}

updateRestaurantForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const id = document.getElementById("updateRestaurantId").value;

    const restaurant = {
        name: document.getElementById("updateRestaurantName").value,
        location: document.getElementById("updateRestaurantLocation").value,
        rating: Number(document.getElementById("updateRestaurantRating").value),
        venue: document.getElementById("updateRestaurantVenue").value
    };

    try {
        const response = await fetch(`${BASE_URL}/restaurants/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(restaurant)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Failed to update restaurant");
        }

        showMessage(result.message || "Restaurant updated successfully");
        updateRestaurantForm.reset();
        loadRestaurants();
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchRestaurantNameBtn").addEventListener("click", async function() {
    const name = document.getElementById("searchRestaurantName").value.trim();

    if (!name) {
        showMessage("Enter restaurant name", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/restaurants/name/${encodeURIComponent(name)}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Restaurant not found");
        }

        displayRestaurants(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchRestaurantLocationBtn").addEventListener("click", async function() {
    const location = document.getElementById("searchRestaurantLocation").value.trim();

    if (!location) {
        showMessage("Enter location", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/restaurants/location/${encodeURIComponent(location)}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "No restaurants found");
        }

        displayRestaurants(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

document.getElementById("searchRestaurantRatingBtn").addEventListener("click", async function() {
    const rating = document.getElementById("searchRestaurantRating").value;

    if (rating === "") {
        showMessage("Enter rating", false);
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/restaurants/rating/${rating}`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "No restaurants found");
        }

        displayRestaurants(getData(result));
    } catch (error) {
        showMessage(error.message, false);
    }
});

loadRestaurants();