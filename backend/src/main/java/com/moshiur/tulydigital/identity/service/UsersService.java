package com.moshiur.tulydigital.identity.service;

import com.moshiur.tulydigital.audit.service.ChangeLogService;
import com.moshiur.tulydigital.shared.exception.BusinessRuleException;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

import com.moshiur.tulydigital.shared.service.CommonServiceImpl;
import com.moshiur.tulydigital.identity.domain.User;
import com.moshiur.tulydigital.identity.repository.UserRepository;
import com.moshiur.tulydigital.identity.domain.UsersId;
import com.moshiur.tulydigital.identity.dto.XusersDTO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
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
public class UsersService extends CommonServiceImpl<User, UsersId>{

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final UserRepository repository;
    @PersistenceContext
    private EntityManager entityManager;

    private final ChangeLogService changeLogService;

    public UsersService(NamedParameterJdbcTemplate jdbcTemplate, UserRepository repository, ChangeLogService changeLogService) {
        super(jdbcTemplate);
        this.repository = repository;
        this.changeLogService = changeLogService;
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
    public JpaRepository<User, UsersId> getRepository() {
        return repository;
    }

    @Override
    protected String getTableName() {
        return "Users";
    }

    @Override
    protected RowMapper<User> getRowMapper() {
        return new BeanPropertyRowMapper<>(User.class);
    }

    public User save(User user) {

        return repository.save(user);
    }

    public Optional<User> findById(UsersId id) {
        return repository.findById(id);
    }

    public void deleteById(UsersId id) {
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
        User user = repository.findByZemailAndZactive(zemail,"1");

        if (user != null) {
            
//            return passwordEncoder.matches(password, xusers.getXpassword());
            return password.equals(user.getXpassword());


        }

        return false; // User not found or invalid password
    }


    public User findByZemail(String zemail){
        return repository.findByZemailAndZactive(zemail,"1");
    }



    public Page<XusersDTO> getAllUsers(
            int zid,  int page, int size, String sortBy, boolean ascending) {

        // Base query for data and count
        StringBuilder baseQuery = new StringBuilder(
                "SELECT new com.moshiur.tulydigital.identity.dto.XusersDTO(" +
                        "zid, zemail,xpassword,xstaff,xrole) " +
                        "FROM Users WHERE zid = :zid"
        );

        StringBuilder countQuery = new StringBuilder(
                "SELECT COUNT(1) FROM Users WHERE zid = :zid"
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


    // ---------------------------------------------------------------- account management

    /**
     * Creates the user, or updates the active user with the same email. A plain-text password is
     * BCrypt-encoded; an already encoded one is kept.
     */
    @Transactional
    public User upsertUser(User user) {
        if (user.getXpassword() == null || user.getXpassword().isBlank()) {
            throw new BusinessRuleException("Validation failed: Password cannot be blank.");
        } else if (user.getXpassword().length() < 4) {
            throw new BusinessRuleException("Validation failed: Password must be at least 4 characters long.");
        } else if (user.getZemail() == null || user.getZemail().isBlank()) {
            throw new BusinessRuleException("Validation failed: Email cannot be blank.");
        }

        if (!isBcryptEncoded(user.getXpassword())) {
            user.setXpassword(passwordEncoder.encode(user.getXpassword()));
        }

        User existingUser = repository.findByZemailAndZactive(user.getZemail(), "1");
        if (existingUser != null) {
            changeLogService.logChanges("current_user", "users", user.getZemail(), null, existingUser, user);
            user.setZid(existingUser.getZid());
            user.setZemail(existingUser.getZemail());
            return repository.save(user);
        }
        User savedUser = repository.save(user);
        changeLogService.logChanges("current_user", "users", savedUser.getZemail(), null, null, savedUser);
        return savedUser;
    }

    /** Replaces a user's details; the key (zid, email) cannot change. Empty when the user does not exist. */
    @Transactional
    public Optional<User> updateUser(int zid, String zemail, User updatedUser) {
        if (updatedUser.getXstaff() == null || updatedUser.getXstaff().isBlank()) {
            throw new BusinessRuleException("Validation failed: 'User Position' field is required.");
        }
        return repository.findById(new UsersId(zid, zemail)).map(existing -> {
            changeLogService.logChanges("current_user", "users", zemail, null, existing, updatedUser);
            updatedUser.setZid(existing.getZid());
            updatedUser.setZemail(existing.getZemail());
            return repository.save(updatedUser);
        });
    }

    /** Changes a password after checking the old one. Empty when the user does not exist. */
    @Transactional
    public Optional<User> changePassword(XusersDTO request) {
        if (request.getXpasswordold() == null || request.getXpasswordold().isBlank()) {
            throw new BusinessRuleException("Old password is required.");
        }
        if (request.getXpasswordnew() == null || request.getXpasswordnew().isBlank()) {
            throw new BusinessRuleException("New password is required.");
        }
        if (request.getXpasswordconfirm() == null || request.getXpasswordconfirm().isBlank()) {
            throw new BusinessRuleException("Password confirmation is required.");
        }
        if (!request.getXpasswordnew().equals(request.getXpasswordconfirm())) {
            throw new BusinessRuleException("New password and confirmation do not match.");
        }
        Optional<User> user = repository.findById(new UsersId(request.getZid(), request.getZemail()));
        if (user.isPresent() && !passwordEncoder.matches(request.getXpasswordold(), user.get().getXpassword())) {
            throw new BusinessRuleException("Wrong Old Password.");
        }
        return user.map(existing -> {
            existing.setXpassword(passwordEncoder.encode(request.getXpasswordnew()));
            return repository.save(existing);
        });
    }

    /** Deletes a user; false when it does not exist. */
    @Transactional
    public boolean deleteUser(int zid, String zemail) {
        UsersId id = new UsersId(zid, zemail);
        Optional<User> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return false;
        }
        changeLogService.logChanges("current_user", "xusers", zemail, null, existing.get(), null);
        repository.deleteById(id);
        return true;
    }

    /** Login details for the legacy {@code /api/users/login} endpoint, or empty when the credentials are wrong. */
    public Optional<Map<String, Object>> legacyLogin(String zemail, String xpassword) {
        if (!validateUser(zemail, xpassword)) {
            return Optional.empty();
        }
        User user = findByZemail(zemail);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful!");
        response.put("zid", user.getZid());
        response.put("xwh", user.getXwh());
        response.put("xroles", user.getRoleid());
        return Optional.of(response);
    }

    private static boolean isBcryptEncoded(String password) {
        return password != null && (password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$"));
    }
}
