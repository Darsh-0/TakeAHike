package TakeAHike.Data;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ArcGISNativeCopier {

    private static final String ARCGIS_VERSION = "200.6.0"; // Set this to your version

    public static void copyNativesIfNeeded() {
        try (InputStream inputStream = ArcGISNativeCopier.class.getClassLoader().getResourceAsStream("natives.zip")) {

            if (inputStream == null) {
                System.err.println("Could not find natives.zip in classpath");
                return;
            }

            // 2. Get user's home directory and create arcgis folder
            Path homeDir = Paths.get(System.getProperty("user.home"));
            Path targetDir = homeDir.resolve("arcgis");

            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            // 3. Define destination file path
            Path targetFile = targetDir.resolve("natives.zip");

            // 4. Copy file
            Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("natives.zip successfully copied to: " + targetFile.toAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void unzipNativeJar(String jarPath, File targetDir) throws IOException {
        try (ZipFile zipFile = new ZipFile(jarPath)) {
            Enumeration<? extends ZipEntry> entries = zipFile.entries();

            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                File outFile = new File(targetDir, entry.getName());

                if (entry.isDirectory()) {
                    outFile.mkdirs();
                    continue;
                }

                outFile.getParentFile().mkdirs();

                try (InputStream in = zipFile.getInputStream(entry);
                     OutputStream out = new FileOutputStream(outFile)) {
                    in.transferTo(out);
                }
            }
        }
    }

    private static String[] getClasspathEntries() {
        String classpath = System.getProperty("java.class.path");
        return classpath.split(File.pathSeparator);
    }
}
