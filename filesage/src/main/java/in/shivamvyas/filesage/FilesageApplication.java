package in.shivamvyas.filesage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FilesageApplication {

	public static void main(String[] args) {
		SpringApplication.run(FilesageApplication.class, args);
	}

}
