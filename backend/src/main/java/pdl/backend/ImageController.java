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
import org.springframework.web.bind.annotation.RequestBody;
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

import javax.imageio.ImageIO;
import java.util.Date;

import java.awt.image.BufferedImage;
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

@RestController
public class ImageController {

  @Autowired
  private ObjectMapper mapper;

  private DBController dbController;

  private UserDBController userDbController;


  @Autowired
  public ImageController(DBController dbController, UserDBController userDbController) {
    this.dbController = dbController;
    this.userDbController = userDbController;
     try { 
      
      
      File directory = new File(dbController.getFolderPath());

      File[] files = directory.listFiles();

      for (int i = 0; i<files.length; i++) {
        if(files[i].isFile()){
          byte[] data = Files.readAllBytes(files[i].toPath());
          int index_type = files[i].getName().lastIndexOf(".");
          String type = files[i].getName().substring(index_type);
          if((type.equals(".png") || type.equals(".jpg") || type.equals(".jpeg"))){
            Image img = new Image(files[i].getName(), data);
            dbController.insertImage(img);
          }
        }
      }
    }
     catch (Exception e) {
      e.printStackTrace();
    }
  }

  @RequestMapping(value = "/images/{id}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE})
  public ResponseEntity<?> getImage(@PathVariable("id") long id, @RequestParam("token") String token) {
    Optional<Image> image = dbController.retrieve(id);
    System.out.println("token: " + token);
    if (image.isPresent()) {
      int index_type = image.get().getName().lastIndexOf(".") + 1;
      String type = image.get().getName().substring(index_type);
      String contentType = type.equalsIgnoreCase("png") ? MediaType.IMAGE_PNG_VALUE : MediaType.IMAGE_JPEG_VALUE;
      try {
        String username = userDbController.checkToken(token);
        String owner = image.get().getOwner();
        if(!username.equals(owner)  && !owner.equals("")){
          //on ajoute un watermark si l'utilisateur ne regarde pas ses propres images
          User user = userDbController.getUserInfo(image.get().getOwner());
          byte[] dataWater = image.get().addWatermark(user.getWatermark()); 
          return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType)).body(dataWater);
        }
        
          return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType)).body(image.get().getData());
        
        
      } catch (Exception e) {
        e.printStackTrace();
        return new ResponseEntity<>("null", HttpStatus.NO_CONTENT);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  }

