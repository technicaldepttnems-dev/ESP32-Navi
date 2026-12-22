package vn.hud.cyd;
import android.os.Bundle;
import android.service.notification.*;
import org.json.JSONObject;
import java.util.regex.*;

public class Listener extends NotificationListenerService {
  static Matcher find(String re, String s) {
    Matcher m = Pattern.compile(re).matcher(s);
    return m.find() ? m : null;
  }
  void maps(StatusBarNotification n) {
    if (!n.isOngoing()) return;
    Bundle b = n.getNotification().extras;
    String title = String.valueOf(b.getCharSequence("android.title", "")), text = String.valueOf(b.getCharSequence("android.text", ""));
    Hud.log = "maps: " + title + " | " + text + "\n" + Hud.log;
    if (Hud.log.length() > 3000) Hud.log = Hud.log.substring(0, 3000);
    String s = (title + " " + text).toLowerCase();
    int trn = s.contains("quay đầu") ? 8 : s.contains("chếch trái") ? 4 : s.contains("chếch phải") ? 5
      : s.contains("rẽ trái") ? 2 : s.contains("rẽ phải") ? 3 : s.contains("đi thẳng") ? 1 : 0;
    try {
      JSONObject o = new JSONObject().put("trn", trn).put("st", text);
      Matcher m = find("(\\d+(?:[.,]\\d+)?)\\s*(km|m)(?![/\\p{L}])", title.toLowerCase());
      if (m == null) return;
      double d = Double.parseDouble(m.group(1).replace(',', '.'));
      Hud.map = o.put("dst", (int) (m.group(2).equals("km") ? d * 1000 : d));
    } catch (Exception e) { }
  }
  @Override public void onNotificationRemoved(StatusBarNotification n) {
    if (n.getPackageName().equals("com.google.android.apps.maps")) Hud.map = null;
  }

  @Override public void onNotificationPosted(StatusBarNotification n) {
    String pkg = n.getPackageName(), name = pkg;
    if (pkg.equals("com.google.android.apps.maps")) { maps(n); return; }
    try { name += getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)); } catch (Exception e) { }
    name = name.toLowerCase();
    if (!name.contains("gofa") && !name.contains("waze")) return;
    Bundle b = n.getNotification().extras;
    StringBuilder sb = new StringBuilder();
    for (String k : new String[]{"android.title", "android.text", "android.bigText", "android.subText"})
      if (b.getCharSequence(k) != null) sb.append(b.getCharSequence(k)).append(" | ");
    String raw = sb.toString(), s = raw.toLowerCase();
    Hud.log = (pkg + ": " + raw + "\n" + Hud.log);
    if (Hud.log.length() > 3000) Hud.log = Hud.log.substring(0, 3000);
    try {
      JSONObject o = new JSONObject().put("v", 1).put("t", "s");
      Matcher m;
      boolean data = false;
      if ((m = find("(\\d{1,3})\\s*km/h", s)) != null) { o.put("spd", Integer.parseInt(m.group(1))); data = true; }
      if ((m = find("(giới hạn|tối đa)\\D{0,15}(\\d{2,3})", s)) != null) { o.put("lim", Integer.parseInt(m.group(2))); data = true; }
      String label = s.contains("camera") ? "Camera" : s.contains("cấm vượt") ? "Cấm vượt" : s.contains("dân cư") ? "Khu dân cư" : s.contains("cấm") ? "Biển cấm" : null;
      if (label != null) { o.put("txt", label); data = true; }
      if ((m = find("(\\d+(?:[.,]\\d+)?)\\s*(km|m)(?![/\\p{L}])", s)) != null) {
        double d = Double.parseDouble(m.group(1).replace(',', '.'));
        o.put(label != null ? "alrD" : "dst", (int) (m.group(2).equals("km") ? d * 1000 : d));
      }
      if (data) Hud.update(o);
    } catch (Exception e) { }
  }
}
