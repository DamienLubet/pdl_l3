package pdl.backend;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

import java.util.Map;
import java.util.Random;
import java.util.Date;
import java.util.Optional;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.io.File;
import java.io.FileOutputStream;

import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.EmptyResultDataAccessException;

@Repository
public class UserDBController implements InitializingBean {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Value("${token.expiration_duration.hours}")
  int expiration_duration;  // Le nombre d'heures avant qu'un token de session ne soit plus valable


  @Override
  public void afterPropertiesSet() throws Exception {
    // Create table
    jdbcTemplate
        .execute(
            "CREATE TABLE IF NOT EXISTS utilisateurs_images (name VARCHAR(30) NOT NULL UNIQUE PRIMARY KEY, password VARCHAR(64), salt VARCHAR(32), timestamp_creation VARCHAR(30), credits INT NOT NULL, session_token VARCHAR(32), timestamp_session VARCHAR(30), watermark VARCHAR(15))");
  }

 private String generateSalt() {
    Random rand = new Random();
    // On choisit aléatoirement la longueur du salt, entre 16 et 32
    int length = rand.nextInt(17) + 16;
    String res = "";
    for (int i = 0; i<length; i++) {
      // On choisit aléatoirement entre lettre min, lettre maj, ou chiffre
      int type_of_char = rand.nextInt(3);
      switch (type_of_char){
        // Lettre min
        case 0:
          res += (char) (rand.nextInt(122-97 +1) + 97);
          break;
        //Lettre maj
        case 1:
          res += (char) (rand.nextInt(90-65 +1) + 65);
          break;
        case 2:
          res += (char) (rand.nextInt(57 - 48 +1 ) + 48);
          break;

      }
    }
    return res;
 }

private String byte_array_to_hex_string(byte[] input) {
        StringBuffer hexString = new StringBuffer();

        for (int i = 0;i<input.length;i++) {
          hexString.append(Integer.toHexString(0xFF & input[i]));
        }
        return hexString.toString();
}

 private String hashString(String input) throws Exception {
        
           MessageDigest digest = MessageDigest.getInstance("SHA-256");
          byte[] encodedHash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
          return(byte_array_to_hex_string(encodedHash));
        
 }

  public void admin(String username, String password) throws Exception{
    // On vérifie que le nom d'utilisateur est bien "Admin"
    if (!username.equals("Admin")) {
      throw new Exception("You can't log as an admin");
    }
    // On vérifie que le mot de passe est bien "Admin"
    if (!password.equals("Admin")) {
      throw new Exception("You can't log as an admin");
    }
    String salt = "Admin";
    String token = "Admin";
    jdbcTemplate.update("INSERT INTO utilisateurs_images VALUES (?, ?, ?, ?, ?, ?, ?, ?)", username, password, salt, new Date().getTime(), 99999999, token, new Date().getTime(), "Admin");
  }

  // Méthode pour register un nouvel utilisateur. Le champ name est UNIQUE, donc on a pas besoin de vérifier qu'il n'est pas déjà pris
  // L'insertion lève une exception si le nom était déjà pris
  public void add_user(String username, String password) throws Exception {
    // On génère un salt random
    String salt = generateSalt();
    // On hash le string salt+password
    String hash = hashString(salt+password);

    jdbcTemplate.update("INSERT INTO utilisateurs_images VALUES (?, ?, ?, ?, ?)", username, hash, salt, new Date().getTime(), 0); 
  }

