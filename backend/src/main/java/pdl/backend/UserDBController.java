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
public class UserDBController implements InitializingBean {

  @Autowired
  private JdbcTemplate jdbcTemplate;



  @Override
  public void afterPropertiesSet() throws Exception {
    // Create table
    jdbcTemplate
        .execute(
            "CREATE TABLE IF NOT EXISTS utilisateurs_images (name VARCHAR(30) NOT NULL UNIQUE PRIMARY KEY, password VARCHAR(30), timestamp_creation VARCHAR(30))");
  }

  public void add_user(String name, String password) throws Exception {
    jdbcTemplate.update("INSERT INTO utilisateurs_images VALUES (?, ?, ?)", name, password, new Date().getTime()); 
  }
}
