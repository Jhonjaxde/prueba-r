CREATE TABLE prestamos (
    id SERIAL PRIMARY KEY,
    monto_total NUMERIC,
    tasa_interes NUMERIC,
    cliente_id INTEGER
);
