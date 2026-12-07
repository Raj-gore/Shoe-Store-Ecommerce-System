
// Shoe Store Frontend JavaScript
// API data is added using DOM methods and textContent.

// -------------------- HTML ELEMENT SELECTORS --------------------

const cartCount = document.querySelector("#cart-count");
const cartItemsContainer = document.querySelector("#cart-items");
const cartTotal = document.querySelector("#cart-total");
const clearCartButton = document.querySelector("#clear-cart");
const productContainer = document.querySelector("#product-container");
const searchInput = document.querySelector("#search-input");
const searchButton = document.querySelector("#search-button");
const resetSearchButton = document.querySelector("#reset-search");
const placeOrderButton = document.querySelector("#place-order");

const customerNameInput = document.querySelector("#customer-name");
const customerEmailInput = document.querySelector("#customer-email");

const registerNameInput = document.querySelector("#register-name");
const registerEmailInput = document.querySelector("#register-email");
const registerPasswordInput = document.querySelector("#register-password");
const registerButton = document.querySelector("#register-button");

const loginEmailInput = document.querySelector("#login-email");
const loginPasswordInput = document.querySelector("#login-password");
const loginButton = document.querySelector("#login-button");

const userSection = document.querySelector("#user-section");
const userInfo = document.querySelector("#user-info");
const logoutButton = document.querySelector("#logout-button");
const authMessage = document.querySelector("#auth-message");

const registerSection = document.querySelector("#register-section");
const loginSection = document.querySelector("#login-section");

const myOrdersButton = document.querySelector("#my-orders-button");
const myOrdersSection = document.querySelector("#my-orders-section");
const myOrdersContainer = document.querySelector("#my-orders-container");

// Admin Dashboard Elements
const adminDashboardButton = document.querySelector("#admin-dashboard-button");
const adminDashboard = document.querySelector("#admin-dashboard");

const showAddProductButton = document.querySelector("#show-add-product");
const showManageProductsButton = document.querySelector("#show-manage-products");

const addProductSection = document.querySelector("#add-product-section");
const manageProductsSection = document.querySelector("#manage-products-section");

const adminMessage = document.querySelector("#admin-message");
const adminProductContainer = document.querySelector("#admin-product-container");

// Add Product Elements
const addProductForm = document.querySelector("#add-product-form");
const addVariantButton = document.querySelector("#add-variant-button");
const variantFields = document.querySelector("#variant-fields");
const addProductMessage = document.querySelector("#add-product-message");

let allProducts = [];
let cartItems = [];

// -------------------- API HELPERS --------------------

async function readApiResponse(response) {
    const responseText = await response.text();

    if (!responseText) {
        return {};
    }

    try {
        return JSON.parse(responseText);
    } catch (error) {
        return { message: responseText };
    }
}

function getAuthToken() {
    return localStorage.getItem("jwtToken");
}

function getCurrentUser() {
    try {
        return JSON.parse(localStorage.getItem("currentUser")) || null;
    } catch (error) {
        return null;
    }
}

// -------------------- AUTHENTICATION HELPERS --------------------

function isCustomerLoggedIn() {
    const token = getAuthToken();
    const user = getCurrentUser();

    if (!token || !user || !user.role) {
        return false;
    }

    const role = String(user.role).toUpperCase();

    return role === "CUSTOMER" || role === "ROLE_CUSTOMER";
}

function isAdminLoggedIn() {
    const token = getAuthToken();
    const user = getCurrentUser();

    if (!token || !user || !user.role) {
        return false;
    }

    const role = String(user.role).toUpperCase();

    return role === "ADMIN" || role === "ROLE_ADMIN";
}

function updateAuthUI() {
    const token = getAuthToken();
    const user = getCurrentUser();

    if (token && user && user.name && user.role) {

        registerSection.hidden = true;
        loginSection.hidden = true;
        userSection.hidden = false;

        userInfo.textContent =
            "Welcome, " + user.name + " (" + user.role + ")";

        adminDashboardButton.hidden = !isAdminLoggedIn();

        if (!isAdminLoggedIn()) {
            adminDashboard.hidden = true;
        }

    } else {

        userSection.hidden = true;
        registerSection.hidden = false;
        loginSection.hidden = false;

        userInfo.textContent = "";
        adminDashboardButton.hidden = true;
        adminDashboard.hidden = true;
        myOrdersSection.hidden = true;
    }
}