@RequestMapping(value = "/unlock/{id}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE})
  public ResponseEntity<?> unlockImage(@PathVariable("id") long id, @RequestParam("token") String token) {
    Optional<Image> image = dbController.retrieve(id);

    if (image.isPresent()) {
      int index_type = image.get().getName().lastIndexOf(".") + 1;
      String type = image.get().getName().substring(index_type);
      String contentType = type.equalsIgnoreCase("png") ? MediaType.IMAGE_PNG_VALUE : MediaType.IMAGE_JPEG_VALUE;
      try {
        String username = userDbController.checkToken(token);
        if (username.equals("")) {
          return new ResponseEntity<>("Invalid session token", HttpStatus.BAD_REQUEST);
        }
        String owner = image.get().getOwner();
        if (username.equals(owner)) {
          return new ResponseEntity<>("Can't unlock this image, it's yours", HttpStatus.BAD_REQUEST);
        }
        // Ici on a pas besoin de faire de check normalement, on a déjà check au moment de vérifier le token de session
        User user = userDbController.getUserInfo(username);
        if (user.getCredit() < 10) {
          return new ResponseEntity<>("Credits balance too small", HttpStatus.BAD_REQUEST);
        }
        else {
          userDbController.updateCredits(username, -10);
          return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType)).body(image.get().getData());
        }

        
        
      } catch (Exception e) {
        e.printStackTrace();
        return new ResponseEntity<>("null", HttpStatus.NO_CONTENT);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  }
  // Nouvelle requête que l'on a ajouté pour les besoins du frontend
  @RequestMapping(value = "/images/{id}/metadata", method = RequestMethod.GET, produces = "application/json")
  public ArrayNode getImageMetadata(@PathVariable("id") long id) {

    Optional<Image> img = dbController.retrieve(id);
      ArrayNode nodes = mapper.createArrayNode();

    if (img.isPresent()) {
      Image image = img.get();
      ObjectNode objectNode = mapper.createObjectNode();
      objectNode.put("id", image.getId());
      objectNode.put("name", image.getName());
      objectNode.put("owner", image.getOwner());
      int index_type = image.getName().lastIndexOf(".") + 1;
      String type = image.getName().substring(index_type);
      MediaType mediaType = MediaType.IMAGE_JPEG;
      if(type.equals("png")){
        mediaType = MediaType.IMAGE_PNG;
      }
      objectNode.put("type", mediaType.toString());
      String size = image.getWidth() + "*" + image.getHeight();
      objectNode.put("size", size);
      objectNode.put("weight", image.getWeight());
      nodes.add(objectNode);
    }    
    return nodes;

  }

  @RequestMapping(value = "/images/{id}", method = RequestMethod.DELETE)
  public ResponseEntity<?> deleteImage(@PathVariable("id") long id, @RequestParam("token") String token) {
    Optional<Image> image = dbController.retrieve(id);
    if(token == null){
      return new ResponseEntity<>("You are not log", HttpStatus.UNAUTHORIZED);
    }

    if(!userDbController.checkToken(token).equals(image.get().getOwner())){
      return new ResponseEntity<>("You can only delete your own image", HttpStatus.UNAUTHORIZED);
    }

    if (image.isPresent()) {
      dbController.delete(image.get());
      return new ResponseEntity<>("Image id=" + id + " deleted.", HttpStatus.OK);
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  }

  

  @RequestMapping(value = "/images", method = RequestMethod.POST)
  public ResponseEntity<?> addImage(@RequestParam("file") MultipartFile file, @RequestParam("token") String token, RedirectAttributes redirectAttributes) {
    // check token is valid 
    String owner = userDbController.checkToken(token);
    if(owner == null){
      return new ResponseEntity<>("Invalid session token provided", HttpStatus.UNAUTHORIZED);
    }
    if (owner.equals("")) {
      return new ResponseEntity<>("Invalid session token provided", HttpStatus.UNAUTHORIZED);
    }
    String contentType = file.getContentType();
    if (!contentType.equals(MediaType.IMAGE_JPEG.toString()) && !contentType.equals(MediaType.IMAGE_PNG.toString())) {
      return new ResponseEntity<>("Only JPEG/PNG file format supported", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }
    String fileOriginalName =file.getOriginalFilename();
    if (fileOriginalName.contains("@") || fileOriginalName.contains("#")) {
        return new ResponseEntity<>("Incompatible file name, names shouldnt contain '@' or '#'", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }
    try {
       InputStream is = new ByteArrayInputStream(file.getBytes());
      BufferedImage buffImg = ImageIO.read(is);
      Planar<GrayF32> imageRgb =  ConvertBufferedImage.convertFromPlanar(buffImg, null, true, GrayF32.class);
      if (imageRgb.getNumBands() != 3) {
      return new ResponseEntity<>("Only images with 3 bands are supported", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
      }
      dbController.create(new Image(file.getOriginalFilename(), file.getBytes(), owner));
      userDbController.updateCredits(owner, 5);
    } catch (IOException e) {
      return new ResponseEntity<>("Failure to read file", HttpStatus.NO_CONTENT);
    }
    return new ResponseEntity<>("Image uploaded", HttpStatus.OK);
  }

  @RequestMapping(value = "/images", method = RequestMethod.GET, produces = "application/json")
  @ResponseBody
  public ArrayNode getImageList() {
    List<Image> images = dbController.retrieveAll();
    ArrayNode nodes = mapper.createArrayNode();
    for (Image image : images) {
      ObjectNode objectNode = mapper.createObjectNode();

      //id
      objectNode.put("id", image.getId());

      //name
      objectNode.put("name", image.getName());

      objectNode.put("owner", image.getOwner());

      //type
      int index_type = image.getName().lastIndexOf(".") + 1;
      String type = image.getName().substring(index_type);
      MediaType mediaType = MediaType.IMAGE_JPEG;
      if(type.equals("png")){
        mediaType = MediaType.IMAGE_PNG;
      }
      objectNode.put("type", mediaType.toString());

      //size
      String size = image.getWidth() + "*" + image.getHeight();
      objectNode.put("size", size);

      //weight
      objectNode.put("weight", image.getWeight());
      nodes.add(objectNode);
    }
    return nodes;
  }
  
  @RequestMapping(value = "/images/{id}/similar", method = RequestMethod.GET, produces = "application/json")
  @ResponseBody
  public ResponseEntity<?> getSimilarImageList(@PathVariable("id") long id, @RequestParam int n, 
                                               @RequestParam  String descr) {

    Optional<Image> optionalImage = dbController.retrieve(id);
    if (!optionalImage.isPresent()) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    Image img = optionalImage.get();
    if(!(descr.equals("2D") || descr.equals("3D"))){
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    List<Image> images = dbController.getSimilar(img, n, descr);
    ArrayNode nodes = mapper.createArrayNode();
    for (Image image : images) {
      ObjectNode objectNode = mapper.createObjectNode();
      
      //id
      objectNode.put("id", image.getId());
      objectNode.put("owner", image.getOwner());

      //name
      objectNode.put("name", image.getName());

      //type
      int index_type = image.getName().lastIndexOf(".") + 1;
      String type = image.getName().substring(index_type);
      MediaType mediaType = MediaType.IMAGE_JPEG;
      if(type.equals("png")){
        mediaType = MediaType.IMAGE_PNG;
      }
      objectNode.put("type", mediaType.toString());

      //size
      String size = image.getWidth() + "*" + image.getHeight();
      objectNode.put("size", size);

      //weight
      objectNode.put("weight", image.getWeight());
      
      //similarity score
      objectNode.put("score", image.getSimilarityScore());
      nodes.add(objectNode);
    }
    return new ResponseEntity<ArrayNode>(nodes, HttpStatus.OK);
  }

  @RequestMapping(value = "/images/user/{user}", method = RequestMethod.GET, produces = "application/json")
  @ResponseBody
  public ArrayNode getUserImageList(@PathVariable("user") String username){
    System.out.println(username);
    List<Image> images = dbController.retrieveUserImages(username);
    ArrayNode nodes = mapper.createArrayNode();
    for (Image image : images) {
      ObjectNode objectNode = mapper.createObjectNode();

      //id
      objectNode.put("id", image.getId());

      //name
      objectNode.put("name", image.getName());

      //type
      int index_type = image.getName().lastIndexOf(".") + 1;
      String type = image.getName().substring(index_type);
      MediaType mediaType = MediaType.IMAGE_JPEG;
      if(type.equals("png")){
        mediaType = MediaType.IMAGE_PNG;
      }
      objectNode.put("type", mediaType.toString());

      //size
      String size = image.getWidth() + "*" + image.getHeight();
      objectNode.put("size", size);

      //weight
      objectNode.put("weight", image.getWeight());
      nodes.add(objectNode);
    }
    return nodes;
  }
}
