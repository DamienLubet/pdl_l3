package pdl.backend;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@Repository
public class DBController implements InitializingBean {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void afterPropertiesSet() throws Exception {
        // Drop table
        jdbcTemplate.execute("DROP TABLE IF EXISTS images");
            
        // Create table
        jdbcTemplate
                .execute(
    "CREATE TABLE IF NOT EXISTS images (id INT PRIMARY KEY, name VARCHAR(40), histograme2D vector(360), histograme3D vector(15625), weight INT, width INT, heigth INT)");
    }

    public void insertImage(Image img) throws Exception {
        // Insert rows
        jdbcTemplate.update("INSERT INTO images VALUES (?, ?, ?, ?, ?, ?, ?)", img.getId(), img.getName(), 
                img.getHistogram2D(), img.getHistogram3D(), img.getWeight(), img.getWidth(),
                img.getHeight());
    }


  public Optional<Image> retrieve(final long id) {
    // TODO
    return null;
  }

  public List<Image> retrieveAll() {
    // TODO
    return null;
    }

  public void create(final Image img) {
    // TODO
    return ;
  }

  public void update(final Image img, final String[] params) {
    // TODO
    return ;
  }

  public void delete(final Image img) {
    // TODO
    return;
  }


}