function clearAuthSession() {
    localStorage.removeItem("jwtToken");
    localStorage.removeItem("currentUser");

    updateAuthUI();
}

// -------------------- CART STORAGE --------------------

function getCartStorageKey() {
    const user = getCurrentUser();

    if (user && user.email) {
        return "cartItems_" + encodeURIComponent(
            user.email.trim().toLowerCase()
        );
    }

    return "guestCartItems";
}

function loadSavedCart() {
    try {
        const savedCart = JSON.parse(
            localStorage.getItem(getCartStorageKey())
        ) || [];

        if (!Array.isArray(savedCart)) {
            return [];
        }

        return savedCart.filter(function(item) {
            return item &&
                Number(item.productId) > 0 &&
                Number(item.variantId) > 0 &&
                Number(item.quantity) > 0 &&
                Number.isFinite(Number(item.price));
        }).map(function(item) {
            return {
                productId: Number(item.productId),
                variantId: Number(item.variantId),
                size: Number(item.size) || 0,
                name: String(item.name || "Shoe"),
                price: Number(item.price),
                quantity: Number(item.quantity)
            };
        });

    } catch (error) {
        console.warn("Saved cart could not be read:", error);
        return [];
    }
}

function saveCart() {
    localStorage.setItem(
        getCartStorageKey(),
        JSON.stringify(cartItems)
    );
}

function switchCartForCurrentUser() {
    cartItems = loadSavedCart();
    displayCart();
}

// -------------------- PRICE HELPERS --------------------

function formatRupees(value) {
    const amount = Number(value);

    if (!Number.isFinite(amount)) {
        return "0.00";
    }

    return new Intl.NumberFormat("en-IN", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }).format(amount);
}

function toPaise(value) {
    const amount = Number(value);

    return Number.isFinite(amount)
        ? Math.round(amount * 100)
        : 0;
}

function showProductMessage(message) {
    productContainer.replaceChildren();

    const paragraph = document.createElement("p");
    paragraph.textContent = message;

    productContainer.appendChild(paragraph);
}

// -------------------- PRODUCT MANAGEMENT --------------------

async function loadProducts() {
    try {
        const response = await fetch("/products");

        if (!response.ok) {
            throw new Error(
                "Failed to fetch products. HTTP " + response.status
            );
        }

        const products = await response.json();

        allProducts = Array.isArray(products) ? products : [];

        await displayProducts(allProducts);

    } catch (error) {
        console.error("Error loading products:", error);

        showProductMessage(
            "Unable to load products. Please try again later."
        );
    }
}

function createProductImage(product) {
    const image = document.createElement("img");

    image.alt = String(product.name || "Shoe");

    image.addEventListener("error", function() {
        image.style.display = "none";
    });

    if (product.imageUrl) {
        try {
            const imageUrl = new URL(
                String(product.imageUrl),
                window.location.origin
            );

            if (
                imageUrl.protocol === "http:" ||
                imageUrl.protocol === "https:"
            ) {
                image.src = imageUrl.href;
            }
        } catch (error) {
            console.warn("Invalid product image URL:", error);
        }
    }

    return image;
}