  public String login(String username, String password) throws Exception {
    // Vérifier que le password correspond bien à l'username 
    String bddPassword = jdbcTemplate.queryForObject("SELECT password FROM utilisateurs_images WHERE name = ?", String.class, username);
    String bddSalt = jdbcTemplate.queryForObject("SELECT salt  FROM utilisateurs_images WHERE name = ?", String.class, username);

    // On hash l'input avec le salt présent dans la base données, pour comparer ce qu'on obtient au hash présent dans la base de données
    String hash_input = hashString(bddSalt + password);
    if (!bddPassword.equals(hash_input)) {
      System.out.println("Le login a échoué, le mot de passe fourni ne correspond pas à celui dans la base de données");
      throw new Exception("invalid password");
    }
    
    // Le password correspond bien, on génére un token de session, on le stocke dans la base de données, et on le renvoie
    String tokenSession = generateToken();
    // Peu probable, mais on vérifie que le token n'est pas déjà utilisé.
    while (jdbcTemplate.queryForObject("SELECT COUNT(*) FROM utilisateurs_images WHERE session_token = ?", Integer.class, tokenSession) != 0) {
      System.out.println("Le token généré était déjà utilisé, on en génère un nouveau");
      tokenSession = generateToken();
    }

    // On stocke le token de session et on le renvoie
    // On stocke également la date à laquelle ce token a été créé pour pouvoir déterminer quand il est expiré
    jdbcTemplate.update("UPDATE utilisateurs_images SET session_token = ?, timestamp_session = ? WHERE name = ?", 
                        tokenSession, new Date().getTime(), username);
   
   return tokenSession;
  }
  
  private String generateToken() {
  // On génére un UUID, en utilisant la classe de java.util.
  // C'est un String de 32 caractères (une fois que l'on a enlevé les séparateurs '-')
  UUID uuid = UUID.randomUUID();
   String uuidAsString = uuid.toString().replace("-", "");
   return uuidAsString;
  }

  // Méthode appelée lorsqu'un utilisateur fait une requête, pour vérifier que le token correspond bien à un utilisateur,
  // et déterminer l'utilisateur en question
  public String checkToken(String tokenSession) {
    String sqlRequest ="SELECT name, timestamp_session FROM utilisateurs_images WHERE session_token = '" + tokenSession + "'";
    try {
      return jdbcTemplate
          .queryForObject(sqlRequest, (rs, rowNum) -> {
            String name = rs.getString("name");
            String timestamp_session = rs.getString("timestamp_session");
            long timestamp_now = new Date().getTime();
            long time_elapsed = timestamp_now - (Long.parseLong(timestamp_session));
            long hours_elapsed = time_elapsed / 1000 / 60/ 60;
            if (hours_elapsed > expiration_duration) {
              // Le token n'est plus considéré comme valide, il est expiré, donc ce check de token échoue
              return "";
            }
            return name;

          });
    }
    catch (Exception e) {
      return "";
    }
  }

  public User getUserInfo(String username) throws Exception {
    String sqlRequest = "SELECT name, timestamp_creation, credits, watermark FROM utilisateurs_images WHERE name = '" + username + "'";
    return jdbcTemplate.queryForObject(sqlRequest, (rs, rowNum) -> {
      String name = rs.getString("name");
      String timestamp_creation = rs.getString("timestamp_creation");
      int credits = rs.getInt("credits");
      String watermark = rs.getString("watermark");
      return new User(name, timestamp_creation, watermark, credits);
    });
  }

  public List<User> retrieveAll() {
    try {
      String sqlRequest = "SELECT name, timestamp_creation, credits, watermark FROM utilisateurs_images";
      List<User> userList = jdbcTemplate
          .query(sqlRequest, (rs, rowNum) -> {
            String name = rs.getString("name");
            String timestamp_creation = rs.getString("timestamp_creation");
            int credits = rs.getInt("credits");
            String watermark = rs.getString("watermark");
            return new User(name, timestamp_creation, watermark, credits);

          });
      return userList;
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
  }

  public void setWatermark(String username, String watermark) throws Exception {
    jdbcTemplate.update("UPDATE utilisateurs_images SET watermark = ? WHERE name = ?", 
                        watermark, username);
  }

  public void updateCredits(String username, int value){
    //récupère le nombre de crédits de l'utilisateur pour l'incrémenter
    String sqlRequest = "SELECT credits FROM utilisateurs_images WHERE name = ?";
    int credits = jdbcTemplate.queryForObject(sqlRequest, Integer.class, username);
    credits += value;
    
    //mets à jour la DB avec la nouvelle valeur
    String sqlUpdate = "UPDATE utilisateurs_images SET credits = ? WHERE name = ?";
    jdbcTemplate.update(sqlUpdate, credits, username);
  }

  public void delete(final String user) throws Exception{
    String sqlRequest = "DELETE FROM utilisateurs_images WHERE name = ?";
    jdbcTemplate.update(sqlRequest, user);
  }
}


