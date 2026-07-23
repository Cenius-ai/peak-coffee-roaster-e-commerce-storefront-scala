package models

import java.sql.Timestamp

// ---- Domain case classes ----

case class Coffee(
    id:            Long,
    name:          String,
    description:   String,
    origin:        String,
    roastType:     String,
    priceCents:    Int,
    imageUrl:      String,
    stockQuantity: Int,
    createdAt:     Timestamp,
)

case class CartItem(
    id:            Long,
    cartSessionId: String,
    coffeeId:      Long,
    quantity:      Int,
)

case class Order(
    id:              Long,
    shippingName:    String,
    shippingAddress: String,
    shippingCity:    String,
    shippingState:   String,
    shippingZip:     String,
    billingName:     String,
    billingAddress:  String,
    billingCity:     String,
    billingState:    String,
    billingZip:      String,
    orderTotalCents: Long,
    status:          String,
    createdAt:       Timestamp,
    cartSessionId:   String,
)

case class OrderItem(
    id:                  Long,
    orderId:             Long,
    coffeeId:            Long,
    productNameSnapshot: String,
    priceSnapshotCents:  Int,
    quantity:            Int,
)

// ---- Cart view model for JSON responses ----

case class CartLine(
    cartItemId: Long,
    coffeeId:   Long,
    name:       String,
    origin:     String,
    roastType:  String,
    imageUrl:   String,
    priceCents: Int,
    quantity:   Int,
    lineTotal:  Int,
)

case class CartSummary(
    lines:      Seq[CartLine],
    totalItems: Int,
    subtotal:   Int,
)

// ---- Order view model ----

case class OrderLineView(
    coffeeName: String,
    priceCents: Int,
    quantity:   Int,
    lineTotal:  Int,
)

case class OrderView(
    id:              Long,
    shippingName:    String,
    shippingAddress: String,
    shippingCity:    String,
    shippingState:   String,
    shippingZip:     String,
    billingName:     String,
    billingAddress:  String,
    billingCity:     String,
    billingState:    String,
    billingZip:      String,
    orderTotalCents: Long,
    status:          String,
    createdAt:       Timestamp,
    items:           Seq[OrderLineView],
)

// ---- Checkout form data ----

case class CheckoutForm(
    shippingName:    String,
    shippingAddress: String,
    shippingCity:    String,
    shippingState:   String,
    shippingZip:     String,
    billingName:     String,
    billingAddress:  String,
    billingCity:     String,
    billingState:    String,
    billingZip:      String,
)

// ---- API request bodies ----

case class AddToCartRequest(coffeeId: Long, quantity: Int)

case class UpdateCartRequest(cartItemId: Long, quantity: Int)
