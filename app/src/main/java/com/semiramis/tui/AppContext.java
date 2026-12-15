package com.semiramis.tui;

import com.semiramis.market.GoldRateFeed;
import com.semiramis.market.RateHistory;
import com.semiramis.pricing.BestOfDiscount;
import com.semiramis.repo.AnalyticsRepository;
import com.semiramis.repo.CustomerRepository;
import com.semiramis.repo.EmployeeRepository;
import com.semiramis.repo.JewelryRepository;
import com.semiramis.repo.MetalRepository;
import com.semiramis.repo.ProductRepository;
import com.semiramis.repo.RateRepository;
import com.semiramis.repo.ReportRepository;
import com.semiramis.repo.VisitRepository;
import com.semiramis.repo.jdbc.JdbcAnalyticsRepository;
import com.semiramis.repo.jdbc.JdbcCustomerRepository;
import com.semiramis.repo.jdbc.JdbcEmployeeRepository;
import com.semiramis.repo.jdbc.JdbcJewelryRepository;
import com.semiramis.repo.jdbc.JdbcMetalRepository;
import com.semiramis.repo.jdbc.JdbcOrderRepository;
import com.semiramis.repo.jdbc.JdbcProductRepository;
import com.semiramis.repo.jdbc.JdbcRateRepository;
import com.semiramis.repo.jdbc.JdbcReportRepository;
import com.semiramis.repo.jdbc.JdbcSaleRepository;
import com.semiramis.repo.jdbc.JdbcVisitRepository;
import com.semiramis.service.DocumentService;
import com.semiramis.service.OrderService;
import com.semiramis.service.SaleService;

/**
 * The only place that knows which concrete repositories are used. Every field has an
 * interface type (EmployeeRepository ...) but holds a JDBC object: upcasting.
 */
final class AppContext {
    final EmployeeRepository employees = new JdbcEmployeeRepository();
    final CustomerRepository customers = new JdbcCustomerRepository();
    final ProductRepository products = new JdbcProductRepository();
    final JewelryRepository jewelry = new JdbcJewelryRepository();
    final VisitRepository visits = new JdbcVisitRepository();
    final RateRepository rates = new JdbcRateRepository();
    final ReportRepository reports = new JdbcReportRepository();
    final MetalRepository metals = new JdbcMetalRepository();
    final AnalyticsRepository analytics = new JdbcAnalyticsRepository();
    final GoldRateFeed goldFeed = new GoldRateFeed();           // Observer subject shared by every screen
    final RateHistory rateHistory = new RateHistory(60);
    final SaleService saleService;
    final DocumentService documents = new DocumentService(jewelry, rates);
    final OrderService orderService;

    AppContext() {
        goldFeed.addListener(rateHistory);
        saleService = new SaleService(new JdbcSaleRepository(), jewelry, products, rates,
                BestOfDiscount.standard(), goldFeed);
        orderService = new OrderService(new JdbcOrderRepository());
    }
}
