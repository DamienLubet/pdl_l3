package pdl.backend;

import boofcv.io.image.ConvertBufferedImage;
import boofcv.io.image.UtilImageIO;
import boofcv.struct.image.GrayU8;
import boofcv.struct.image.GrayF32;
import boofcv.struct.image.Planar;
import boofcv.alg.color.ColorHsv;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.util.Date;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import boofcv.alg.misc.ImageMiscOps;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

public class User {
 
  private String username;
  private String timestamp_creation;    // Timestamp de la création du compte
  private String watermark;
  private int credits;


  public User(final String username, final String timestamp_creation, final String watermark, final int credits) {
    this.username = username;
    this.timestamp_creation = timestamp_creation;
    if(watermark == null){
      this.watermark = username;
    }
    else{
      this.watermark = watermark;
    }
    this.credits = credits;
  }

    public String getUsername() {
        return this.username;
    }
    public String getTimestampCreation() {
        return this.timestamp_creation;
    }
    public String getWatermark(){
      return this.watermark;
    }
    public int getCredit(){
      return this.credits;
    }

}
