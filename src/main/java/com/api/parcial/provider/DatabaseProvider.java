package com.api.parcial.provider;

import com.api.parcial.model.StockPrice;
import com.api.parcial.model.StockResponse;
import com.api.parcial.repository.StockPriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación de {@link StockProvider} que obtiene datos desde PostgreSQL.
 *
 * <p>Usa Spring Data JPA a través de {@link StockPriceRepository} para consultar
 * la tabla {@code stock_prices}. No depende de ninguna API externa.
 *
 * <p>Para activar este proveedor, cambiar en {@code application.properties}:
 * <pre>{@code
 * stock.provider=database
 * }</pre>
 *
 * <p>Estructura de tabla esperada:
 * <pre>{@code
 * CREATE TABLE stock_prices (
 *     id       BIGSERIAL PRIMARY KEY,
 *     symbol   VARCHAR(10)   NOT NULL,
 *     date     VARCHAR(30)   NOT NULL,
 *     price    DECIMAL(10,2) NOT NULL,
 *     interval VARCHAR(20)   NOT NULL
 * );
 * }</pre>
 */
public class DatabaseProvider implements StockProvider {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseProvider.class);

    private final StockPriceRepository repository;

    /**
     * Constructor con inyección del repositorio JPA.
     *
     * @param repository Repositorio para acceder a {@code stock_prices}
     */
    public DatabaseProvider(StockPriceRepository repository) {
        this.repository = repository;
    }

    /**
     * {@inheritDoc}
     * <p>Consulta registros con {@code interval = 'INTRADAY'} para el símbolo dado.
     */
    @Override
    public StockResponse getIntraday(String symbol) {
        return fetchFromDb(symbol, "INTRADAY");
    }

    /**
     * {@inheritDoc}
     * <p>Consulta registros con {@code interval = 'DAILY'} para el símbolo dado.
     */
    @Override
    public StockResponse getDaily(String symbol) {
        return fetchFromDb(symbol, "DAILY");
    }

    /**
     * {@inheritDoc}
     * <p>Consulta registros con {@code interval = 'WEEKLY'} para el símbolo dado.
     */
    @Override
    public StockResponse getWeekly(String symbol) {
        return fetchFromDb(symbol, "WEEKLY");
    }

    /**
     * {@inheritDoc}
     * <p>Consulta registros con {@code interval = 'MONTHLY'} para el símbolo dado.
     */
    @Override
    public StockResponse getMonthly(String symbol) {
        return fetchFromDb(symbol, "MONTHLY");
    }

    // -------------------------------------------------------------------------
    // Helper privado
    // -------------------------------------------------------------------------

    /**
     * Consulta la BD y convierte los resultados a {@link StockResponse}.
     *
     * @param symbol   Ticker de la acción
     * @param interval Intervalo temporal (DAILY, WEEKLY, MONTHLY, INTRADAY)
     * @return {@link StockResponse} con mapa fecha → precio
     * @throws RuntimeException si no se encuentran datos para el símbolo
     */
    private StockResponse fetchFromDb(String symbol, String interval) {
        logger.info("DatabaseProvider: consultando {} [{}] en PostgreSQL", symbol, interval);

        List<StockPrice> rows = repository
                .findBySymbolIgnoreCaseAndIntervalIgnoreCaseOrderByDateAsc(symbol, interval);

        if (rows.isEmpty()) {
            logger.warn("Sin datos en BD para symbol={} interval={}", symbol, interval);
            // Retornar mapa vacío en lugar de explotar — igual que InternalDataProvider
            return new StockResponse(symbol, interval, new LinkedHashMap<>());
        }

        Map<String, Double> prices = new LinkedHashMap<>();
        rows.forEach(row -> prices.put(row.getDate(), row.getPrice()));

        logger.info("DatabaseProvider: {} registros obtenidos para {} [{}]",
                prices.size(), symbol, interval);

        return new StockResponse(symbol, interval, prices);
    }
}