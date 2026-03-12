package br.ufc.insightlab.hugedataaccess.util;

import br.ufc.insightlab.hugedataaccess.DataAccessException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;


public class FileUtils {

    public static void delete(String fileName) {
    	File f = new File(fileName);
    	if (f.exists()) {
    		delete(f);
    	}
    }
    
    public static void delete(File file) {
    	try {
			Files.delete(Paths.get(file.toURI()));
		} catch (IOException e) {
			throw new DataAccessException(e);
		}
    }
	
}
