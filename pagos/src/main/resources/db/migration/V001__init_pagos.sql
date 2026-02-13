CREATE TABLE pagos (
    id SERIAL PRIMARY KEY,
    fecha_pago DATE,
    monto_pago NUMERIC,
    prestamo_id INTEGER
);
