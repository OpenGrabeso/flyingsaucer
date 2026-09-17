/*
 * Copyright (c) 2026 OpenGrabeso
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public License
 * as published by the Free Software Foundation; either version 2.1
 * of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 */
package org.xhtmlrenderer.swing;

import java.awt.Composite;
import java.awt.CompositeContext;
import java.awt.RenderingHints;
import java.awt.image.ColorModel;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;

/**
 * Source-over compositing with the CSS multiply blend function.
 */
public final class MultiplyComposite implements Composite {
    private final float opacity;

    MultiplyComposite(float opacity) {
        this.opacity = opacity;
    }

    /**
     * Exposes the blend operation to accelerated Graphics2D implementations
     * without introducing a compile-time dependency on a specific backend.
     */
    public String getBlendMode() {
        return "multiply";
    }

    @Override
    public CompositeContext createContext(
            ColorModel srcColorModel, ColorModel dstColorModel, RenderingHints hints) {
        return new Context(srcColorModel, dstColorModel, opacity);
    }

    private record Context(ColorModel srcColorModel, ColorModel dstColorModel, float opacity)
            implements CompositeContext {
        @Override
        public void dispose() {
        }

        @Override
        public void compose(Raster src, Raster dstIn, WritableRaster dstOut) {
            int width = Math.min(src.getWidth(), dstIn.getWidth());
            int height = Math.min(src.getHeight(), dstIn.getHeight());
            Object srcPixel = null;
            Object dstPixel = null;
            Object outPixel = null;

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    srcPixel = src.getDataElements(src.getMinX() + x, src.getMinY() + y, srcPixel);
                    dstPixel = dstIn.getDataElements(
                            dstIn.getMinX() + x, dstIn.getMinY() + y, dstPixel);

                    int source = srcColorModel.getRGB(srcPixel);
                    int destination = dstColorModel.getRGB(dstPixel);
                    int blended = blend(source, destination, opacity);
                    outPixel = dstColorModel.getDataElements(blended, outPixel);
                    dstOut.setDataElements(
                            dstOut.getMinX() + x, dstOut.getMinY() + y, outPixel);
                }
            }
        }
    }

    static int blend(int source, int destination, float opacity) {
        float sourceAlpha = channel(source, 24) * opacity;
        float destinationAlpha = channel(destination, 24);
        float outputAlpha = sourceAlpha + destinationAlpha * (1.0f - sourceAlpha);
        if (outputAlpha == 0.0f) {
            return 0;
        }

        int alpha = Math.round(outputAlpha * 255.0f);
        int red = blendChannel(source, destination, 16, sourceAlpha, destinationAlpha, outputAlpha);
        int green = blendChannel(source, destination, 8, sourceAlpha, destinationAlpha, outputAlpha);
        int blue = blendChannel(source, destination, 0, sourceAlpha, destinationAlpha, outputAlpha);
        return alpha << 24 | red << 16 | green << 8 | blue;
    }

    private static int blendChannel(
            int source, int destination, int shift,
            float sourceAlpha, float destinationAlpha, float outputAlpha) {
        float sourceChannel = channel(source, shift);
        float destinationChannel = channel(destination, shift);
        float premultiplied =
                (1.0f - sourceAlpha) * destinationAlpha * destinationChannel
                + (1.0f - destinationAlpha) * sourceAlpha * sourceChannel
                + sourceAlpha * destinationAlpha * sourceChannel * destinationChannel;
        return Math.round(premultiplied / outputAlpha * 255.0f);
    }

    private static float channel(int argb, int shift) {
        return (argb >> shift & 0xff) / 255.0f;
    }
}
