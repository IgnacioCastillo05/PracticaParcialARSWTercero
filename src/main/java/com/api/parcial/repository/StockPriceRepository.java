package com.api.parcial.repository;

import com.api.parcial.model.StockPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para acceder a la tabla {@code stock_prices} en PostgreSQL.
 *
 * <p>Spring Data JPA genera automáticamente las queries SQL a partir
 * del nombre de los métodos — no es necesario escribir SQL manualmente.
 */
@Repository
public interface StockPriceRepository extends JpaRepository<StockPrice, Long> {

    /**
     * Busca todos los precios de un símbolo e intervalo específicos.
     *
     * <p>Equivale a:
     * <pre>{@code
     * SELECT * FROM stock_prices
     * WHERE UPPER(symbol) = UPPER(:symbol)
     *   AND UPPER(interval) = UPPER(:interval)
     * ORDER BY date ASC;
     * }</pre>
     *
     * @param symbol   Ticker de la acción (case-insensitive)
     * @param interval Intervalo temporal (DAILY, WEEKLY, MONTHLY, INTRADAY)
     * @return Lista de registros ordenados por fecha
     */
    List<StockPrice> findBySymbolIgnoreCaseAndIntervalIgnoreCaseOrderByDateAsc(
            String symbol, String interval);
}