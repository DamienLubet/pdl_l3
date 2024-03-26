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

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

public class Image {
  private static Long count = Long.valueOf(0);
  private Long id;
  private String name;
  private long timestamp;
  private int[] histogram2D;
  private int[] histogram3D;
  private int weight;
  private int width;
  private int height;
  private byte[] data;
  private Long similarityScore;  // field only used when doing similarity search
  private String owner;

  // constructeur utilisé au démarrage du serveur pour indexer les images présentes physiquement sur le serveur
  // dans la base de données
  public Image(final String name, final byte[] data) {
    try {
      id = count++;
      // nom de la forme owner@timestamp#name.jpg
      String[] parts = name.split("@");
      System.out.println("Parts[0] = " + parts[0]);
            System.out.println("Parts[1] = " + parts[1]);

      if (parts.length != 2) {
        System.out.println("Erreur, l'image devrait avoir un @ dans son nom");
        throw new Exception();
      }
      String owner = parts[0];
      this.owner = owner;
      // Si le nom a un timestamp dedans, alors on utilise ce timestamp, et on prend comme nom d'image le reste du string name
      // sinon on prend le timestamp actuel et l'entiereté du string name comme nom
      parts = parts[1].split("#");
      if (parts.length == 2 ) {
        this.timestamp = Long.valueOf(parts[0]);
        this.name = parts[1];
      }
      else {
        this.timestamp = new Date().getTime();
        this.name = parts[0];
      }      

      InputStream is = new ByteArrayInputStream(data);
      BufferedImage buffImg = ImageIO.read(is);
      Planar<GrayF32> imageRgb =  ConvertBufferedImage.convertFromPlanar(buffImg, null, true, GrayF32.class);
      Planar<GrayF32> imageHsv = imageRgb.createSameShape();
      ColorHsv.rgbToHsv(imageRgb, imageHsv);

      this.histogram2D = create2DHistogram(imageHsv);
      this.histogram3D = create3DHistogram(imageRgb);
      
      this.width = imageRgb.width;
      this.height = imageRgb.height;

      this.weight = (data.length) / 1000; // on stock le poids en KB donc on divise le nombre de bytes par 1000
      this.data = data;
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }
  // constructeur utilisé lors d'une requête post pour ajouter une image au serveur
  public Image(final String name, final byte[] data, final String owner) {
    try {
      id = count++;
      this.owner = owner;
      this.timestamp = new Date().getTime();
      this.name = name;
            

      InputStream is = new ByteArrayInputStream(data);
      BufferedImage buffImg = ImageIO.read(is);
      Planar<GrayF32> imageRgb =  ConvertBufferedImage.convertFromPlanar(buffImg, null, true, GrayF32.class);
      Planar<GrayF32> imageHsv = imageRgb.createSameShape();
      ColorHsv.rgbToHsv(imageRgb, imageHsv);

      this.histogram2D = create2DHistogram(imageHsv);
      this.histogram3D = create3DHistogram(imageRgb);
      
      this.width = imageRgb.width;
      this.height = imageRgb.height;

      this.weight = (data.length) / 1000; // on stock le poids en KB donc on divise le nombre de bytes par 1000
      this.data = data;
    }
    catch (Exception e) {
      e.printStackTrace();
    }

  }

// Another constructor to the Image class, with most fields already known, to be used when retrieving data from the database
public Image(final Long id, final String name, final int weight, final int width, final int height, final byte[] data, final Long similarityScore, final String owner) {
    this.id = id;
    this.name = name;
    this.histogram2D = null;
    this.histogram3D = null;
    this.weight = weight;
    this.width = width;
    this.height = height;
    this.data = data;
    this.similarityScore = similarityScore;
    this.owner = owner;
}

private int[] create2DHistogram(Planar<GrayF32> imageHsv) {
    // int[][] histo = new int[360][101];
    // int[][] histo = new int[120][101];
    // histo[x][y] = histo[x*120 + y]
    int[] histo2 = new int[12120];
    try {
      for (int y = 0; y<imageHsv.height; y++) {
        for (int x = 0; x<imageHsv.width; x++) {
            float teinte = imageHsv.getBand(0).get(x,y);
            int teinteInt = (int)Math.toDegrees(teinte);

            float sat = imageHsv.getBand(1).get(x,y);
            int satInt = (int)(sat * 100);
            histo2[((getTranche(teinteInt, 3, 120)) * 101) + satInt]++;
        }
    }
    }
    catch (Exception e) {
      e.printStackTrace();
    }
    return histo2;

}
private int[] create3DHistogram(Planar<GrayF32> imageRgb) {
    // int[255][255][255]
    // int[25][25][25]
    // int [x][y][z] = int[x*625 + y*25 + z]
    int[] histo = new int [15625];
    for (int y = 0; y<imageRgb.height; y++) {
        for (int x = 0; x<imageRgb.width; x++) {
          int r = (int)imageRgb.getBand(0).get(x,y);
          int g = (int)imageRgb.getBand(1).get(x,y);
          int b = (int)imageRgb.getBand(2).get(x,y);


          histo[(getTranche(r, 10, 255))*625 +
               (getTranche(g, 10, 255)) * 25 + 
               (getTranche(b, 10, 255))]++;

        }
    }
    return histo;
}

private int getTranche(int i, int tailleTranche, int tailleTotale) {
  int x = i/tailleTranche;
  if (x>=(tailleTotale / tailleTranche)) {
    x = (tailleTotale / tailleTranche) - 1;
  }
  return x;
}


    


  public long getId() {
    return id;
  }

  public String getName() {
    return name;
  }
  public long getTimestamp() {
    return timestamp;
  }

  public void setName(final String name) {
    this.name = name;
  }
  public void setTimestamp(final Long timestamp){
    this.timestamp = timestamp;
  }

  public byte[] getData() {
    return data;
  }
  
  public int[] getHistogram2D() {
    return this.histogram2D;
  }
  public int[] getHistogram3D() {
    return this.histogram3D;
  }
  public int getWeight() {
    return this.weight;
  }
  public int getWidth() {
    return this.width;
  }
  public int getHeight() {
    return this.height;
  }
  public long getSimilarityScore(){
    return this.similarityScore;
  }
  public String getOwner() {
    return this.owner;
  }
}
