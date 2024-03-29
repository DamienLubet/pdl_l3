package pdl.backend;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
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
public class DBController implements InitializingBean {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Value("${folder.path}")
  String folderPath;  //Chemin du dossier d'images


  @Override
  public void afterPropertiesSet() throws Exception {
    // Drop table
    jdbcTemplate.execute("DROP TABLE IF EXISTS images");

    // Create table
    jdbcTemplate
        .execute(
            "CREATE TABLE IF NOT EXISTS images (id INT PRIMARY KEY,timestamp VARCHAR(30), name VARCHAR(40), histogram2D vector(12120), histogram3D vector(15625), weight INT, width INT, height INT, owner VARCHAR(30))");
  }

  public void insertImage(Image img) throws Exception {
    // Insert rows
    // Pour pouvoir gérer plusieurs images avec le même nom, une image de nom name
    // sera stockée sur le serveur dans le fichier timestamp#name
    jdbcTemplate.update("INSERT INTO images VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)", img.getId(), img.getTimestamp(),
        img.getName(),
        img.getHistogram2D(), img.getHistogram3D(), img.getWeight(), img.getWidth(),
        img.getHeight(), img.getOwner());
  }

  private byte[] readData(String fileName, String timestamp, String owner) {
    String path = folderPath;
    // On ajoute le nom de l'owner en préfixe de l'image pour trouver le fichier
    // Sauf si il n'y a pas d'owner, auquel cas il n'y a pas de préfixe dans le nom de l'image
    // Si il y a un owner, il y a aussi un timestamp (car l'image a été ajoutée par un utilisateur)
    // Seules les images présentes initialement n'ont ni owner ni timestamp
    if (owner.equals("")) {
      path = path + fileName;
    }
    else {
      path += owner + "@" + timestamp + "#" + fileName;
    }
    File imgFile = new File(path);

    byte[] fileContent = null;
    try {
        fileContent = Files.readAllBytes(imgFile.toPath());
    } catch (IOException e) {
        e.printStackTrace();
    }
    return fileContent;
    
  }

  public Optional<Image> retrieve(final long id) {
    try {
      String sqlRequest = "SELECT timestamp, name, histogram2D, histogram3D, weight, width, height, owner FROM images WHERE id = "
          + id;
      Image img = jdbcTemplate
          .queryForObject(sqlRequest, (rs, rowNum) -> {
            String name = rs.getString("name");
            int weight = rs.getInt("weight");
            int width = rs.getInt("width");
            int height = rs.getInt("height");
            String timestamp = rs.getString("timestamp");
            String owner = rs.getString("owner");
            byte[] data = this.readData(name, timestamp, owner);
            Image image = new Image(id, name, weight, width, height, data, Long.valueOf(-1), owner);
            image.setTimestamp(Long.valueOf(timestamp));
            return image;

          });

      if (img == null || img.getData() == null) {
        return Optional.empty();
      } else {
        return Optional.of(img);
      }}
      catch (EmptyResultDataAccessException e) {
        // Aucun résultat trouvé pour l'ID spécifié
        return Optional.empty();
    } catch (Exception e) {
      e.printStackTrace();
      return Optional.empty();
    }
  }

  public List<Image> retrieveAll() {
    try {
      String sqlRequest = "SELECT id, name, histogram2D, histogram3D, weight, width, height, owner FROM images";
      List<Image> imgList = jdbcTemplate
          .query(sqlRequest, (rs, rowNum) -> {
            Long id = Long.valueOf(rs.getInt("id"));
            String name = rs.getString("name");
            int weight = rs.getInt("weight");
            int width = rs.getInt("width");
            int height = rs.getInt("height");
            String owner = rs.getString("owner");


            return new Image(id, name, weight, width, height, null, Long.valueOf(-1), owner);

          });

      return imgList;
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
  }

  public List<Image> retrieveUserImages(String username) {
    try {
      String sqlRequest = "SELECT id, name, histogram2D, histogram3D, weight, width, height, owner FROM images WHERE owner = '" + username +"'";
      List<Image> imgList = jdbcTemplate
          .query(sqlRequest, (rs, rowNum) -> {
            Long id = Long.valueOf(rs.getInt("id"));
            String name = rs.getString("name");
            int weight = rs.getInt("weight");
            int width = rs.getInt("width");
            int height = rs.getInt("height");
            String owner = rs.getString("owner");


            return new Image(id, name, weight, width, height, null, Long.valueOf(-1), owner);

          });

      return imgList;
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
  }

  public void create(final Image img) {
    // Ajouter dans la base de données
    try {
      this.insertImage(img);
    } catch (Exception e) {
      e.printStackTrace();
    }

    // Ajouter dans le dossier images/
    try {
      byte[] imageData = img.getData();
      if (imageData == null) {
        System.err.println("Image data is null.");
        return;
      }

      File imgFile = new File(folderPath + img.getOwner() + '@' + img.getTimestamp() + "#" + img.getName());
      Path filePath = imgFile.toPath();
      if (filePath == null) {
        System.err.println("File path is null.");
        return;
      }

      Files.write(filePath, imageData);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }


  public void delete(final Image img) {
    try {
      jdbcTemplate.execute("DELETE FROM images WHERE id = " + img.getId());
      // Supprimer du dossier
      // L'objet img a un timestamp valide a l'intérieur normalement, car il a été construit en appelant DBController.retrieve
       
      // on vérifie si il existe un fichier avec le timestamp, ce n'est pas forcément
      // le cas (pour les images qui étaient dans le dossier avant le démarrage du
      // serveur
      File imgFile = new File(folderPath + img.getName());
      File imgFileWithTimestampAndOwner = new File(folderPath + img.getOwner() + "@" + img.getTimestamp() + "#" + img.getName());

      File imgFileWithTimestamp = new File(folderPath + img.getTimestamp() + "#" + img.getName());
      if(imgFileWithTimestampAndOwner.exists()){
        imgFileWithTimestampAndOwner.delete();
      }
      else if (imgFileWithTimestamp.exists()) {
        imgFileWithTimestamp.delete();
      } else {
        imgFile.delete();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public List<Image> getSimilar(final Image img, int n, String descr) {

    // Get the vector of img

    String sqlRequest = "SELECT id, name, histogram2D, histogram3D, weight, width, height, owner, ";
    sqlRequest += "(histogram" + descr + " <-> (SELECT histogram" + descr + " FROM images WHERE id = " + img.getId()
        + ")) ";
    sqlRequest += "as similarity FROM images WHERE id != " + img.getId();
    sqlRequest += " ORDER BY similarity LIMIT " + n;

    try {
      List<Image> imgList = jdbcTemplate
          .query(sqlRequest, (rs, rowNum) -> {
            Long id = Long.valueOf(rs.getInt("id"));
            String name = rs.getString("name");
            int weight = rs.getInt("weight");
            int width = rs.getInt("width");
            int height = rs.getInt("height");
            Long similarityScore = rs.getLong("similarity");
            String owner = rs.getString("owner");
            System.out.println(img.getName() + " similarity score with " + name + " = " + similarityScore);
            return new Image(id, name, weight, width, height, null, similarityScore, owner);

          });
      return imgList;
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }

  }

  public boolean existsImageWithName(String originalFilename) {
    try {
      String sqlRequest = "SELECT COUNT(*) FROM images WHERE name = ?";
      int count = jdbcTemplate.queryForObject(sqlRequest, Integer.class, originalFilename);
      return count > 0;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
  }

  public String getFolderPath() {
    return folderPath;
}
}
