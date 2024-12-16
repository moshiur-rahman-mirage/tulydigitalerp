package com.moshiur.tulydigital;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

//@EnableAspectJAutoProxy
@SpringBootApplication(scanBasePackages = "com.moshiur.tulydigital")
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)

@EnableJpaAuditing
public class TulyDigitalBackend {

	public static void main(String[] args) {
		SpringApplication.run(TulyDigitalBackend.class, args);
	}

}
