package com.pedrojm96.core;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;


/**
 * Utilidades de archivos para el core.
 * 
 * @author PedroJM96
 * @version 1.1 05-09-2022
 *
 */
public class FileUtil {
	 
	 	public static void extractFolder(String zipFile,String extractFolder) 
		{
		    int BUFFER = 2048;
		    File file = new File(zipFile);
		    File destDir = new File(extractFolder);
		    if (!destDir.exists()) {
		        destDir.mkdirs();
		    }
		    try (ZipFile zip = new ZipFile(file)) {
		        String canonicalDestDir = destDir.getCanonicalPath();
		        Enumeration<? extends ZipEntry> zipFileEntries = zip.entries();

		        while (zipFileEntries.hasMoreElements()) {
		            ZipEntry entry = zipFileEntries.nextElement();
		            String currentEntry = entry.getName();

		            File destFile = new File(destDir, currentEntry);
		            String canonicalDestFile = destFile.getCanonicalPath();
		            // Validacion contra Zip Slip (path traversal)
		            if (!canonicalDestFile.equals(canonicalDestDir) && !canonicalDestFile.startsWith(canonicalDestDir + File.separator)) {
		                throw new IOException("Blocked Zip Slip entry outside target directory: " + currentEntry);
		            }

		            File destinationParent = destFile.getParentFile();
		            if (destinationParent != null && !destinationParent.exists()) {
		                destinationParent.mkdirs();
		            }

		            if (!entry.isDirectory()) {
		                byte[] data = new byte[BUFFER];
		                try (BufferedInputStream is = new BufferedInputStream(zip.getInputStream(entry));
		                     FileOutputStream fos = new FileOutputStream(destFile);
		                     BufferedOutputStream dest = new BufferedOutputStream(fos, BUFFER)) {
		                    int currentByte;
		                    while ((currentByte = is.read(data, 0, BUFFER)) != -1) {
		                        dest.write(data, 0, currentByte);
		                    }
		                    dest.flush();
		                }
		            }
		        }
		    } catch (Exception e) {
		        Bukkit.getLogger().severe("ERROR: " + e.getMessage());
		    }
		}
	 
	 public static void copy(InputStream in, File file) {
		    try (InputStream input = in;
		         OutputStream out = new FileOutputStream(file)) {
		        byte[] buf = new byte[1024];
		        int len;
		        while ((len = input.read(buf)) > 0) {
		            out.write(buf, 0, len);
		        }
		    } catch (Exception e) {
		        e.printStackTrace();
		    }
		}
	 
	 public static void zipFolder(final File folder, final File zipFile) throws IOException {
	        try (FileOutputStream fos = new FileOutputStream(zipFile)) {
	            zipFolder(folder, fos);
	        }
	    }

	    public static void zipFolder(final File folder, final OutputStream outputStream) throws IOException {
	        try (ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream)) {
	            processFolder(folder, zipOutputStream, folder.getPath().length() + 1);
	        }
	    }

	   private static void processFolder(final File folder, final ZipOutputStream zipOutputStream, final int prefixLength)
	            throws IOException {
	        File[] files = folder.listFiles();
	        if (files == null) {
	            return;
	        }
	        for (final File file : files) {
	            if (file.isFile()) {
	                final ZipEntry zipEntry = new ZipEntry(file.getPath().substring(prefixLength));
	                zipOutputStream.putNextEntry(zipEntry);
	                try (FileInputStream inputStream = new FileInputStream(file)) {
	                    IOUtils.copy(inputStream, zipOutputStream);
	                }
	                zipOutputStream.closeEntry();
	            } else if (file.isDirectory()) {
	                processFolder(file, zipOutputStream, prefixLength);
	            }
	        }
	    }
}
