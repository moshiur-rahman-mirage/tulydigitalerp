package com.moshiur.tulydigital.service;


import com.moshiur.tulydigital.dto.PartyDTO;
import com.moshiur.tulydigital.dto.XusersDTO;
import com.moshiur.tulydigital.id.XusersId;
import com.moshiur.tulydigital.model.Cacus;
import com.moshiur.tulydigital.model.Xusers;
import com.moshiur.tulydigital.repository.XusersRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class XusersService extends CommonServiceImpl<Xusers,XusersId>{

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    private final XusersRepository repository;
    @PersistenceContext
    private EntityManager entityManager;

    public XusersService(NamedParameterJdbcTemplate jdbcTemplate,
            XusersRepository repository) { super(jdbcTemplate);
            this.repository = repository;
    }

    public boolean existsByZidAndZemailAndXposition(Integer zid, String zemail, String xposition) {
        return repository.existsByZidAndZemailAndXposition(zid, zemail, xposition);
    }

    public boolean existsByZidAndZemail(Integer zid, String zemail) {
        return repository.existsByZidAndZemail(zid, zemail);
    }

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }


    @Override
    public JpaRepository<Xusers, XusersId> getRepository() {
        return repository;
    }

    @Override
    protected String getTableName() {
        return "Xusers";
    }

    @Override
    protected RowMapper<Xusers> getRowMapper() {
        return new BeanPropertyRowMapper<>(Xusers.class);
    }

    public Xusers save(Xusers xusers) {

        return repository.save(xusers);
    }

    public Optional<Xusers> findById(XusersId id) {
        return repository.findById(id);
    }

    public void deleteById(XusersId id) {
        repository.deleteById(id);
    }
    public List<Xusers> findXusers(Integer zid, String zemail) {
        Specification<Xusers> spec = Specification.where(zidEquals(zid))
                .and(zemailEquals(zemail));
        return repository.findAll(spec);
    }


    private Specification<Xusers> zidEquals(Integer zid) {
        return (root, query, builder) -> builder.equal(root.get("zid"), zid);
    }

    private Specification<Xusers> zemailEquals(String zemail) {
        return (root, query, builder) ->
                zemail == null || zemail.isEmpty() ? builder.conjunction() : builder.equal(root.get("zemail"), zemail);
    }

    public boolean validateUser(String zemail, String password) {
        // Fetch the user from the database by their zemail (user ID)
        Xusers xusers = repository.findByZemail(zemail);

        if (xusers != null) {
            System.out.println(zemail);
//            return passwordEncoder.matches(password, xusers.getXpassword());
            return password.equals(xusers.getXpassword());


        }

        return false; // User not found or invalid password
    }


    public Xusers findByZemail(String zemail){
        return repository.findByZemail(zemail);
    }

    public List<Xusers> searchByText(int zid, String searchText) {
        return repository.findBySearchTextAndZid(zid, searchText);
    }

    public Page<XusersDTO> getAllUsers(
          int zid,  int page, int size, String sortBy, boolean ascending) {

        // Base query for data and count
        StringBuilder baseQuery = new StringBuilder(
                "SELECT new com.moshiur.tulydigital.dto.XusersDTO(" +
                        "zid, zemail,xpassword,xstaff,xrole) " +
                        "FROM Xusers WHERE zid = :zid"
        );

        StringBuilder countQuery = new StringBuilder(
                "SELECT COUNT(1) FROM Xusers WHERE zid = :zid"
        );



        // Sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            baseQuery.append(" ORDER BY ").append(sortBy).append(ascending ? " ASC" : " DESC");
        } else {
            baseQuery.append(" ORDER BY zemail ASC");
        }

        TypedQuery<Long> countTypedQuery = entityManager.createQuery(countQuery.toString(), Long.class);
        countTypedQuery.setParameter("zid", zid);

        long totalRecords = countTypedQuery.getSingleResult();

        // Data query with pagination
        TypedQuery<XusersDTO> dataQuery = entityManager.createQuery(baseQuery.toString(), XusersDTO.class);
        dataQuery.setParameter("zid", zid);


        dataQuery.setFirstResult(page * size);
        dataQuery.setMaxResults(size);

        List<XusersDTO> results = dataQuery.getResultList();

        return new PageImpl<>(results, PageRequest.of(page, size), totalRecords);
    }



}

