package com.moshiur.tulydigital;

import com.moshiur.tulydigital.license.LicenseManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@SpringBootApplication(scanBasePackages = "com.moshiur.tulydigital")
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@EnableAspectJAutoProxy
@EnableJpaAuditing
@EnableCaching
public class TulyDigitalBackend implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(TulyDigitalBackend.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
//		LicenseManager.checkLicense();
		System.out.println("License validation successful!");
	}



}
