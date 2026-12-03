
let buttons = document.querySelectorAll("button[data-product]");

let cartCount = document.querySelector("#cart-count");
let cartItemsContainer = document.querySelector("#cart-items");
let cartTotal = document.querySelector("#cart-total");
let clearCartButton = document.querySelector("#clear-cart");
let productContainer = document.querySelector("#product-container");

let searchInput = document.querySelector("#search-input");
let searchButton = document.querySelector("#search-button");
let resetSearchButton = document.querySelector("#reset-search");

let allProducts = [];

let cartItems = JSON.parse(localStorage.getItem("cartItems")) || [];

// Load products from backend
async function loadProducts() {
    try {
        let response = await fetch("http://localhost:8080/products");

        if (!response.ok) {
            throw new Error("Failed to fetch products");
        }

        let products = await response.json();

        allProducts = products;

        displayProducts(allProducts);

    } catch (error) {
        console.error("Error loading products:", error);
        productContainer.innerHTML = "<p>Unable to load products.</p>";
    }
}

// Display products
function displayProducts(products) {

    productContainer.innerHTML = "";

    if (products.length === 0) {
        productContainer.innerHTML = "<p>No products found.</p>";
        buttons = [];
        return;
    }

    products.forEach(function(product) {

        let productCard = document.createElement("div");
        productCard.className = "product-card";

        productCard.innerHTML = `
            <img src="${product.imageUrl || ''}"
                 alt="${product.name}"
                 onerror="this.style.display='none'">

            <h3>${product.name}</h3>

            <p>Brand: ${product.brand}</p>

            <p>Price: ₹${product.price.toLocaleString("en-IN")}</p>

            <button data-id="${product.id}"
                    data-product="${product.name}"
                    data-price="${product.price}">
                Add to Cart
            </button>
        `;

        productContainer.appendChild(productCard);

    });

    buttons = productContainer.querySelectorAll("button[data-product]");

    attachCartEvents();
}

// Search products
function searchProducts() {

    let searchText = searchInput.value.trim().toLowerCase();

    let filteredProducts = allProducts.filter(function(product) {

        return product.name.toLowerCase().includes(searchText) ||
               product.brand.toLowerCase().includes(searchText);

    });

    displayProducts(filteredProducts);
}

// Search button click
searchButton.addEventListener("click", function() {
    searchProducts();
});

// Search using Enter key
searchInput.addEventListener("keydown", function(event) {

    if (event.key === "Enter") {
        searchProducts();
    }

});

// Reset search
resetSearchButton.addEventListener("click", function() {

    searchInput.value = "";

    displayProducts(allProducts);

});

// Clear cart
clearCartButton.addEventListener("click", function() {

    cartItems = [];

    displayCart();

});

// Display cart
function displayCart() {

    localStorage.setItem("cartItems", JSON.stringify(cartItems));

    cartItemsContainer.innerHTML = "";

    if (cartItems.length === 0) {

        cartItemsContainer.innerHTML = "<p>Your cart is empty 🛒</p>";

        cartCount.textContent = 0;

        cartTotal.textContent = "Total Items: 0 | Total Price: ₹0";

        return;
    }

    cartItems.forEach(function(item, index) {

        let cartItem = document.createElement("p");

        let subtotal = item.price * item.quantity;

        cartItem.textContent = item.name +
            " - Quantity: " + item.quantity +
            " - Subtotal: ₹" + subtotal.toLocaleString("en-IN");

        let removeButton = document.createElement("button");

        removeButton.textContent = "Remove";

        removeButton.addEventListener("click", function() {

            item.quantity--;

            if (item.quantity === 0) {
                cartItems.splice(index, 1);
            }

            displayCart();

        });

        cartItem.appendChild(removeButton);

        cartItemsContainer.appendChild(cartItem);

    });

    let totalQuantity = 0;
    let totalPrice = 0;

    cartItems.forEach(function(item) {

        totalQuantity += item.quantity;

        totalPrice += item.price * item.quantity;

    });

    cartCount.textContent = totalQuantity;

    cartTotal.textContent = "Total Items: " + totalQuantity +
        " | Total Price: ₹" + totalPrice.toLocaleString("en-IN");

}

// Attach cart events
function attachCartEvents() {

    buttons.forEach(function(button) {

        button.addEventListener("click", function() {

            let shoeName = button.dataset.product;

            let shoePrice = Number(button.dataset.price);

            let shoeId = Number(button.dataset.id);

            let existingItem = cartItems.find(function(item) {

                return item.productId === shoeId;

            });

            if (existingItem) {

                existingItem.quantity++;

            } else {

                cartItems.push({

                    productId: shoeId,
                    name: shoeName,
                    price: shoePrice,
                    quantity: 1

                });

            }

            displayCart();

            console.log(cartItems);

        });

    });

}

// Place order
const placeOrderButton = document.getElementById("place-order");

placeOrderButton.addEventListener("click", async function() {

    const customerName = document.getElementById("customer-name").value.trim();

    const customerEmail = document.getElementById("customer-email").value.trim();

    const orderData = {

        customerName: customerName,

        email: customerEmail,

        items: cartItems.map(function(item) {

            return {

                productId: item.productId,

                quantity: item.quantity

            };

        })

    };

    try {

        const response = await fetch("http://localhost:8080/orders", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(orderData)

        });

        const result = await response.text();

        if (!response.ok) {

            throw new Error(result);

        }

        const order = JSON.parse(result);

        console.log("Order placed successfully:", order);

        cartItems = [];

        displayCart();

        document.getElementById("customer-name").value = "";

        document.getElementById("customer-email").value = "";

        alert("Order placed successfully!");

    } catch (error) {

        console.error("Order failed:", error.message);

        alert("Order failed: " + error.message);

    }

});

// Initial loading
loadProducts();

displayCart();
