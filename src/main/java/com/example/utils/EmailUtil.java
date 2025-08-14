package com.example.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.internet.MimeMessage;

@Component
public class EmailUtil {

	@Autowired
	private JavaMailSender javaMailSender;
	
	public boolean sendMail(String to, String subject, String body) {
		
		boolean isMailSend=false;
		try {
			
			//Step-1 :: createMimeMessage
			MimeMessage mimeMessage = javaMailSender.createMimeMessage();
			//Step-2 :: create helper
			MimeMessageHelper helper= new MimeMessageHelper(mimeMessage);
			
			//Step-3 :: set to content
			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(body, true);
			
			//step-4 :: append to the mimeMessage
			javaMailSender.send(mimeMessage);
			
			isMailSend=true;
			
		}catch(Exception e) {
			e.printStackTrace();
		}
		
		return isMailSend;
	}
	
}
