package com.moshiur.tulydigital.repository;




import com.moshiur.tulydigital.id.EmpId;
import com.moshiur.tulydigital.model.Employee;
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

    Employee findByZidAndXstaff(int zid, String xstaff);


}