async function displayProducts(products) {
    productContainer.replaceChildren();

    if (!Array.isArray(products) || products.length === 0) {
        showProductMessage("No products found.");
        return;
    }

    for (const product of products) {

        const productCard = document.createElement("div");
        productCard.className = "product-card";

        const image = createProductImage(product);

        const heading = document.createElement("h3");
        heading.textContent = String(
            product.name || "Unnamed product"
        );

        const brand = document.createElement("p");
        brand.textContent =
            "Brand: " + String(product.brand || "Not specified");

        const price = document.createElement("p");
        price.textContent =
            "Price: ₹" + formatRupees(product.price);

        const sizeLabel = document.createElement("label");
        sizeLabel.textContent = "Select Size:";

        const sizeSelect = document.createElement("select");
        sizeSelect.className = "size-select";

        const loadingOption = document.createElement("option");
        loadingOption.value = "";
        loadingOption.textContent = "Loading sizes...";

        sizeSelect.appendChild(loadingOption);

        const addButton = document.createElement("button");
        addButton.type = "button";
        addButton.textContent = "Add to Cart";

        addButton.dataset.id = String(product.id);
        addButton.dataset.product = String(product.name || "Shoe");
        addButton.dataset.price = String(product.price);

        addButton.disabled = true;

        productCard.append(
            image,
            heading,
            brand,
            price,
            sizeLabel,
            sizeSelect,
            addButton
        );

        productContainer.appendChild(productCard);

        try {
            const response = await fetch(
                "/products/" +
                encodeURIComponent(product.id) +
                "/variants"
            );

            if (!response.ok) {
                throw new Error(
                    "Unable to load sizes. HTTP " + response.status
                );
            }

            const variants = await response.json();

            const availableVariants = Array.isArray(variants)
                ? variants.filter(function(variant) {
                    return Number(variant.stockQuantity) > 0;
                })
                : [];

            sizeSelect.replaceChildren();

            const chooseOption = document.createElement("option");
            chooseOption.value = "";
            chooseOption.textContent = "Choose size";

            sizeSelect.appendChild(chooseOption);

            availableVariants.forEach(function(variant) {
                const option = document.createElement("option");

                option.value = String(variant.id);
                option.dataset.stock = String(variant.stockQuantity);
                option.dataset.size = String(variant.size);

                option.textContent =
                    "Size " + variant.size +
                    " (" + variant.stockQuantity + " available)";

                sizeSelect.appendChild(option);
            });

            if (availableVariants.length === 0) {
                sizeSelect.replaceChildren();

                const outOfStockOption =
                    document.createElement("option");

                outOfStockOption.value = "";
                outOfStockOption.textContent = "Out of stock";

                sizeSelect.appendChild(outOfStockOption);

                addButton.disabled = true;
            } else {
                addButton.disabled = false;
            }

        } catch (error) {
            console.error("Error loading shoe sizes:", error);

            sizeSelect.replaceChildren();

            const unavailableOption =
                document.createElement("option");

            unavailableOption.value = "";
            unavailableOption.textContent = "Sizes unavailable";

            sizeSelect.appendChild(unavailableOption);

            addButton.disabled = true;
        }
    }

    attachCartEvents();
}

// -------------------- PRODUCT SEARCH --------------------

function searchProducts() {
    const searchText = searchInput.value.trim().toLowerCase();

    const filteredProducts = allProducts.filter(function(product) {
        const productName =
            String(product.name || "").toLowerCase();

        const productBrand =
            String(product.brand || "").toLowerCase();

        return productName.includes(searchText) ||
            productBrand.includes(searchText);
    });

    displayProducts(filteredProducts);
}

searchButton.addEventListener("click", searchProducts);

searchInput.addEventListener("keydown", function(event) {
    if (event.key === "Enter") {
        searchProducts();
    }
});

resetSearchButton.addEventListener("click", function() {
    searchInput.value = "";
    displayProducts(allProducts);
});

// -------------------- CART MANAGEMENT --------------------

clearCartButton.addEventListener("click", function() {
    cartItems = [];
    displayCart();
});

