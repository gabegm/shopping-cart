-- Full-text search on product name and description.
SELECT
    p.id,
    p.name,
    p.description,
    p.image_url,
    p.vat_rate,
    p.quantity,
    p.active,
    p.category_id,
    p.sale_id,
    c.name              AS category_name,
    s.value             AS sale_value,
    s.start_date        AS sale_start,
    s.stop_date         AS sale_stop,
    COALESCE(pp.price, 0)  AS price,
    COALESCE(AVG(r.rating), 0) AS avg_rating,
    COUNT(DISTINCT r.id)       AS review_count
FROM products p
JOIN categories c ON c.id = p.category_id
LEFT JOIN sales s ON s.id = p.sale_id AND s.active = true
    AND CURRENT_DATE BETWEEN s.start_date AND s.stop_date
LEFT JOIN product_prices pp ON pp.product_id = p.id AND pp.user_type_id = :userTypeId
LEFT JOIN reviews r ON r.product_id = p.id AND r.active = true
WHERE p.active = true
  AND to_tsvector('english', p.name || ' ' || p.description) @@ plainto_tsquery('english', :query)
GROUP BY p.id, c.name, s.value, s.start_date, s.stop_date, pp.price
ORDER BY ts_rank(to_tsvector('english', p.name || ' ' || p.description), plainto_tsquery('english', :query)) DESC
