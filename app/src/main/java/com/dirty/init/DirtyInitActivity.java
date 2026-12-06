/**
  * Query the HOST function size in liblog.so (payload container).
  * We now target liblog (dynamically linked by init + all root daemons)
  * instead of libbase (statically linked into init on this build).
  * Parses: "NN: 000000000000e124  1760 FUNC GLOBAL DEFAULT NN __android_log_pmsg_file_read"
  */
 private int getLogMessageSize() {
     try {
         Process proc = Runtime.getRuntime().exec(new String[]{
             "/system/bin/sh", "-c",
             "/system/bin/readelf -sW /system/lib64/liblog.so"
                 + " | grep __android_log_pmsg_file_read"
         });
         java.io.BufferedReader reader = new java.io.BufferedReader(
                 new java.io.InputStreamReader(proc.getInputStream()));
         String line = reader.readLine();
         proc.waitFor();
         reader.close();
         if (line == null || line.isEmpty()) {
             Log.w(TAG, "readelf: host symbol not found in liblog.so");
             return -1;
         }
         String[] tokens = line.trim().split("\\s+");
         if (tokens.length < 4) {
             Log.w(TAG, "readelf: unexpected format: " + line);
             return -1;
         }
         int size = Integer.parseInt(tokens[2]);
         Log.d(TAG, "liblog host size: " + size + " bytes");
         return size;
     } catch (Exception e) {
         Log.e(TAG, "getLogMessageSize failed", e);
         return -1;
     }
 }
