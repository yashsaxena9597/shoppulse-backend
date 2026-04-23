package com.shoppulse.marketplace;

import com.shoppulse.marketplace.dto.MarketplaceOrder;
import com.shoppulse.marketplace.dto.MarketplaceProduct;

import java.util.List;

public interface MarketplaceConnector {
    String getType();
    List<MarketplaceOrder> fetchOrders(String sinceDate);
    List<MarketplaceProduct> fetchProducts();
    boolean testConnection();
}
