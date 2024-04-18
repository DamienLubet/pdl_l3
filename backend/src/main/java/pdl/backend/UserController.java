package pdl.backend;

import java.util.List;
import java.util.Optional;

import javax.print.attribute.standard.Media;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.util.JSONPObject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.io.image.UtilImageIO;
import boofcv.struct.image.GrayU8;
import boofcv.struct.image.GrayF32;
import boofcv.struct.image.Planar;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.util.Date;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.io.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
public class UserController {
    private UserDBController userDbController;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    public UserController(UserDBController userDbController) {
        this.userDbController = userDbController;
        
        //create an admin account when we create the user controller
        if(userDbController.retrieveAll().size() == 0){
            try{
                userDbController.admin("Admin", "Admin");
            } catch(Exception e){
                System.out.println("Admin already exists");
            }
        }
    }

    @RequestMapping(value="/checktoken", method=RequestMethod.GET)
    public ResponseEntity<?> checktoken(@RequestParam("token") String token, RedirectAttributes redirectAttributes) {
        //récupère l'utilisateur associé à un utilisateur
        try{
        String name = userDbController.checkToken(token);
        if (name.equals("")) {
          return new ResponseEntity<>("This token is not correct", HttpStatus.UNAUTHORIZED);
        }
        return new ResponseEntity<>(name, HttpStatus.OK);

        } catch(Exception e){
            return new ResponseEntity<>("This token is not correct", HttpStatus.UNAUTHORIZED);
        }
    }

    @RequestMapping( value="/login", method=RequestMethod.POST)
    public ResponseEntity<?> login(@RequestParam("username") String username, @RequestParam("password") String password, RedirectAttributes redirectAttributes) {
        if(username.equals("Admin")){
            return new ResponseEntity<>("You can't log as an admin", HttpStatus.UNAUTHORIZED);
        }
        String token = null;
        try{
        token = userDbController.login(username, password);
        } catch(Exception e){
            return new ResponseEntity<>("Login failed, the password is incorrect", HttpStatus.UNAUTHORIZED);
        }
        return new ResponseEntity<>(token, HttpStatus.OK);
    }

    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public ResponseEntity<?> register(@RequestParam("username") String username, @RequestParam("password") String password, RedirectAttributes redirectAttributes) {
       if (username.equals("Guest") || username.equals("")) {
            return new ResponseEntity<>("Guest is a special username that you can't take", HttpStatus.BAD_REQUEST);
       }

       try{
        userDbController.add_user(username, password);
        return new ResponseEntity<>("User registered successfully", HttpStatus.OK);
       }catch(Exception e){
        return new ResponseEntity<>("Username already taken", HttpStatus.BAD_REQUEST);
       }
    }

    @RequestMapping(value="/userinfos/{user}", method=RequestMethod.GET, produces = "application/json")
    public ResponseEntity<?> userinfos(@PathVariable("user") String user, RedirectAttributes redirectAttributes) {
        try{
        User userInfos = userDbController.getUserInfo(user);
        ObjectNode objectNode = mapper.createObjectNode();
        objectNode.put("username", userInfos.getUsername());
        objectNode.put("timestamp_creation", userInfos.getTimestampCreation());
        objectNode.put("watermark", userInfos.getWatermark());
        objectNode.put("credits", userInfos.getCredit());
        return new ResponseEntity<ObjectNode>(objectNode, HttpStatus.OK);


        } catch(Exception e){
            return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
        }
    }

    @RequestMapping(value = "/userinfos", method = RequestMethod.GET, produces = "application/json")
    @ResponseBody
    public ArrayNode getUserList() {
        List<User> users = userDbController.retrieveAll();
        ArrayNode nodes = mapper.createArrayNode();
        for (User user : users) {
            ObjectNode objectNode = mapper.createObjectNode();
            objectNode.put("username", user.getUsername());
            objectNode.put("timestamp_creation", user.getTimestampCreation());
            objectNode.put("watermark", user.getWatermark());
            objectNode.put("credits", user.getCredit());
            nodes.add(objectNode);
        }
        return nodes;
    }

    @RequestMapping(value="/setwatermark/{user}", method=RequestMethod.POST)
    public ResponseEntity<?> setWatermark(@PathVariable("user") String user, @RequestParam("watermark") String watermark, @RequestParam("token") String token) {
        //L'utilisateur peut modifier le watermark que verront les autres utilisateurs sur ses images
        try{
            String userFromToken = userDbController.checkToken(token);
            if (userFromToken.equals("") || !userFromToken.equals(user)) {
                return new ResponseEntity<>("Invalid session token", HttpStatus.UNAUTHORIZED);
            }
            userDbController.setWatermark(user, watermark);
            return new ResponseEntity<>("Watermark successfuly modified", HttpStatus.OK);
        } catch (Exception e){
        return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
        }
    }
    

    @RequestMapping(value="/delete", method=RequestMethod.DELETE)
    public ResponseEntity<?> delete(@RequestParam("token") String token) {
        try{
            String user = userDbController.checkToken(token);
            System.out.println("delete user :" + user);
            if(user.equals("")){
                return new ResponseEntity<>("Invalid session token", HttpStatus.NOT_FOUND);
            }
            userDbController.delete(user);
            return new ResponseEntity<>("User Account is deleted", HttpStatus.OK);
        } catch (Exception e){
        return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
        }
    }
    
}
