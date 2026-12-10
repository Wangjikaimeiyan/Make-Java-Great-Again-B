package com.example.Controller.Test;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//将嵌入向量保存到es
@Slf4j
@RestController
@RequestMapping("/embedding")
@RequiredArgsConstructor
public class EmbeddingController {

    private final VectorStore vectorStore;

    @PostMapping
    public void saveEmbedding(@RequestParam("message") List<String> messages) {
        log.info("保存嵌入向量");
//        1 将数据换成Document
        List<Document> documents = messages.stream().map(Document::new).toList();
//        2 保存
        log.info("转化成功");
        vectorStore.add(documents);
        log.info("保存嵌入向量成功" + messages);
    }

}
















