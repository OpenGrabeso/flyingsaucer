package org.xhtmlrenderer.swing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xhtmlrenderer.css.parser.FSRGBColor;
import org.xhtmlrenderer.simple.Graphics2DRenderer;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.awt.image.BufferedImage.TYPE_INT_ARGB;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class Java2DOutputDeviceTest {
    @Test
    public void gradientColorPreservesAlpha() {
        Color color = Java2DOutputDevice.toColor(new FSRGBColor(12, 34, 56, 0.25f));

        assertEquals(12, color.getRed());
        assertEquals(34, color.getGreen());
        assertEquals(56, color.getBlue());
        assertEquals(64, color.getAlpha());
    }

    @Test
    public void renderedLinearGradientPreservesAlpha(@TempDir Path tempDir) throws Exception {
        Path htmlFile = tempDir.resolve("alpha-gradient.xhtml");
        Files.writeString(htmlFile, """
                <html xmlns="http://www.w3.org/1999/xhtml">
                  <head><style>
                    html, body, div { margin: 0; padding: 0; }
                    div { width: 20px; height: 20px;
                          background-image: linear-gradient(to right,
                              rgba(12, 34, 56, 0.25), rgba(12, 34, 56, 0.25)); }
                  </style></head>
                  <body><div></div></body>
                </html>
                """);

        BufferedImage rendered = Graphics2DRenderer.renderToImage(htmlFile.toUri().toString(), 20, 20);

        Color pixel = new Color(rendered.getRGB(5, 5), true);
        // Graphics2DRenderer paints onto an opaque white panel. These values are the
        // 25%-opaque gradient color composited over white; ignoring the stop alpha
        // would leave the uncomposited (12, 34, 56) color instead.
        assertEquals(194, pixel.getRed());
        assertEquals(200, pixel.getGreen());
        assertEquals(205, pixel.getBlue());
        assertEquals(255, pixel.getAlpha());
    }

    @Test
    public void backgroundColorModulatesImageWithoutBeingPaintedBehindIt(@TempDir Path tempDir) throws Exception {
        BufferedImage source = new BufferedImage(4, 4, TYPE_INT_ARGB);
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                source.setRGB(x, y, new Color(255, 255, 255, 128).getRGB());
            }
        }
        Path imageFile = tempDir.resolve("white.png");
        ImageIO.write(source, "png", imageFile.toFile());

        Path htmlFile = tempDir.resolve("modulated-background.xhtml");
        Files.writeString(htmlFile, """
                <html xmlns="http://www.w3.org/1999/xhtml">
                  <head><style>
                    html, body, div { margin: 0; padding: 0; }
                    div { width: 20px; height: 20px; background-color: rgb(128, 64, 32);
                          background-image: url('%s'); background-blend-mode: multiply; }
                  </style></head>
                  <body><div></div></body>
                </html>
                """.formatted(imageFile.toUri()));

        BufferedImage rendered = Graphics2DRenderer.renderToImage(htmlFile.toUri().toString(), 20, 20);

        Color pixel = new Color(rendered.getRGB(5, 5), true);
        // The half-transparent, modulated image is composited directly over the
        // renderer's white canvas. Painting the background color first would make
        // this pixel (128, 64, 32), hiding the source image's transparency.
        assertEquals(191, pixel.getRed());
        assertEquals(159, pixel.getGreen());
        assertEquals(143, pixel.getBlue());
        assertEquals(255, pixel.getAlpha());
    }

    @Test
    public void multipleBackgroundGradientsUseMultiplyBlendMode(@TempDir Path tempDir) throws Exception {
        Path htmlFile = tempDir.resolve("multiple-backgrounds.xhtml");
        Files.writeString(htmlFile, """
                <html xmlns="http://www.w3.org/1999/xhtml">
                  <head><style>
                    html, body, div { margin: 0; padding: 0; }
                    div { width: 20px; height: 20px; background-color: white;
                          background-image:
                              linear-gradient(to bottom, rgb(200, 100, 50), rgb(200, 100, 50)),
                              linear-gradient(to bottom, rgb(100, 150, 200), rgb(100, 150, 200));
                          background-blend-mode: multiply; }
                  </style></head>
                  <body><div></div></body>
                </html>
                """);

        BufferedImage rendered = Graphics2DRenderer.renderToImage(
                htmlFile.toUri().toString(), 20, 20);

        assertThat(new Color(rendered.getRGB(5, 5), true))
                .isEqualTo(new Color(78, 59, 39, 255));
    }

    @Test
    public void multiplyCompositeCombinesOpaqueChannels() {
        int source = new Color(200, 100, 50, 255).getRGB();
        int destination = new Color(100, 150, 200, 255).getRGB();

        assertThat(new Color(MultiplyComposite.blend(source, destination, 1.0f), true))
                .isEqualTo(new Color(78, 59, 39, 255));
    }
}
