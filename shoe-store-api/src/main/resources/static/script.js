
// Shoe Store Frontend JavaScript
// Dynamic API data is added with DOM methods and textContent instead of innerHTML.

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

let allProducts = [];

// Read cart data safely. Invalid or old malformed data is ignored.
function loadSavedCart() {
    try {
        const savedCart = JSON.parse(localStorage.getItem("cartItems")) || [];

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
        console.warn("Saved cart data could not be read:", error);
        return [];
    }
}

let cartItems = loadSavedCart();

// Format a value as Indian Rupees.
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

// Convert rupees to paise so cart totals use integer arithmetic.
function toPaise(value) {
    const amount = Number(value);
    return Number.isFinite(amount) ? Math.round(amount * 100) : 0;
}

function showProductMessage(message) {
    productContainer.replaceChildren();

    const paragraph = document.createElement("p");
    paragraph.textContent = message;
    productContainer.appendChild(paragraph);
}

// Load products from the Spring Boot backend.
async function loadProducts() {
    try {
        const response = await fetch("/products");

        if (!response.ok) {
            throw new Error("Failed to fetch products. HTTP " + response.status);
        }

        const products = await response.json();
        allProducts = Array.isArray(products) ? products : [];

        await displayProducts(allProducts);
    } catch (error) {
        console.error("Error loading products:", error);
        showProductMessage("Unable to load products. Please try again later.");
    }
}

// Create a product image without inserting untrusted HTML.
function createProductImage(product) {
    const image = document.createElement("img");
    image.alt = String(product.name || "Shoe");

    image.addEventListener("error", function() {
        image.style.display = "none";
    });

    if (product.imageUrl) {
        try {
            const imageUrl = new URL(String(product.imageUrl), window.location.origin);

            // Only allow normal web image URLs.
            if (imageUrl.protocol === "http:" || imageUrl.protocol === "https:") {
                image.src = imageUrl.href;
            }
        } catch (error) {
            console.warn("Invalid product image URL:", error);
        }
    }

    return image;
}

// Display products and their available shoe sizes.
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
        heading.textContent = String(product.name || "Unnamed product");

        const brand = document.createElement("p");
        brand.textContent = "Brand: " + String(product.brand || "Not specified");

        const price = document.createElement("p");
        price.textContent = "Price: ₹" + formatRupees(product.price);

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
                "/products/" + encodeURIComponent(product.id) + "/variants"
            );

            if (!response.ok) {
                throw new Error("Unable to load sizes. HTTP " + response.status);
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
                    "Size " + variant.size + " (" + variant.stockQuantity + " available)";
                sizeSelect.appendChild(option);
            });

            if (availableVariants.length === 0) {
                sizeSelect.replaceChildren();

                const outOfStockOption = document.createElement("option");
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
            const unavailableOption = document.createElement("option");
            unavailableOption.value = "";
            unavailableOption.textContent = "Sizes unavailable";
            sizeSelect.appendChild(unavailableOption);

            addButton.disabled = true;
        }
    }

    attachCartEvents();
}

// Search products by name or brand.
function searchProducts() {
    const searchText = searchInput.value.trim().toLowerCase();

    const filteredProducts = allProducts.filter(function(product) {
        const productName = String(product.name || "").toLowerCase();
        const productBrand = String(product.brand || "").toLowerCase();

        return productName.includes(searchText) || productBrand.includes(searchText);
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

// Clear the shopping cart.
clearCartButton.addEventListener("click", function() {
    cartItems = [];
    displayCart();
});

// Display cart items and calculate the total using integer paise.
function displayCart() {
    localStorage.setItem("cartItems", JSON.stringify(cartItems));
    cartItemsContainer.replaceChildren();

    if (cartItems.length === 0) {
        const emptyMessage = document.createElement("p");
        emptyMessage.textContent = "Your cart is empty 🛒";
        cartItemsContainer.appendChild(emptyMessage);

        cartCount.textContent = "0";
        cartTotal.textContent = "Total Items: 0 | Total Price: ₹0.00";
        return;
    }

    cartItems.forEach(function(item) {
        const cartItem = document.createElement("p");
        const subtotalPaise = toPaise(item.price) * item.quantity;

        cartItem.textContent =
            String(item.name) +
            " - Size: " + item.size +
            " - Quantity: " + item.quantity +
            " - Subtotal: ₹" + formatRupees(subtotalPaise / 100) + " ";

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
        totalPricePaise += toPaise(item.price) * item.quantity;
    });

    cartCount.textContent = String(totalQuantity);
    cartTotal.textContent =
        "Total Items: " + totalQuantity +
        " | Total Price: ₹" + formatRupees(totalPricePaise / 100);
}

// Attach Add to Cart events after product cards have been created.
function attachCartEvents() {
    const buttons = productContainer.querySelectorAll("button[data-product]");

    buttons.forEach(function(button) {
        button.addEventListener("click", function() {
            const productCard = button.closest(".product-card");
            const sizeSelect = productCard.querySelector(".size-select");
            const variantId = Number(sizeSelect.value);

            if (!variantId) {
                alert("Please select a shoe size first.");
                return;
            }

            const selectedOption = sizeSelect.options[sizeSelect.selectedIndex];
            const shoeSize = Number(selectedOption.dataset.size);
            const availableStock = Number(selectedOption.dataset.stock);
            const shoeName = button.dataset.product;
            const shoePrice = Number(button.dataset.price);
            const shoeId = Number(button.dataset.id);

            if (!Number.isFinite(shoePrice) || shoePrice < 0 ||
                    !Number.isFinite(shoeId) || shoeId <= 0 ||
                    !Number.isFinite(availableStock) || availableStock <= 0) {
                alert("This product cannot be added to the cart right now.");
                return;
            }

            const existingItem = cartItems.find(function(item) {
                return item.productId === shoeId && item.variantId === variantId;
            });

            const currentQuantity = existingItem ? existingItem.quantity : 0;

            // Do not allow the cart quantity to exceed the currently displayed stock.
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

// Place an order through the Spring Boot API.
placeOrderButton.addEventListener("click", async function() {
    const customerName = customerNameInput.value.trim();
    const customerEmail = customerEmailInput.value.trim();

    if (cartItems.length === 0) {
        alert("Your cart is empty.");
        return;
    }

    if (!customerName || !customerEmail) {
        alert("Please enter your name and email address.");
        return;
    }

    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!emailPattern.test(customerEmail)) {
        alert("Please enter a valid email address.");
        return;
    }

    const orderData = {
        customerName: customerName,
        email: customerEmail,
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
                "Content-Type": "application/json"
            },
            body: JSON.stringify(orderData)
        });

        const responseText = await response.text();

        if (!response.ok) {
            throw new Error(responseText || "Order failed. HTTP " + response.status);
        }

        let orderResult = responseText;

        if (responseText) {
            try {
                orderResult = JSON.parse(responseText);
            } catch (error) {
                // Keep the response as plain text if the API does not return JSON.
            }
        }

        console.log("Order placed successfully:", orderResult);

        cartItems = [];
        displayCart();

        customerNameInput.value = "";
        customerEmailInput.value = "";

        alert("Order placed successfully!");

        // Refresh products and stock after successful order placement.
        await loadProducts();
    } catch (error) {
        console.error("Order failed:", error);
        alert("Order failed: " + error.message);
    } finally {
        placeOrderButton.disabled = false;
    }
});

// Initial page setup.
displayCart();
loadProducts();
