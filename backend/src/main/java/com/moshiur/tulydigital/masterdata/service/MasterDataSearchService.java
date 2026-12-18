package com.moshiur.tulydigital.masterdata.service;

import com.moshiur.tulydigital.masterdata.domain.Party;
import com.moshiur.tulydigital.masterdata.domain.Product;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Type-ahead search over the cached party and product lists.
 *
 * <p>Kept separate from {@link PartyService} and {@link ProductService} on purpose: their list
 * methods are {@code @Cacheable}, and a call from inside the same class would bypass the cache.
 */
@Service
public class MasterDataSearchService {

    private final PartyService partyService;
    private final ProductService productService;
    private final CacheManager cacheManager;

    public MasterDataSearchService(PartyService partyService, ProductService productService, CacheManager cacheManager) {
        this.partyService = partyService;
        this.productService = productService;
        this.cacheManager = cacheManager;
    }

    /** The business's parties of the given type ("Customer" or "Supplier") whose name, address, code or contact contains the query. */
    public List<Party> searchParties(int zid, String type, String query) {
        List<Party> allParties = type.equals("Customer")
                ? partyService.getAllCustomer(zid, type)
                : partyService.getAllSupplier(zid, type);
        String lowerQuery = query.toLowerCase();
        return allParties.stream()
                .filter(party -> (String.valueOf(party.getXorg()).toLowerCase().contains(lowerQuery)
                        || party.getXmadd().toLowerCase().contains(lowerQuery)
                        || party.getXcus().toLowerCase().contains(lowerQuery)
                        || party.getXcontact().toLowerCase().contains(lowerQuery))
                        && party.getXtype().equals(type))
                .toList();
    }

    /** The business's products whose code or description contains the query. */
    public List<Product> searchProducts(int zid, String query) {
        String lowerQuery = query.toLowerCase();
        return productService.getAllItems(zid).stream()
                .filter(item -> String.valueOf(item.getXitem()).toLowerCase().contains(lowerQuery)
                        || item.getXdesc().toLowerCase().contains(lowerQuery))
                .toList();
    }

    /** The business's cached product list (diagnostics), or null when not cached yet. */
    public Object cachedItems(int zid) {
        Cache cache = cacheManager.getCache("items");
        return cache != null ? cache.get(zid) : null;
    }
}
