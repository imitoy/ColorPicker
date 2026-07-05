package Helper;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

public class Copy {
    public static void Copy(String text, Context context) {
        try {
            ClipboardManager clipboard = (ClipboardManager)
                context.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("data", text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(context, "已复制" + text, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            // ignore
        }
    }
}
