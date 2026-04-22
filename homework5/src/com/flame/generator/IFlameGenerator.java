package com.flame.generator;

import java.awt.image.BufferedImage;
import java.io.IOException;

public interface IFlameGenerator {
    BufferedImage generate() throws IOException, InterruptedException;
}
