package com.sd.ai.vector;

import org.springframework.stereotype.Service;

@Service
public class CssEmbeddingService implements EmbeddingService {

    @Override
    public float[] embed(String text) {
        float[] vector = new float[1024];
        for (int i = 0; i < Math.min(text.length(), vector.length); i++) {
            vector[i] = (float) text.charAt(i) / 1000.0f;
        }
        return vector;
    }
}
