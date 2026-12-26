package home;

import java.io.File;
import java.net.URISyntaxException;

public class AppResources {

    public static File getFile(String relativePath) {
        try {
            File codeLocation = new File(AppResources.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            if (codeLocation.isFile()) {
                File bundledFile = new File(codeLocation.getParentFile(), relativePath);
                if (bundledFile.exists()) {
                    return bundledFile;
                }
            }

            File workingDirectoryFile = new File(relativePath);
            if (workingDirectoryFile.exists()) {
                return workingDirectoryFile;
            }

            return new File(codeLocation.isDirectory()
                    ? codeLocation : codeLocation.getParentFile(), relativePath);
        } catch (URISyntaxException ex) {
            throw new IllegalStateException("Could not locate application resources.", ex);
        }
    }

    private AppResources() {
    }
}