function displayCart() {
    saveCart();

    cartItemsContainer.replaceChildren();

    if (cartItems.length === 0) {
        const emptyMessage = document.createElement("p");

        emptyMessage.textContent = "Your cart is empty 🛒";

        cartItemsContainer.appendChild(emptyMessage);

        cartCount.textContent = "0";

        cartTotal.textContent =
            "Total Items: 0 | Total Price: ₹0.00";

        return;
    }

    cartItems.forEach(function(item) {
        const cartItem = document.createElement("p");

        const subtotalPaise =
            toPaise(item.price) * item.quantity;

        cartItem.textContent =
            String(item.name) +
            " - Size: " + item.size +
            " - Quantity: " + item.quantity +
            " - Subtotal: ₹" +
            formatRupees(subtotalPaise / 100) + " ";

        const removeButton = document.createElement("button");

        removeButton.type = "button";
        removeButton.textContent = "Remove";

        removeButton.addEventListener("click", function() {
            const itemIndex = cartItems.findIndex(function(cartItem) {
                return cartItem.productId === item.productId &&
                    cartItem.variantId === item.variantId;
            });

            if (itemIndex !== -1) {
                cartItems[itemIndex].quantity--;

                if (cartItems[itemIndex].quantity <= 0) {
                    cartItems.splice(itemIndex, 1);
                }
            }

            displayCart();
        });

        cartItem.appendChild(removeButton);
        cartItemsContainer.appendChild(cartItem);
    });

    let totalQuantity = 0;
    let totalPricePaise = 0;

    cartItems.forEach(function(item) {
        totalQuantity += item.quantity;

        totalPricePaise +=
            toPaise(item.price) * item.quantity;
    });

    cartCount.textContent = String(totalQuantity);

    cartTotal.textContent =
        "Total Items: " + totalQuantity +
        " | Total Price: ₹" +
        formatRupees(totalPricePaise / 100);
}

function attachCartEvents() {
    const buttons =
        productContainer.querySelectorAll("button[data-product]");

    buttons.forEach(function(button) {
        button.addEventListener("click", function() {
            const productCard = button.closest(".product-card");

            const sizeSelect =
                productCard.querySelector(".size-select");

            const variantId = Number(sizeSelect.value);

            if (!variantId) {
                alert("Please select a shoe size first.");
                return;
            }

            const selectedOption =
                sizeSelect.options[sizeSelect.selectedIndex];

            const shoeSize = Number(selectedOption.dataset.size);
            const availableStock =
                Number(selectedOption.dataset.stock);

            const shoeName = button.dataset.product;
            const shoePrice = Number(button.dataset.price);
            const shoeId = Number(button.dataset.id);

            if (
                !Number.isFinite(shoePrice) ||
                shoePrice < 0 ||
                !Number.isFinite(shoeId) ||
                shoeId <= 0 ||
                !Number.isFinite(availableStock) ||
                availableStock <= 0
            ) {
                alert(
                    "This product cannot be added to the cart right now."
                );
                return;
            }

            const existingItem = cartItems.find(function(item) {
                return item.productId === shoeId &&
                    item.variantId === variantId;
            });

            const currentQuantity = existingItem
                ? existingItem.quantity
                : 0;

            if (currentQuantity >= availableStock) {
                alert(
                    "Only " + availableStock +
                    " pairs available for Size " + shoeSize
                );
                return;
            }

            if (existingItem) {
                existingItem.quantity++;
            } else {
                cartItems.push({
                    productId: shoeId,
                    variantId: variantId,
                    size: shoeSize,
                    name: shoeName,
                    price: shoePrice,
                    quantity: 1
                });
            }

            displayCart();
        });
    });
}

// -------------------- ADMIN DASHBOARD --------------------

if (adminDashboardButton) {
    adminDashboardButton.addEventListener("click", function() {

        if (!isAdminLoggedIn()) {
            alert("Only Admin can access the dashboard.");
            return;
        }

        adminDashboard.hidden = !adminDashboard.hidden;

        if (!adminDashboard.hidden) {
            myOrdersSection.hidden = true;
            addProductSection.hidden = true;
            manageProductsSection.hidden = true;
        }
    });
}

// Show Add Product section.
if (showAddProductButton) {
    showAddProductButton.addEventListener("click", function() {

        if (!isAdminLoggedIn()) {
            alert("Admin access required.");
            return;
        }

        addProductSection.hidden = false;
        manageProductsSection.hidden = true;

        adminMessage.textContent = "";
    });
}

// Show Manage Products section.
if (showManageProductsButton) {
    showManageProductsButton.addEventListener("click", function() {

        if (!isAdminLoggedIn()) {
            alert("Admin access required.");
            return;
        }

        addProductSection.hidden = true;
        manageProductsSection.hidden = false;

        loadAdminProducts();
    });
}

