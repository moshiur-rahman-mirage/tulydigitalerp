package com.moshiur.tulydigital;

import com.moshiur.tulydigital.license.LicenseManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

@SpringBootApplication(scanBasePackages = "com.moshiur.tulydigital")
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@EnableAspectJAutoProxy
@EnableJpaAuditing
@EnableCaching
public class TulyDigitalBackend implements CommandLineRunner {

	@Value("${spring.profiles.active}")
	private String profile;



	public static void main(String[] args) {
		SpringApplication.run(TulyDigitalBackend.class, args);
	}


	@Override
	public void run(String... args) throws Exception {
		if (profile.equals("prod")) {
			LicenseManager.checkLicense();

		} else {
			System.out.println("License validation skipped (non-prod profile).");
		}
	}






}
