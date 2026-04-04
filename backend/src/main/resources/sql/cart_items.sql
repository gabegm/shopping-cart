-- Fetch cart items for a user with product and pricing details.
SELECT
    ci.id,
    ci.quantity,
    ci.product_id,
    ci.user_id,
    p.name              AS product_name,
    p.image_url,
    p.vat_rate,
    p.quantity          AS stock,
    COALESCE(pp.price, 0) AS unit_price,
    s.value             AS sale_value
FROM cart_items ci
JOIN products p ON p.id = ci.product_id
LEFT JOIN product_prices pp ON pp.product_id = ci.product_id AND pp.user_type_id = :userTypeId
LEFT JOIN sales s ON s.id = p.sale_id AND s.active = true
    AND CURRENT_DATE BETWEEN s.start_date AND s.stop_date
WHERE ci.user_id = :userId
ORDER BY p.name
