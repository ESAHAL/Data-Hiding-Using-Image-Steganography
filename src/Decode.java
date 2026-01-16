import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Decode {
    public static void main(String[] args) throws IOException {
        String inputPath = "output_image.png";
        BufferedImage img = ImageIO.read(new File(inputPath));
        String message = decode(img);
        System.out.println(" Hidden message: " + message);
    }

    public static String decode(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();

        // Helper to pull one bit at a time from image R,G,B LSBs
        BitSource src = new BitSource(image);

        // Read 32-bit length (big-endian)
        int length = 0;
        for (int i = 0; i < 32; i++) {
            length = (length << 1) | src.nextBit();
        }
        if (length < 0) throw new IllegalArgumentException("Negative length decoded.");
        if ((long) length * 8L > (long) width * height * 3L - 32L) {
            throw new IllegalArgumentException("Decoded length exceeds capacity.");
        }

        byte[] data = new byte[length];
        for (int i = 0; i < length; i++) {
            int v = 0;
            for (int b = 0; b < 8; b++) {
                v = (v << 1) | src.nextBit();
            }
            data[i] = (byte) v;
        }
        return new String(data, StandardCharsets.UTF_8);
    }

    // Iterator over pixel R,G,B LSBs
    static class BitSource {
        final BufferedImage img;
        final int w, h;
        int x = 0, y = 0, channel = 0; // 0=R,1=G,2=B
        int r, g, b;

        BitSource(BufferedImage img) {
            this.img = img;
            this.w = img.getWidth();
            this.h = img.getHeight();
            loadPixel();
        }

        int nextBit() {
            int bit;
            switch (channel) {
                case 0: bit = r & 1; break;
                case 1: bit = g & 1; break;
                default: bit = b & 1; break;
            }
            channel++;
            if (channel == 3) {
                channel = 0;
                advance();
            }
            return bit;
        }

        private void advance() {
            x++;
            if (x >= w) {
                x = 0; y++;
            }
            loadPixel();
        }

        private void loadPixel() {
            if (y >= h) return;
            int argb = img.getRGB(x, y);
            r = (argb >>> 16) & 0xFF;
            g = (argb >>> 8)  & 0xFF;
            b = (argb)        & 0xFF;
        }
    }
}
