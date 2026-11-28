package in.shivamvyas.filesage;

import org.springframework.boot.SpringApplication;

public class TestFilesageApplication {

	public static void main(String[] args) {
		SpringApplication.from(FilesageApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
