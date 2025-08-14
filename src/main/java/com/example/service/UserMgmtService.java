package com.example.service;

import java.util.List;

import com.example.bindingclasses.ActiveAccount;
import com.example.bindingclasses.Login;
import com.example.bindingclasses.User;

public interface UserMgmtService {

	public boolean saveUser(User user);

	public boolean activateUserAcc(ActiveAccount activateAcc);

	public List<User> getAllUsers();

	public User getUserById(Integer userId);

	public User getUserByEmail(String email);

	public  boolean deleteUserById(Integer userId);

	public boolean changeAccountStatus(Integer userId, String accStatus);

	public  String login(Login login);

	public String forgotPwd(String email);
}
