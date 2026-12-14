package com.example.ai_resume_analyzer;

import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.apache.pdfbox.Loader;

@Service
public class ResumeService {
	 public String extractText(MultipartFile file) throws IOException {

	        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

	            PDFTextStripper stripper = new PDFTextStripper();

	            return stripper.getText(document);
	        }
	    }
}
