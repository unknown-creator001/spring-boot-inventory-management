# API walkthrough

Start the server. Register a product:

    curl -i -X POST http://localhost:8080/api/products \
      -H 'Content-Type: application/json' \
      -d '{"sku":"NOTE-01","name":"Notebook","unitPrice":21.50,"initialStock":10}'

Expect 201, Location /api/products/{id}, and stock 10. Use the actual ID in subsequent requests (assume 1 here).

    curl -i -X POST http://localhost:8080/api/products/1/movements \
      -H 'Content-Type: application/json' \
      -d '{"type":"ISSUE","quantity":3,"reason":"Order 12"}'
    curl -i -X POST http://localhost:8080/api/products/1/movements \
      -H 'Content-Type: application/json' \
      -d '{"type":"RECEIVE","quantity":2,"reason":"Delivery"}'
    curl -i http://localhost:8080/api/products/1
    curl -i http://localhost:8080/api/products/1/movements
    curl -i 'http://localhost:8080/api/products?lowStock=10'

Stock changes 10 -> 7 -> 9; history contains two movements, newest first. Initial stock is recorded as the opening balance, not a movement.

Try issuing 10 when stock is 9: expected HTTP 409, stock and history unchanged.
Try quantity 0 or negative: 400 field error. Duplicate SKU (any case): 409. Missing ID: 404.
Unit price is positive, at most ten integer digits and two fractional digits. SKU is 2–32 letters/digits/hyphens. No product delete/update route to keep audit history stable in this exercise. POST is not idempotent.
