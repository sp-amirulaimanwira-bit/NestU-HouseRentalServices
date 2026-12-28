package com.example.homeRental.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ManagedAccountRepository extends JpaRepository<ManagedAccount, String> {

    List<ManagedAccount> findAllByOrderByRoleAscUsernameAsc();

    long countByStatus(AccountStatus status);

    /** Rows of [role, status, count] for the "users by role" report. */
    @Query("select a.role, a.status, count(a) from ManagedAccount a group by a.role, a.status order by a.role")
    List<Object[]> countByRoleAndStatus();
}
