package home;

import javax.swing.ImageIcon;
import javax.swing.JFrame;

public class FrameIcon {

    public static void setIcon(JFrame frame, String imagePath) {
        frame.setIconImage(new ImageIcon(AppResources.getFile(imagePath).getAbsolutePath()).getImage());
    }
}
