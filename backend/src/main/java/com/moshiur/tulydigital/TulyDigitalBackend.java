package com.moshiur.tulydigital;

import com.moshiur.tulydigital.license.LicenseManager;
import com.moshiur.tulydigital.config.properties.LicenseProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

@SpringBootApplication(scanBasePackages = "com.moshiur.tulydigital")
@ConfigurationPropertiesScan("com.moshiur.tulydigital.config.properties")
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@EnableAspectJAutoProxy
@EnableJpaAuditing
@EnableCaching
public class TulyDigitalBackend implements CommandLineRunner {

	private final LicenseManager licenseManager;
    private final LicenseProperties licenseProperties;

    public TulyDigitalBackend(LicenseManager licenseManager, LicenseProperties licenseProperties) {
        this.licenseManager = licenseManager;
        this.licenseProperties = licenseProperties;
    }

    public static void main(String[] args) {
		SpringApplication.run(TulyDigitalBackend.class, args);
	}


	@Override
	public void run(String... args) throws Exception {
		licenseManager.checkLicense(licenseProperties.getProfile(), licenseProperties.getValidity());

	}






}
