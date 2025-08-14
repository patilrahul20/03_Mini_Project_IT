package com.example.service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import com.example.bindingclasses.ActiveAccount;
import com.example.bindingclasses.Login;
import com.example.bindingclasses.User;
import com.example.entity.UserMaster;
import com.example.repo.UserMgmtRepo;
import com.example.utils.EmailUtil;

@Service
public class UserMgmtServiceImpl implements UserMgmtService {

	@Autowired
	private UserMgmtRepo userMgmtRepo;
	
	@Autowired
	private EmailUtil emailUtil;
	
	@Override
	public boolean saveUser(User user) {
		UserMaster u= new UserMaster();
		BeanUtils.copyProperties(user, u);
		u.setPassWord(generatePassword());
		u.setAccountActiveStatus("In-Active");
		userMgmtRepo.save(u);
		
		// send registration email.
		String fileName="REG-EMAIL-BODY.txt";
		String subject="Your registration is success";
		String emailBody = readEmailBody(u.getFullName(), u.getPassWord(), fileName);
		
		emailUtil.sendMail(user.getEmail(), subject, emailBody);
		
		return u.getUserId()!=null;
	}

	@Override
	public boolean activateUserAcc(ActiveAccount activateAcc) {
		UserMaster u= new UserMaster();
		u.setEmail(activateAcc.getEmail());
		u.setPassWord(activateAcc.getTempPassWord());
		
		// Select * from UserMaster where email=? and passWord=?
		Example<UserMaster> of = Example.of(u); // Example API is used for Dynamic query.
		List<UserMaster> all = userMgmtRepo.findAll(of);
		if(all.isEmpty()) {
			return false;
		}else {
			// In list as per the SQL query we will get only signle object if where condition is satisfy. 
			// then we can get that object using get() and 0 index.
			UserMaster userMaster = all.get(0);
			userMaster.setPassWord(activateAcc.getNewPassWord());
			userMaster.setAccountActiveStatus("Active");
			userMgmtRepo.save(userMaster);
			return true;
		}
	}

	@Override
	public List<User> getAllUsers() {
		List<UserMaster> list = userMgmtRepo.findAll();
		
		List<User> userList= new ArrayList<>();
		
		for(UserMaster oneUser: list) {
			User user=new User();
			// Copy one object properties to another object. if properties are same.
			BeanUtils.copyProperties(oneUser, user);
			userList.add(user);
		}	
		return userList;
	}

	@Override
	public User getUserById(Integer userId) {
		Optional<UserMaster> userById = userMgmtRepo.findById(userId);
		if(userById.isPresent()) {
			UserMaster userMaster = userById.get();
			User user=new User();
			BeanUtils.copyProperties(userMaster,user);
			return user;
		}
		return null;
	}

	@Override
	public User getUserByEmail(String email) {
		UserMaster userMaster= new UserMaster();
		userMaster.setEmail(email);
		
		Example<UserMaster> of = Example.of(userMaster);
		List<UserMaster> all = userMgmtRepo.findAll(of);
		if(all.isEmpty()) {
			return null;
		}else {
			UserMaster userMaster2 = all.get(0);
			User user=new User();
			BeanUtils.copyProperties(userMaster2,user);
			return user;
		}
	}

	@Override
	public boolean deleteUserById(Integer userId) {
		try {
			userMgmtRepo.deleteById(userId);
			return true;
		}catch(Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	@Override
	public boolean changeAccountStatus(Integer userId, String accStatus) {
		Optional<UserMaster> userById = userMgmtRepo.findById(userId);
		if(userById.isPresent()) {
			UserMaster userMaster = userById.get();
			userMaster.setAccountActiveStatus(accStatus);
			userMgmtRepo.save(userMaster);
			return true;
		}
		return false;
	}

	@Override
	public String login(Login login) {
		UserMaster userMaster= new UserMaster();
		userMaster.setEmail(login.getEmail());
		userMaster.setPassWord(login.getPassword());
		
		// select * from UserMaster where Email=? and Password=?
		Example<UserMaster> of = Example.of(userMaster);
		List<UserMaster> all = userMgmtRepo.findAll(of);
		if(all.isEmpty()) {
			return "Email and Password is Incorrect.";
		}else {
			UserMaster userMaster2 = all.get(0);
			if(userMaster2.getAccountActiveStatus().equals("Active")) {
				return "Login Successfull.";
			}else
			{
				return "Account is not Activated.";
			}
		}	
	}

	@Override
	public String forgotPwd(String email) {
		// We can create method in the Repo class and that method will give the result. 
		// other wise we can use example API for dynamic query.
		UserMaster userfindByEmail = userMgmtRepo.findUserByEmail(email);
		if(userfindByEmail == null) {
			return "Invalid Email ID";
		}
		// Send pwd to user through email
		String fileName="RECOVER-PWD-BODY";
		
		String emailBody = readEmailBody(userfindByEmail.getFullName(), userfindByEmail.getPassWord(), fileName);
		String subject="Forgot Password";
		boolean sendMail = emailUtil.sendMail(email, subject, emailBody);
		if(sendMail) {
			return "Password send to your resgistered email.";
		}
		
		return "Oops...!!";
	}

	private String generatePassword() {
		
		String upperAlphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
	    String lowerAlphabet = "abcdefghijklmnopqrstuvwxyz";
	    String numbers = "0123456789";
	    String alphaNumeric = upperAlphabet + lowerAlphabet + numbers;

	    StringBuilder sb = new StringBuilder();
	    Random random = new Random();
	    int length = 6;

	    for (int i = 0; i < length; i++) {
	        int index = random.nextInt(alphaNumeric.length());
	        char randomChar = alphaNumeric.charAt(index);
	        sb.append(randomChar);
	    }

	    return sb.toString();
	}
	
	private String readEmailBody(String fullName, String password, String fileName) {
		
		String mailBody=null;
		String url="";
		try {
			// reading character by character
			FileReader fileReader=new FileReader(fileName);
			// reading line by line
			BufferedReader bufferedReader=new BufferedReader(fileReader);
			StringBuffer stringBuffer=new StringBuffer();
		
			// reading 1st line
			String line=bufferedReader.readLine();
			// loop will break when there is no line to read means line == null
			while(line != null) {
				// append the line
				stringBuffer.append(line);
				// reading next line
				line=bufferedReader.readLine();
			}
			bufferedReader.close();
			// Once you're done appending, you need the final combined string as a String object.
			// .toString() is used at the end to get the final combined string.
		    mailBody = stringBuffer.toString();
			mailBody=mailBody.replace("{FULLNAME}", fullName);
			mailBody=mailBody.replace("{TEMP-PWD}", password);
			mailBody=mailBody.replace("{PWD}", password);
			mailBody=mailBody.replace("{URL}", url);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return mailBody;
	}
}