// Load products with Delete buttons in Admin Dashboard.
async function loadAdminProducts() {

    if (!isAdminLoggedIn()) {
        adminMessage.textContent = "Admin access required.";
        return;
    }

    adminProductContainer.textContent = "Loading products...";
    adminMessage.textContent = "";

    try {
        const response = await fetch("/products");

        if (!response.ok) {
            throw new Error(
                "Unable to load products. HTTP " + response.status
            );
        }

        const products = await response.json();

        adminProductContainer.replaceChildren();

        if (!Array.isArray(products) || products.length === 0) {
            adminProductContainer.textContent = "No products available.";
            return;
        }

        products.forEach(function(product) {

            const productCard = document.createElement("div");
            productCard.className = "order-card";

            const heading = document.createElement("h3");
            heading.textContent =
                String(product.name || "Unnamed product");

            const id = document.createElement("p");
            id.textContent = "Product ID: " + product.id;

            const brand = document.createElement("p");
            brand.textContent =
                "Brand: " + String(product.brand || "Not specified");

            const price = document.createElement("p");
            price.textContent =
                "Price: ₹" + formatRupees(product.price);

            const deleteButton = document.createElement("button");
            deleteButton.type = "button";
            deleteButton.textContent = "Delete Product";

            deleteButton.addEventListener("click", async function() {

                if (!isAdminLoggedIn()) {
                    adminMessage.textContent =
                        "Admin access required.";
                    return;
                }

                const confirmed = window.confirm(
                    'Are you sure you want to delete "' +
                    String(product.name || "this product") + '"?'
                );

                if (!confirmed) {
                    return;
                }

                deleteButton.disabled = true;
                deleteButton.textContent = "Deleting...";

                try {
                    const deleteResponse = await fetch(
                        "/products/" + encodeURIComponent(product.id),
                        {
                            method: "DELETE",
                            headers: {
                                "Authorization": "Bearer " + getAuthToken()
                            }
                        }
                    );

                    const result = await readApiResponse(deleteResponse);

                    if (!deleteResponse.ok) {
                        throw new Error(
                            result.message ||
                            "Unable to delete product. HTTP " +
                            deleteResponse.status
                        );
                    }

                    adminMessage.textContent =
                        "Product deleted successfully!";

                    await loadAdminProducts();
                    await loadProducts();

                } catch (error) {
                    console.error("Delete product error:", error);

                    adminMessage.textContent =
                        "Delete failed: " + error.message;

                    deleteButton.disabled = false;
                    deleteButton.textContent = "Delete Product";
                }
            });

            productCard.append(
                heading,
                id,
                brand,
                price,
                deleteButton
            );

            adminProductContainer.appendChild(productCard);
        });

    } catch (error) {
        console.error("Admin product loading error:", error);
        adminProductContainer.textContent = error.message;
    }
}

// -------------------- MY ORDERS --------------------

