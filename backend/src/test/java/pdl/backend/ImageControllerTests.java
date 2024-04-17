package pdl.backend;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;


import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class ImageControllerTests {

	@Autowired
	private MockMvc mockMvc;
	
	@MockBean
    private UserDBController userDbController;

    private static String token = "testToken";

    @BeforeEach
	public void setup() throws Exception{
		// reset Image class static counter
		ReflectionTestUtils.setField(Image.class, "count", Long.valueOf(0));
}

	@Test
	@Order(14)
    public void testImageDirectoryExists() {
        String directoryPath = "./src/main/resources/images/";
        Path directory = Paths.get(directoryPath);

        assertTrue(Files.exists(directory) && Files.isDirectory(directory),
                "The directory " + directoryPath + " should exist.");
    }

	@Test
	@Order(15)
	public void getImageListShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/images")).andDo(print()).andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	@Order(16)
	public void getImageMetadataShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/images/0/metadata")).andDo(print()).andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	@Order(17)
	public void getImageSimilarListShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/images/0/similar?n=1&descr=2D")).andDo(print()).andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	@Order(18)
	public void getImageSimilarListShouldReturnBadRequest() throws Exception {
		this.mockMvc.perform(get("/images/0/similar?n=1&descr=4D")).andDo(print())
			.andExpect(status().isBadRequest());
	}

	@Test
	@Order(19)
	public void getImageSimilarListShouldReturnNotFound() throws Exception {
		this.mockMvc.perform(get("/images/999/similar?n=1&descr=2D")).andDo(print())
			.andExpect(status().isNotFound());
	}

	@Test
	@Order(20)
	public void getImageShouldReturnNotFound() throws Exception {
		this.mockMvc.perform(get("/images/999").param("token", token)).andDo(print()).andExpect(status().isNotFound());
	}

	@Test
	@Order(21)
	public void getImageShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/images/0").param("token", token)).andExpect(status().isOk());
	}

	@Test
	@Order(22)
	public void createImageShouldReturnSuccess() throws Exception {
		when(userDbController.login("test18121815446541515647", "test")).thenReturn(token);
		final ClassPathResource imgFile = new ClassPathResource("test.jpg");
		MockMultipartFile multipartFile = new MockMultipartFile("file", "test.jpg", "image/jpeg", imgFile.getInputStream());
		this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images").file(multipartFile).param("token", token)).andDo(print())
				.andExpect(status().isOk());
	}

	@Test
	@Order(23)
	public void createImageShouldReturnUnsupportedMediaType() throws Exception {
		when(userDbController.login("test18121815446541515647", "test")).thenReturn(token);
		MockMultipartFile multipartFile = new MockMultipartFile("file", "test.jpg", "text/plain", "Test".getBytes());
		this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images").file(multipartFile).param("token", token)).andDo(print())
				.andExpect(status().isUnsupportedMediaType());
	}

	@Test
	@Order(24)
	public void createImageGrayShouldReturnUnsupportedMediaType() throws Exception {
		final ClassPathResource imgFile = new ClassPathResource("gray.jpg");
		MockMultipartFile multipartFile = new MockMultipartFile("file", "gray.jpg", "image/jpeg", imgFile.getInputStream());
		this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images").file(multipartFile)).andDo(print())
				.andExpect(status().isUnsupportedMediaType());
	}

	@Test
	@Order(25)
	public void deleteImagesShouldReturnMethodNotAllowed() throws Exception {
	this.mockMvc.perform(delete("/images")).andDo(print()).andExpect(status().isMethodNotAllowed());
	}

	@Test
	@Order(26)
	public void deleteImageShouldReturnNotFound() throws Exception {
		this.mockMvc.perform(delete("/images/999")).andDo(print()).andExpect(status().isNotFound());
	}

	@Test
	@Order(27)
	public void deleteImageShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(delete("/images/0").param("token", token)).andDo(print()).andExpect(status().isOk());
	}
}
