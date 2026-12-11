package in.shivamvyas.filesage;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "filesage.openai.api-key=test-dummy")
class FilesageApplicationTests {

	@Test
	void contextLoads() {
	}

}
