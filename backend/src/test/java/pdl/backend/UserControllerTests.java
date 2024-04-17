package pdl.backend;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import static org.mockito.Mockito.when;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;

import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class UserControllerTests {
    
    @Autowired
	private MockMvc mockMvc;

    @MockBean
    private UserDBController userDbController;

    String token = "test_token";
    String username = "test18121815446541515647";
    String forbiden_username = "interdit";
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
        .param("username", username).param("password", "test"))
        .andDo(print()).andExpect(status().isOk());
    }

    @Test
    @Order(3)
    public void testRegisterShouldReturnBadRequest() throws Exception{
        this.mockMvc.perform(post("/register")
        .param("username", "").param("password", "test"))
        .andDo(print()).andExpect(status().isBadRequest());
    }


    @Test
    @Order(4)
    public void testLoginShouldReturnUnauthorized() throws Exception{
        this.mockMvc.perform(post("/login")
        .param("username", "badusernametryingtologin").param("password", "wrongpassword"))
        .andDo(print()).andExpect(status().isUnauthorized());
    }

    @Test
    @Order(5)
    public void testLoginShouldReturnSuccess() throws Exception{
        when(userDbController.login(username, password)).thenReturn(token);
        this.mockMvc.perform(post("/login")
        .param("username", username).param("password", "test"))
        .andDo(print()).andExpect(status().isOk()).andExpect(content().string(token));;
        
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
        this.mockMvc.perform(get("/checktoken").param("token", token))
        .andDo(print()).andExpect(status().isOk());
    }

    @Test
    @Order(8)
    public void testUserInfosShouldReturnSuccess() throws Exception{
        this.mockMvc.perform(get("/userinfos/test18121815446541515647"))
        .andDo(print()).andExpect(status().isOk());
    }

    @Test
    @Order(9)
    public void testUserInfosShouldReturnNotFound() throws Exception{
        this.mockMvc.perform(get("/userinfos/"+forbiden_username))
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
        this.mockMvc.perform(MockMvcRequestBuilders.post("/setwatermark/"+username)
        .param("watermark", "test").param("token", token))
        .andDo(print()).andExpect(status().isOk());
    }

    @Test
    @Order(12)
    public void testSetWatermarkShouldReturnUnauthorized() throws Exception{
        this.mockMvc.perform(post("/setwatermark/")
        .param("watermark", "test").param("token", token))
        .andDo(print()).andExpect(status().isUnauthorized());
    }

    @Test
    @Order(13)
    public void testSetWatermarkShouldReturnNotFound() throws Exception{
        this.mockMvc.perform(post("/setwatermark/un99815999kno917851299wn991752159")
        .param("watermark", "test").param("token", "no_token"))
        .andDo(print()).andExpect(status().isNotFound());
    }

    @Test
    @Order(29)
    public void testDeleteUserShouldReturnNotFound() throws Exception{
        this.mockMvc.perform(delete("/delete").param("token", "badtoken"))
        .andDo(print()).andExpect(status().isNotFound());
    }

    @Test
    @Order(30)
    public void testDeleteUserShouldReturnSuccess() throws Exception{
        this.mockMvc.perform(delete("/delete/").param("token", token))
        .andDo(print()).andExpect(status().isOk());
    }

   
}
