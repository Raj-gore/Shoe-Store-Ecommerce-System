let buttons = document.querySelectorAll("button[data-product]");

let cartCount = document.querySelector("#cart-count");

let cartItemsContainer = document.querySelector("#cart-items");

let cartTotal = document.querySelector("#cart-total");

let clearCartButton = document.querySelector("#clear-cart");

clearCartButton.addEventListener("click", function() {
    cartItems = [];
 	displayCart();
});

let cartItems = [];

function displayCart() {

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

		cartItem.textContent = item.name + " - Quantity: " + item.quantity
		        + " - Subtotal: ₹" + subtotal.toLocaleString("en-IN");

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

    cartTotal.textContent = "Total Items: " + totalQuantity
            + " | Total Price: ₹" + totalPrice.toLocaleString("en-IN");

}

buttons.forEach(function(button) {

    button.addEventListener("click", function() {

        let shoeName = button.dataset.product;

        let shoePrice = Number(button.dataset.price);

        let existingItem = cartItems.find(function(item) {
            return item.name === shoeName;
        });

        if (existingItem) {

            existingItem.quantity++;

        } else {

            cartItems.push({
                name: shoeName,
                price: shoePrice,
                quantity: 1
            });

        }

        displayCart();

        console.log(cartItems);

    });

});