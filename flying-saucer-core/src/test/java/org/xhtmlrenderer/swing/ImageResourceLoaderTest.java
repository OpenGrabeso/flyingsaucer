package org.xhtmlrenderer.swing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xhtmlrenderer.resource.ImageResource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

import static java.awt.image.BufferedImage.TYPE_INT_ARGB;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ImageResourceLoaderTest {
    @Test
    void cachesIndependentAspectPreservingSizesWithoutMutatingBase(@TempDir Path tempDir) throws Exception {
        BufferedImage source = new BufferedImage(200, 100, TYPE_INT_ARGB);
        Path imageFile = tempDir.resolve("source.png");
        ImageIO.write(source, "png", imageFile.toFile());
        String uri = imageFile.toUri().toString();
        ImageResourceLoader loader = new ImageResourceLoader(8);

        ImageResource base = loader.get(uri);
        ImageResource byHeight = loader.get(uri, -1, 50);
        ImageResource byWidth = loader.get(uri, 50, -1);

        assertEquals(200, base.getImage().getWidth());
        assertEquals(100, base.getImage().getHeight());
        assertEquals(100, byHeight.getImage().getWidth());
        assertEquals(50, byHeight.getImage().getHeight());
        assertEquals(50, byWidth.getImage().getWidth());
        assertEquals(25, byWidth.getImage().getHeight());
        assertSame(byHeight, loader.get(uri, -1, 50));
        assertSame(byWidth, loader.get(uri, 50, -1));
    }
}
