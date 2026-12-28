package imagemapart;

import java.awt.image.BufferedImage;

/** Floyd-Steinberg dithering. Returns [y][x] palette ids. */
final class Dither {
    static int[][] run(BufferedImage img, Palette p) {
        int w = img.getWidth(), h = img.getHeight();
        float[][][] px = new float[h][w][3];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                for (int c = 0; c < 3; c++) px[y][x][c] = img.getRGB(x, y) >> (16 - 8 * c) & 255;

        int[][] out = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float[] want = px[y][x];
                for (int c = 0; c < 3; c++) want[c] = Math.max(0, Math.min(255, want[c]));
                int best = 0;
                double bestDist = Double.MAX_VALUE;
                for (int i = 0; i < p.rgb().length; i++) {
                    int col = p.rgb()[i];
                    double r = want[0] - (col >> 16 & 255), g = want[1] - (col >> 8 & 255), b = want[2] - (col & 255);
                    double d = 2 * r * r + 4 * g * g + 3 * b * b;
                    if (d < bestDist) { bestDist = d; best = i; }
                }
                out[y][x] = p.ids()[best];
                for (int c = 0; c < 3; c++) {
                    float err = want[c] - (p.rgb()[best] >> (16 - 8 * c) & 255);
                    if (x + 1 < w) px[y][x + 1][c] += err * 7 / 16;
                    if (y + 1 < h) {
                        if (x > 0) px[y + 1][x - 1][c] += err * 3 / 16;
                        px[y + 1][x][c] += err * 5 / 16;
                        if (x + 1 < w) px[y + 1][x + 1][c] += err / 16;
                    }
                }
            }
        }
        return out;
    }
}
