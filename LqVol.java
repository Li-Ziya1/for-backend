import java.lang.reflect.Method;
import java.util.List;

/** Tes: daftar pemutar audio dan atur volume per UID. Jalan lewat app_process (shell). */
public class LqVol {
    public static void main(String[] args) {
        try {
            boolean list = args.length == 1 && args[0].equals("list");
            boolean set = args.length == 3 && args[0].equals("set");
            if (!list && !set) {
                System.out.println("pakai: list | set <uid> <0-100>");
                System.exit(2);
            }
            int uid = set ? Integer.parseInt(args[1]) : -1;
            int percent = set ? Math.max(0, Math.min(100, Integer.parseInt(args[2]))) : 0;
            int changed = 0;
            for (Object player : players()) {
                int playerUid = (Integer) call(player, "getClientUid");
                if (list) {
                    // state 2 = sedang memutar
                    System.out.println("uid=" + playerUid
                            + " id=" + call(player, "getPlayerInterfaceId")
                            + " state=" + call(player, "getPlayerState"));
                } else if (playerUid == uid) {
                    try {
                        Object proxy = call(player, "getPlayerProxy");
                        proxy.getClass().getMethod("setVolume", float.class)
                                .invoke(proxy, percent / 100f);
                        changed++;
                    } catch (Exception e) {
                        System.out.println("gagal: " + cause(e));
                    }
                }
            }
            if (set) System.out.println("diubah=" + changed);
            System.exit(0);
        } catch (Exception e) {
            System.out.println("error: " + cause(e));
            System.exit(1);
        }
    }

    private static List<?> players() throws Exception {
        Object binder = Class.forName("android.os.ServiceManager")
                .getMethod("getService", String.class).invoke(null, "audio");
        Object service = Class.forName("android.media.IAudioService$Stub")
                .getMethod("asInterface", Class.forName("android.os.IBinder"))
                .invoke(null, binder);
        Method m = Class.forName("android.media.IAudioService")
                .getMethod("getActivePlaybackConfigurations");
        return (List<?>) m.invoke(service);
    }

    private static Object call(Object target, String name) throws Exception {
        return target.getClass().getMethod(name).invoke(target);
    }

    private static Throwable cause(Throwable e) {
        return e.getCause() != null ? e.getCause() : e;
    }
}
