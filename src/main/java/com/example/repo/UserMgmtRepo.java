package com.example.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bindingclasses.User;
import com.example.entity.UserMaster;

public interface UserMgmtRepo extends JpaRepository<UserMaster, Integer> {

	public UserMaster findUserByEmail(String email);
}
