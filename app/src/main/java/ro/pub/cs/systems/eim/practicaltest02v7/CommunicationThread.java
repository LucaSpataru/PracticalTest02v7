package ro.pub.cs.systems.eim.practicaltest02v7;

import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CommunicationThread extends Thread {

    private final Socket socket;
    private final ServerThread serverThread;

    public CommunicationThread(ServerThread serverThread, Socket socket) {
        this.socket = socket;
        this.serverThread = serverThread;
    }

    @Override
    public void run() {
        if (socket == null) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] Socket is null!");
            return;
        }

        try {
            BufferedReader bufferedReader = Utilities.getReader(socket);
            PrintWriter printWriter = Utilities.getWriter(socket);

            if (bufferedReader == null || printWriter == null) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Buffered Reader / Print Writer are null!");
                return;
            }

            Log.i(Constants.TAG, "[COMMUNICATION THREAD] Waiting for parameters from client...");

            String command = bufferedReader.readLine();
            String param1 = bufferedReader.readLine();
            String param2 = bufferedReader.readLine();

            if (command == null || command.isEmpty()) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Error receiving command from client!");
                return;
            }


            String currentTimeStr = "";
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url("http://time.nist.gov:13")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String fullResponse = response.body().string();
                    Log.i(Constants.TAG, "[COMMUNICATION THREAD] Raw time response: " + fullResponse);

                    String[] parts = fullResponse.trim().split("\\s+");
                    if (parts.length > 2) {
                        currentTimeStr = parts[2];
                    }
                }
            } catch (IOException e) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Error fetching time: " + e.getMessage());
            }


            String clientIp = socket.getInetAddress().toString();
            HashMap<String, String> alarmData = serverThread.getAlarmData();

            String result = "";

            switch (command.toLowerCase()) {
                case "set":
                    if (param1 != null && param2 != null) {
                        alarmData.put(clientIp, param1 + ":" + param2);
                        result = "Alarm set for " + param1 + ":" + param2;
                        Log.i(Constants.TAG, "[COMMUNICATION THREAD] Set alarm for " + clientIp);
                    }
                    break;

                case "reset":
                    alarmData.remove(clientIp);
                    result = "Alarm reset";
                    Log.i(Constants.TAG, "[COMMUNICATION THREAD] Reset alarm for " + clientIp);
                    break;

                case "poll":
                    if (currentTimeStr.isEmpty()) {
                        result = "none (error fetching current time)";
                    } else {
                        String alarmTime = alarmData.get(clientIp);
                        if (alarmTime != null) {
                            String currentHHMM = currentTimeStr.substring(0, 5);
                            if (currentHHMM.equals(alarmTime)) {
                                result = "active";
                            } else {
                                result = "inactive";
                            }
                        } else {
                            result = "none (no alarm set)";
                        }
                    }
                    break;

                default:
                    result = "Unknown command";
                    break;
            }

            printWriter.println(result);
            printWriter.flush();

        } catch (IOException ioException) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] Exception: " + ioException.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Error closing socket: " + e.getMessage());
            }
        }
    }
}