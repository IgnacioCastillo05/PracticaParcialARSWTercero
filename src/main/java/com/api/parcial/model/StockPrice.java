package com.api.parcial.model;

import jakarta.persistence.*;

/**
 * Entidad JPA que mapea la tabla {@code stock_prices} en PostgreSQL.
 *
 * <p>Estructura esperada de la tabla:
 * <pre>{@code
 * CREATE TABLE stock_prices (
 *     id       BIGSERIAL PRIMARY KEY,
 *     symbol   VARCHAR(10)    NOT NULL,
 *     date     VARCHAR(30)    NOT NULL,
 *     price    DECIMAL(10,2)  NOT NULL,
 *     interval VARCHAR(20)    NOT NULL
 * );
 * }</pre>
 *
 * <p>El campo {@code interval} puede contener: DAILY, WEEKLY, MONTHLY, INTRADAY.
 */
@Entity
@Table(name = "stock_prices")
public class StockPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ticker de la acción (ej: AAPL, IBM, MSFT) */
    @Column(nullable = false, length = 10)
    private String symbol;

    /** Fecha o timestamp del precio (ej: "2024-02-22" o "2024-02-22 09:30:00") */
    @Column(nullable = false, length = 30)
    private String date;

    /** Precio de cierre */
    @Column(nullable = false)
    private Double price;

    /** Intervalo temporal: DAILY, WEEKLY, MONTHLY, INTRADAY */
    @Column(nullable = false, length = 20)
    private String interval;

    public StockPrice() {}

    public StockPrice(String symbol, String date, Double price, String interval) {
        this.symbol   = symbol;
        this.date     = date;
        this.price    = price;
        this.interval = interval;
    }

    public Long getId()           { return id; }
    public String getSymbol()     { return symbol; }
    public String getDate()       { return date; }
    public Double getPrice()      { return price; }
    public String getInterval()   { return interval; }

    public void setId(Long id)             { this.id = id; }
    public void setSymbol(String symbol)   { this.symbol = symbol; }
    public void setDate(String date)       { this.date = date; }
    public void setPrice(Double price)     { this.price = price; }
    public void setInterval(String interval) { this.interval = interval; }
}