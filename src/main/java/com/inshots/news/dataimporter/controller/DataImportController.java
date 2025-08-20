package com.inshots.news.dataimporter.controller;

import com.inshots.news.dataimporter.service.DataImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.inshots.news.common.constants.UrlConstants.*;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(NEWS_SERVICE + API + V1 + "/import")
public class DataImportController {

    private final DataImportService dataImportService;

    @GetMapping("/json")
    public ResponseEntity<String> importJsonData(@RequestParam String fileName) {
        dataImportService.importNewsData(fileName);
        return ResponseEntity.ok("success");
    }
}

