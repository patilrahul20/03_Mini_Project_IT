package com.example.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.bindingclasses.ActiveAccount;
import com.example.bindingclasses.Login;
import com.example.bindingclasses.User;
import com.example.service.UserMgmtService;

@RestController
public class UserManagementController {
	
	@Autowired
	private UserMgmtService userMgmtService;
	
	
	@PostMapping("/registration")
	public ResponseEntity<String> saveUser(@RequestBody User user){
		boolean saveUser = userMgmtService.saveUser(user);
		if(saveUser) {
		return new ResponseEntity<>("Registration is completed.", HttpStatus.CREATED);
		}else {
			return new ResponseEntity<>("Registration is Failed.", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@PostMapping("/activateAccount")
	public ResponseEntity<String> activateAccount(@RequestBody ActiveAccount account){
		boolean isActivateAccount = userMgmtService.activateUserAcc(account);
		if(isActivateAccount) {
			return new ResponseEntity<>("Account is Activated", HttpStatus.OK);
			}else {
				return new ResponseEntity<>("You entered wrong temparory password.", HttpStatus.BAD_REQUEST);
			}
	}
	
	@GetMapping("/allUsers")
	public ResponseEntity<List<User>> getAllUsers(){
		List<User> allUsers = userMgmtService.getAllUsers();
		return new ResponseEntity<>(allUsers, HttpStatus.OK);
	}
	
	@GetMapping("/user/{userId}")
	public ResponseEntity<User> getUserById(@PathVariable Integer userId){
		User userById = userMgmtService.getUserById(userId);
		return new ResponseEntity<>(userById, HttpStatus.OK);
	 }
	
	@DeleteMapping("/user/{userId}")
	public ResponseEntity<String> deleteUserById(@PathVariable Integer userId){
		boolean isAccountDelete = userMgmtService.deleteUserById(userId);
		if(isAccountDelete) {
			return new ResponseEntity<>("Account is Deleted", HttpStatus.OK);
			}else {
				return new ResponseEntity<>("Account delete failed.", HttpStatus.INTERNAL_SERVER_ERROR);
			}
	}
	
	@GetMapping("status/{userId}/{accStatus}")
	public ResponseEntity<String> changeAccountStatus(@PathVariable Integer userId, @PathVariable String accStatus){
		boolean changeAccountStatus = userMgmtService.changeAccountStatus(userId, accStatus);
		if(changeAccountStatus) {
			return new ResponseEntity<>("Account status changed", HttpStatus.OK);
			}else {
				return new ResponseEntity<>("Account status change failed.", HttpStatus.INTERNAL_SERVER_ERROR);
			}
	}

	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody Login login) {
		String loginstatus = userMgmtService.login(login);
		return new ResponseEntity<>(loginstatus, HttpStatus.OK);
	}
	
	@GetMapping("/forgotpwd/{email}")
	public  ResponseEntity<String> forgotPwd(String email){
		String forgotPwd = userMgmtService.forgotPwd(email);
		return new ResponseEntity<>(forgotPwd, HttpStatus.OK);
	}
}