async function loadMyOrders() {
    const token = getAuthToken();

    if (!token || !isCustomerLoggedIn()) {
        alert("Please login with a customer account to view your orders.");
        return;
    }

    myOrdersContainer.textContent = "Loading your orders...";
    myOrdersSection.hidden = false;

    adminDashboard.hidden = true;

    try {
        const response = await fetch("/orders/my-orders", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        const result = await readApiResponse(response);

        if (!response.ok) {
            throw new Error(
                result.message ||
                "Unable to load orders. HTTP " + response.status
            );
        }

        myOrdersContainer.replaceChildren();

        if (!Array.isArray(result) || result.length === 0) {
            myOrdersContainer.textContent =
                "You have not placed any orders yet.";
            return;
        }

        result.forEach(function(order) {
            const orderCard = document.createElement("div");
            orderCard.className = "order-card";

            const heading = document.createElement("h3");
            heading.textContent = "Order #" + order.id;

            const status = document.createElement("p");
            status.textContent =
                "Status: " + (order.orderStatus || "Not available");

            const total = document.createElement("p");
            total.textContent =
                "Total: ₹" + formatRupees(order.totalAmount);

            orderCard.append(heading, status, total);
            myOrdersContainer.appendChild(orderCard);
        });

    } catch (error) {
        console.error("My Orders error:", error);
        myOrdersContainer.textContent = error.message;
    }
}

myOrdersButton.addEventListener("click", loadMyOrders);

// -------------------- ORDER MANAGEMENT --------------------

placeOrderButton.addEventListener("click", async function() {

    if (cartItems.length === 0) {
        alert("Your cart is empty.");
        return;
    }

    const token = getAuthToken();
    const currentUser = getCurrentUser();

    if (!token || !currentUser) {
        alert("Please login before placing an order.");
        return;
    }

    if (!isCustomerLoggedIn()) {
        alert("Only customer accounts can place orders.");
        return;
    }

    const orderData = {
        items: cartItems.map(function(item) {
            return {
                productId: item.productId,
                variantId: item.variantId,
                quantity: item.quantity
            };
        })
    };

    placeOrderButton.disabled = true;

    try {
        const response = await fetch("/orders", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify(orderData)
        });

        const result = await readApiResponse(response);

        if (!response.ok) {
            if (response.status === 401) {
                clearAuthSession();
                switchCartForCurrentUser();

                authMessage.textContent =
                    "Your session has expired. Please login again.";
            }

            throw new Error(
                result.message ||
                "Order failed. HTTP " + response.status
            );
        }

        cartItems = [];
        displayCart();

        customerNameInput.value = "";
        customerEmailInput.value = "";

        alert("Order placed successfully!");

        await loadProducts();

    } catch (error) {
        console.error("Order failed:", error);
        alert("Order failed: " + error.message);

    } finally {
        placeOrderButton.disabled = false;
    }
});

// -------------------- CUSTOMER REGISTRATION --------------------

registerButton.addEventListener("click", async function() {

    const name = registerNameInput.value.trim();
    const email = registerEmailInput.value.trim();
    const password = registerPasswordInput.value;

    if (!name || !email || !password) {
        authMessage.textContent =
            "Please fill all registration fields.";
        return;
    }

    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!emailPattern.test(email)) {
        authMessage.textContent =
            "Please enter a valid email address.";
        return;
    }

    registerButton.disabled = true;
    authMessage.textContent = "Registering...";

    try {
        const response = await fetch("/auth/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                name: name,
                email: email,
                password: password
            })
        });

        const result = await readApiResponse(response);

        if (!response.ok) {
            throw new Error(
                result.message ||
                "Registration failed. HTTP " + response.status
            );
        }

        authMessage.textContent =
            "Registration successful! Please login.";

        registerNameInput.value = "";
        registerEmailInput.value = "";
        registerPasswordInput.value = "";

        loginEmailInput.value = email;

    } catch (error) {
        console.error("Registration error:", error);
        authMessage.textContent = error.message;

    } finally {
        registerButton.disabled = false;
    }
});

// -------------------- CUSTOMER LOGIN --------------------

loginButton.addEventListener("click", async function() {

    const email = loginEmailInput.value.trim();
    const password = loginPasswordInput.value;

    if (!email || !password) {
        authMessage.textContent =
            "Please enter email and password.";
        return;
    }

    loginButton.disabled = true;
    authMessage.textContent = "Logging in...";

    try {
        const response = await fetch("/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                email: email,
                password: password
            })
        });

        const result = await readApiResponse(response);

        if (!response.ok) {
            throw new Error(
                result.message ||
                "Login failed. HTTP " + response.status
            );
        }

        if (!result.token) {
            throw new Error(
                "Login successful, but JWT token was not received."
            );
        }

        localStorage.setItem("jwtToken", result.token);

        localStorage.setItem("currentUser", JSON.stringify({
            name: result.name,
            email: result.email,
            role: result.role
        }));

        switchCartForCurrentUser();
        updateAuthUI();

        authMessage.textContent = "Login successful!";
        loginPasswordInput.value = "";

    } catch (error) {
        console.error("Login error:", error);
        authMessage.textContent = error.message;

    } finally {
        loginButton.disabled = false;
    }
});

// -------------------- LOGOUT --------------------

logoutButton.addEventListener("click", function() {

    saveCart();
    clearAuthSession();
    switchCartForCurrentUser();

    authMessage.textContent = "You have logged out.";
});

