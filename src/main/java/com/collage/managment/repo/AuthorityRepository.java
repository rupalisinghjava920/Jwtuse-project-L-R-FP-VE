package com.collage.managment.repo;

import com.collage.managment.entity.Authority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthorityRepository extends JpaRepository<Authority,Integer> {

    Optional<Authority> findByAuthority(String authority);
}
