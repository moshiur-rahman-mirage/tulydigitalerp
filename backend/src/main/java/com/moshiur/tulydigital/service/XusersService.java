package com.moshiur.tulydigital.service;

import com.moshiur.tulydigital.dto.XusersDTO;
import com.moshiur.tulydigital.id.XusersId;
import com.moshiur.tulydigital.model.User;
import com.moshiur.tulydigital.repository.UserRepository;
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
public class XusersService extends CommonServiceImpl<User,XusersId>{

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    private final UserRepository repository;
    @PersistenceContext
    private EntityManager entityManager;

    public XusersService(NamedParameterJdbcTemplate jdbcTemplate,
                         UserRepository repository) { super(jdbcTemplate);
        this.repository = repository;
    }

    public boolean existsByZidAndZemailAndXstaff(Integer zid, String zemail, String xstaff) {
        return repository.existsByZidAndZemailAndXstaff(zid, zemail, xstaff);
    }

    public boolean existsByZidAndZemail(Integer zid, String zemail) {
        return repository.existsByZidAndZemail(zid, zemail);
    }

    @Override
    protected NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }


    @Override
    public JpaRepository<User, XusersId> getRepository() {
        return repository;
    }

    @Override
    protected String getTableName() {
        return "Xusers";
    }

    @Override
    protected RowMapper<User> getRowMapper() {
        return new BeanPropertyRowMapper<>(User.class);
    }

    public User save(User user) {

        return repository.save(user);
    }

    public Optional<User> findById(XusersId id) {
        return repository.findById(id);
    }

    public void deleteById(XusersId id) {
        repository.deleteById(id);
    }
    public List<User> findXusers(Integer zid, String zemail) {
        Specification<User> spec = Specification.where(zidEquals(zid))
                .and(zemailEquals(zemail));
        return repository.findAll(spec);
    }


    private Specification<User> zidEquals(Integer zid) {
        return (root, query, builder) -> builder.equal(root.get("zid"), zid);
    }

    private Specification<User> zemailEquals(String zemail) {
        return (root, query, builder) ->
                zemail == null || zemail.isEmpty() ? builder.conjunction() : builder.equal(root.get("zemail"), zemail);
    }

    public boolean validateUser(String zemail, String password) {
        // Fetch the user from the database by their zemail (user ID)
        User user = repository.findByZemail(zemail);

        if (user != null) {
            System.out.println(zemail);
//            return passwordEncoder.matches(password, xusers.getXpassword());
            return password.equals(user.getXpassword());


        }

        return false; // User not found or invalid password
    }


    public User findByZemail(String zemail){
        return repository.findByZemail(zemail);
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