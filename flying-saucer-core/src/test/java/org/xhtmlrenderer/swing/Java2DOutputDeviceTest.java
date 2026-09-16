package org.xhtmlrenderer.swing;

import org.junit.Test;
import org.xhtmlrenderer.css.parser.FSRGBColor;

import java.awt.Color;

import static org.junit.Assert.assertEquals;

public class Java2DOutputDeviceTest {
    @Test
    public void gradientColorPreservesAlpha() {
        Color color = Java2DOutputDevice.toColor(new FSRGBColor(12, 34, 56, 0.25f));

        assertEquals(12, color.getRed());
        assertEquals(34, color.getGreen());
        assertEquals(56, color.getBlue());
        assertEquals(64, color.getAlpha());
    }
}
