package com.school;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import org.krysalis.barcode4j.impl.code128.Code128Bean;
import org.krysalis.barcode4j.output.bitmap.BitmapCanvasProvider;

public class BarcodeGenerator {
    
    public static BufferedImage generateBarcode(String code) {
        try {
            Code128Bean barcode = new Code128Bean();
            barcode.setHeight(15f);
            barcode.setModuleWidth(0.2);
            barcode.setQuietZone(1);
            barcode.doQuietZone(true);
            
            BitmapCanvasProvider canvas = new BitmapCanvasProvider(150, BufferedImage.TYPE_BYTE_BINARY, false, 0);
            barcode.generateBarcode(canvas, code);
            return canvas.getBufferedImage();
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}