package com.demo.repositiry;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.model.UserDtls;

public interface UserDtlsRepository extends JpaRepository<UserDtls,Integer>{

	public UserDtls findByEmail(String email);
	
	
}
