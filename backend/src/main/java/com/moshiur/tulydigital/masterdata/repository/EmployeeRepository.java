package com.moshiur.tulydigital.masterdata.repository;

import com.moshiur.tulydigital.masterdata.domain.EmpId;
import com.moshiur.tulydigital.masterdata.domain.Employee;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, EmpId>, JpaSpecificationExecutor<Employee> {

    @Query("SELECT e FROM Employee e WHERE e.zid = :zid and  e.xstaff LIKE %:searchText% OR e.xname LIKE %:searchText% OR" +
            " e.xmobile LIKE %:searchText% ")
    List<Employee> findBySearchTextAndZid(@Param("zid") String zid, @Param("searchText") String searchText);



    boolean existsByZidAndXstaff(int zid,String xstaff);


    boolean existsByZidAndXmobile(Integer zid, String xmobile);
    boolean existsByZidAndXnid(Integer zid, String xnid);

    @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.xnid = :xnid AND e.zid = :zid and e.xstaff !=:xstaff")
    boolean existsByZidAndXnidAndNotThisStaff(@Param("zid") Integer zid, @Param("xnid") String xnid,@Param("xstaff") String xstaff);

    @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.xmobile = :xmobile AND e.zid = :zid and e.xstaff !=:xstaff")
    boolean existsByZidAndXmobileAndNotThisStaff(@Param("zid") Integer zid, @Param("xmobile") String xnid,@Param("xstaff") String xstaff);


    Employee findByZidAndXstaff(int zid, String xstaff);


}
