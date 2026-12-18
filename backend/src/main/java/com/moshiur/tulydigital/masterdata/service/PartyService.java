package com.moshiur.tulydigital.masterdata.service;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.transaction.annotation.Transactional;

import com.moshiur.tulydigital.shared.service.CommonServiceImpl;
import com.moshiur.tulydigital.masterdata.domain.Party;
import com.moshiur.tulydigital.masterdata.dto.PartyDTO;
import com.moshiur.tulydigital.masterdata.domain.PartyId;
import com.moshiur.tulydigital.masterdata.repository.PartyRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PartyService extends CommonServiceImpl<Party, PartyId> {

    private final PartyRepository partyRepository;
    @PersistenceContext
    private EntityManager entityManager;
    private final ChangeLogService changeLogService;

    public PartyService(NamedParameterJdbcTemplate jdbcTemplate, PartyRepository partyRepository, ChangeLogService changeLogService) {
        super(jdbcTemplate);
        this.partyRepository = partyRepository;
        this.changeLogService = changeLogService;
    }

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }

    @Override
    public JpaRepository<Party, PartyId> getRepository() {
        return partyRepository;
    }

    @Override
    protected String getTableName() {
        return "party";
    }

    @Override
    protected RowMapper<Party> getRowMapper() {

        return new BeanPropertyRowMapper<>(Party.class);
    }

    @Override
    public Party save(Party entity) {
        return partyRepository.save(entity);
    }


    public Page<PartyDTO> getAllFilteredCus(
            int zid, String type, String cus,
            int page, int size, String sortBy, boolean ascending) {

        // Base query for data and count
        StringBuilder baseQuery = new StringBuilder(
                "SELECT new com.moshiur.tulydigital.masterdata.dto.PartyDTO(" +
                        "zid, xcus, xorg, xmadd, xphone, xtype, xgtype, xemail, xcontact, xcontactmobile) " +
                        "FROM Party WHERE zid = :zid"
        );

        StringBuilder countQuery = new StringBuilder(
                "SELECT COUNT(1) FROM Party WHERE zid = :zid"
        );

        // Dynamic conditions
        if (type != null && !type.isEmpty()) {
            baseQuery.append(" AND xtype = :type");
            countQuery.append(" AND xtype = :type");
        }
        if (cus != null && !cus.isEmpty()) {
            baseQuery.append(" AND xcus = :cus");
            countQuery.append(" AND xcus = :cus");
        }

        // Sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            baseQuery.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        } else {
            baseQuery.append(" ORDER BY xcus ASC"); // Default sorting
        }

        // Count query
        TypedQuery<Long> countTypedQuery = entityManager.createQuery(countQuery.toString(), Long.class);
        countTypedQuery.setParameter("zid", zid);
        if (type != null && !type.isEmpty()) countTypedQuery.setParameter("type", type);
        if (cus != null && !cus.isEmpty()) countTypedQuery.setParameter("cus", cus);

        long totalRecords = countTypedQuery.getSingleResult();

        // Data query with pagination
        TypedQuery<PartyDTO> dataQuery = entityManager.createQuery(baseQuery.toString(), PartyDTO.class);
        dataQuery.setParameter("zid", zid);
        if (type != null && !type.isEmpty()) dataQuery.setParameter("type", type);
        if (cus != null && !cus.isEmpty()) dataQuery.setParameter("cus", cus);

        dataQuery.setFirstResult(page * size);
        dataQuery.setMaxResults(size);

        List<PartyDTO> results = dataQuery.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }



    /** The business's customers (cached per business). */
    @Cacheable(value = "party", key = "'customer:' + #zid")
    public List<Party> getAllCustomer(int zid, String type) {
        return partyRepository.findByZidAndXtype(zid, type);
    }

    /** The business's suppliers (cached per business). */
    @Cacheable(value = "party", key = "'supplier:' + #zid")
    public List<Party> getAllSupplier(int zid, String type) {
        return partyRepository.findByZidAndXtype(zid, type);
    }


    // ---------------------------------------------------------------- create / update

    /** Creates a supplier (SUP-) or customer (CUS-); returns the generated party code. */
    @Transactional
    @CacheEvict(value = "party", allEntries = true)
    public String createParty(PartyDTO partyDTO) {
        if (partyDTO.getXtype() == null || (!partyDTO.getXtype().equals("Supplier") && !partyDTO.getXtype().equals("Customer"))) {
            throw new BusinessRuleException("Invalid Party type. Must be 'Supplier' or 'Customer'.", partyDTO.getXcus());
        }
        String prefix = partyDTO.getXtype().equals("Supplier") ? "SUP-" : "CUS-";
        String generatedKey = generateTransactionNumber("party", "xcus", prefix, 6);

        Party party = new Party();
        party.setZid(partyDTO.getZid());
        party.setXcus(generatedKey);
        applyDto(party, partyDTO);
        partyRepository.save(party);
        changeLogService.logChanges("current_user", "party", generatedKey, null, null, party);
        return generatedKey;
    }

    /** Updates a party; its organisation name must be unique among parties of the same type. Returns the party code. */
    @Transactional
    @CacheEvict(value = "party", allEntries = true)
    public String updateParty(PartyDTO partyDTO) {
        String xcus = partyDTO.getXcus();
        if (xcus == null || xcus.isEmpty()) {
            throw new BusinessRuleException("Party Code is required for update.", xcus);
        }
        Party existingParty = partyRepository.findByZidAndXcus(partyDTO.getZid(), xcus);
        if (existingParty == null) {
            throw new BusinessRuleException("Party not found.", xcus);
        }
        if (partyRepository.existsByXorgAndXtypeAndZidAndXcusNot(partyDTO.getXorg(), partyDTO.getXtype(), partyDTO.getZid(), xcus)) {
            throw new BusinessRuleException("The provided organization name is already in use by another party.", xcus);
        }
        changeLogService.logChanges("current_user", "party", xcus, null, existingParty, partyDTO);
        applyDto(existingParty, partyDTO);
        partyRepository.save(existingParty);
        return xcus;
    }

    private static void applyDto(Party party, PartyDTO partyDTO) {
        party.setXorg(partyDTO.getXorg());
        party.setXmadd(partyDTO.getXmadd());
        party.setXphone(partyDTO.getXphone());
        party.setXtype(partyDTO.getXtype());
        party.setXgtype(partyDTO.getXgtype());
        party.setXemail(partyDTO.getXemail());
        party.setXcontact(partyDTO.getXcontact());
        party.setXcontactmobile(partyDTO.getXcontactmobile());
    }
}
