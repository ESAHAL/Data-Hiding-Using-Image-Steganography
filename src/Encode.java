import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Encode {
    public static void main(String[] args) throws IOException {
        String inputPath  = "input_image.png";
        String outputPath = "output_image.png";
        String message    = "this is first message";

        BufferedImage img = ImageIO.read(new File(inputPath));
        BufferedImage out = encode(img, message);
        ImageIO.write(out, "png", new File(outputPath));
        System.out.println(" Encoded to: " + outputPath);
    }

    public static BufferedImage encode(BufferedImage image, String message) {
        byte[] msg = message.getBytes(StandardCharsets.UTF_8);
        int width = image.getWidth();
        int height = image.getHeight();

        // Capacity: 3 bits per pixel (R,G,B)
        long capacityBits = (long) width * height * 3;
        long neededBits = 32L + (long) msg.length * 8; // 32 for length header
        if (neededBits > capacityBits) {
            throw new IllegalArgumentException("Message too large for this image.");
        }

        // Build bitstream: 32 bits length (big-endian) + message bytes
        StringBuilder bits = new StringBuilder();
        int len = msg.length;
        for (int i = 31; i >= 0; i--) {
            bits.append( ((len >>> i) & 1) );
        }
        for (byte b : msg) {
            for (int i = 7; i >= 0; i--) {
                bits.append( ((b >>> i) & 1) );
            }
        }

        int bitIndex = 0;
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = image.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8)  & 0xFF;
                int b = (argb)        & 0xFF;

                // Write into R, G, B LSBs if we still have bits
                if (bitIndex < bits.length()) {
                    r = (r & 0xFE) | (bits.charAt(bitIndex++) - '0');
                }
                if (bitIndex < bits.length()) {
                    g = (g & 0xFE) | (bits.charAt(bitIndex++) - '0');
                }
                if (bitIndex < bits.length()) {
                    b = (b & 0xFE) | (bits.charAt(bitIndex++) - '0');
                }
                int newARGB = (a << 24) | (r << 16) | (g << 8) | b;
                out.setRGB(x, y, newARGB);
            }
        }
        return out;
    }
}



