package com.sd.ai.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class AskResponse {

    private String question;
    private String answer;
    //private List<String> matchedChunks;
}