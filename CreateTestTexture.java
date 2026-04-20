import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.awt.Color;

public class CreateTestTexture {
    public static void main(String[] args) {
        try {
            BufferedImage image = new BufferedImage(27, 9, BufferedImage.TYPE_INT_ARGB);
            
            for (int i = 0; i < 3; i++) {
                int startX = i * 9;
                
                for (int y = 0; y < 9; y++) {
                    for (int x = 0; x < 9; x++) {
                        int pixelX = startX + x;
                        
                        if (y == 0 || y == 1) {
                            if (x >= 2 && x <= 6) {
                                if (i == 0) {
                                    if (x == 2 || x == 6) {
                                        image.setRGB(pixelX, y, Color.BLUE.getRGB());
                                    }
                                } else {
                                    image.setRGB(pixelX, y, Color.BLUE.getRGB());
                                }
                            }
                        } else if (y >= 2 && y <= 6) {
                            if (x >= 1 && x <= 7) {
                                if (i == 0) {
                                    if (x == 1 || x == 7) {
                                        image.setRGB(pixelX, y, Color.BLUE.getRGB());
                                    }
                                } else if (i == 1) {
                                    if (y >= 4 || x == 1 || x == 7) {
                                        image.setRGB(pixelX, y, Color.BLUE.getRGB());
                                    }
                                } else {
                                    image.setRGB(pixelX, y, Color.BLUE.getRGB());
                                }
                            }
                        } else {
                            if (x >= 3 && x <= 5) {
                                image.setRGB(pixelX, y, Color.BLUE.getRGB());
                            } else if (x == 4 && y == 8) {
                                image.setRGB(pixelX, y, Color.BLUE.getRGB());
                            }
                        }
                    }
                }
            }
            
            File output = new File("src/main/resources/assets/you_need_hydration/textures/gui/thirst_icons.png");
            ImageIO.write(image, "PNG", output);
            System.out.println("Texture created successfully!");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}