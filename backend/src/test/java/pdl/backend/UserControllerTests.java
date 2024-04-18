package pdl.backend;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.ProcessBuilder.Redirect;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import static org.mockito.Mockito.when;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import static org.mockito.Mockito.doThrow;


@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class UserControllerTests {
    
    @Autowired
	private MockMvc mockMvc;

    @MockBean
    private UserDBController userDBController;

    String username = "test18121815446541515647";
    String admin = "Admin";
    String password = "test";
    
    @Test
    @Order(1)
    public void testRegisterAsGuestShouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/register")
        .param("username", "Guest")
        .param("password", "Guestpassword"))
        .andExpect(status().isBadRequest());
    }

    @Test
    @Order(2)
    public void testRegisterShouldReturnSuccess() throws Exception{
        this.mockMvc.perform(post("/register")
        .param("username", username).param("password", password))
        .andDo(print()).andExpect(status().isOk());
    }

    @Test
    @Order(3)
    public void testRegisterShouldReturnBadRequest() throws Exception{
        doThrow(new Exception()).when(userDBController).add_user(admin, admin);
        this.mockMvc.perform(post("/register")
        .param("username", admin).param("password", admin))
        .andDo(print()).andExpect(status().isBadRequest());
    }


    @Test
    @Order(4)
    public void testLoginShouldReturnUnauthorized() throws Exception{
        this.mockMvc.perform(post("/login")
        .param("username", admin).param("password", "wrongpassword"))
        .andDo(print()).andExpect(status().isUnauthorized());
    }

    @Test
    @Order(5)
    public void testLoginShouldReturnSuccess() throws Exception{
        mockMvc.perform(post("/login")
            .param("username", username)
            .param("password", "test"))
            .andDo(print())
            .andExpect(status().isOk());
    }


    @Test
    @Order(6)
    public void testCheckTokenShouldReturnUnauthorized() throws Exception{
        this.mockMvc.perform(get("/checktoken").param("token", "wrongtoken"))
        .andDo(print()).andExpect(status().isUnauthorized());
    }

    @Test
    @Order(7)
    public void testCheckTokenShouldReturnSuccess() throws Exception{
        String token = "Admin";
        when(userDBController.checkToken(token)).thenReturn(admin);
        mockMvc.perform(get("/checktoken").param("token", token))
            .andExpect(status().isOk()) // Vérifie que la réponse a un statut OK (200)
            .andExpect(content().string(admin));
    }

    @Test
    @Order(8)
    public void testUserInfosShouldReturnSuccess() throws Exception{
        when(userDBController.getUserInfo(admin)).thenReturn(new User(admin, "", "Admin", 9999));
        this.mockMvc.perform(get("/userinfos/Admin"))
        .andDo(print()).andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json("{\"username\":\"Admin\",\"timestamp_creation\":\"\",\"watermark\":\"Admin\",\"credits\":9999}"));
;
    }

    @Test
    @Order(9)
    public void testUserInfosShouldReturnNotFound() throws Exception{
        this.mockMvc.perform(get("/userinfos/unknown21815446541515647"))
        .andDo(print()).andExpect(status().isNotFound());
    }

    @Test
    @Order(10)
    public void testUserListShouldReturnSuccess() throws Exception{
        this.mockMvc.perform(get("/userinfos"))
        .andDo(print()).andExpect(status().isOk());
    }

    @Test
    @Order(11)
    public void testSetWatermarkShouldReturnSuccess() throws Exception{
        String token = "Admin";
        when(userDBController.checkToken(token)).thenReturn(admin);
        this.mockMvc.perform(post("/setwatermark/"+admin)
        .param("watermark", "new_watermark").param("token", token))
        .andDo(print()).andExpect(status().isOk());
    }

    @Test
    @Order(12)
    public void testSetWatermarkShouldReturnUnauthorized() throws Exception{
        String invalidToken = "invalid_token";
        when(userDBController.checkToken(invalidToken)).thenReturn("");

        this.mockMvc.perform(post("/setwatermark/"+admin)
        .param("watermark", "test").param("token", invalidToken))
        .andDo(print()).andExpect(status().isUnauthorized());
    }

    @Test
    @Order(13)
    public void testSetWatermarkShouldReturnNotFound() throws Exception{
        this.mockMvc.perform(post("/setwatermark/un99815999kno917851299wn991752159")
        .param("watermark", "test").param("token", "no_token"))
        .andDo(print()).andExpect(status().isNotFound());
    }
}