// -------------------- ADD PRODUCT --------------------

// Add another shoe size.
if (addVariantButton) {
    addVariantButton.addEventListener("click", function() {

        const variantRow = document.createElement("div");
        variantRow.className = "variant-row";

        const sizeLabel = document.createElement("label");
        sizeLabel.textContent = "Size";

        const sizeInput = document.createElement("input");
        sizeInput.type = "number";
        sizeInput.className = "variant-size";
        sizeInput.min = "1";
        sizeInput.max = "20";
        sizeInput.required = true;

        const stockLabel = document.createElement("label");
        stockLabel.textContent = "Stock";

        const stockInput = document.createElement("input");
        stockInput.type = "number";
        stockInput.className = "variant-stock";
        stockInput.min = "0";
        stockInput.value = "5";
        stockInput.required = true;

        const removeButton = document.createElement("button");
        removeButton.type = "button";
        removeButton.className = "remove-variant-button";
        removeButton.textContent = "Remove";

        variantRow.append(
            sizeLabel,
            sizeInput,
            stockLabel,
            stockInput,
            removeButton
        );

        variantFields.appendChild(variantRow);
    });
}

// Remove a shoe size row.
if (variantFields) {
    variantFields.addEventListener("click", function(event) {

        if (event.target.classList.contains("remove-variant-button")) {

            const rows = variantFields.querySelectorAll(".variant-row");

            if (rows.length > 1) {
                event.target.closest(".variant-row").remove();
            } else {
                addProductMessage.textContent =
                    "At least one shoe size is required.";
            }
        }
    });
}

// Submit new product.
if (addProductForm) {
    addProductForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        if (!isAdminLoggedIn()) {
            addProductMessage.textContent =
                "Only Admin can add products.";
            return;
        }

        const sizes = [
            ...variantFields.querySelectorAll(".variant-size")
        ];

        const stocks = [
            ...variantFields.querySelectorAll(".variant-stock")
        ];

        const variants = sizes.map(function(sizeInput, index) {
            return {
                size: Number(sizeInput.value),
                stockQuantity: Number(stocks[index].value)
            };
        });

        const productData = {
            name: document.querySelector("#product-name").value.trim(),
            brand: document.querySelector("#product-brand").value.trim(),
            price: Number(document.querySelector("#product-price").value),
            imageUrl: document.querySelector("#product-image").value.trim(),
            variants: variants
        };

        const sizeValues = variants.map(function(variant) {
            return variant.size;
        });

        if (new Set(sizeValues).size !== sizeValues.length) {
            addProductMessage.textContent =
                "Duplicate shoe sizes are not allowed.";
            return;
        }

        try {
            addProductMessage.textContent = "Saving product...";

            const response = await fetch("/products", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + getAuthToken()
                },
                body: JSON.stringify(productData)
            });

            const result = await readApiResponse(response);

            if (!response.ok) {
                throw new Error(
                    result.message || "Failed to add product."
                );
            }

            addProductMessage.textContent =
                'Product "' + result.name + '" added successfully!';

            addProductForm.reset();

            variantFields.innerHTML = `
                <div class="variant-row">
                    <label>Size</label>
                    <input type="number" class="variant-size"
                           min="1" max="20" value="7" required>

                    <label>Stock</label>
                    <input type="number" class="variant-stock"
                           min="0" value="5" required>
                </div>
            `;

            await loadProducts();

            if (!manageProductsSection.hidden) {
                await loadAdminProducts();
            }

        } catch (error) {
            console.error("Add product error:", error);

            addProductMessage.textContent =
                "Error: " + error.message;
        }
    });
}

// -------------------- SESSION RESTORE --------------------

function restoreLoginSession() {

    const token = getAuthToken();
    const user = getCurrentUser();

    if (token && user && user.name && user.role && user.email) {
        updateAuthUI();
    } else {
        clearAuthSession();
    }

    cartItems = loadSavedCart();
    displayCart();
}

// -------------------- INITIAL PAGE SETUP --------------------

restoreLoginSession();
loadProducts();
