package br.edu.ifs.academico.gerenciamentoMilhas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

//Para usar sem bando de dado (exclude = { DataSourceAutoConfiguration.class })
@SpringBootApplication
public class GerenciamentoMilhasApplication implements WebMvcConfigurer {

	public static void main(String[] args) {
		SpringApplication.run(GerenciamentoMilhasApplication.class, args);
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/uploads/**")
				.addResourceLocations("file:uploads/");
	}

}