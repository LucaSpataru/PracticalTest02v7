package ro.pub.cs.systems.eim.practicaltest02v7;

import android.util.Log;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientThread extends Thread {
    private Socket socket;
    private String command;
    private int port;
    private String minute;
    private String second;
    private TextView time;

    public ClientThread(String command, int port, String minute, String second, TextView time) {
        this.command = command;
        this.port = port;
        this.minute = minute;
        this.second = second;
        this.time = time;
    }
    public void run() {
        try {
            socket = new Socket("localhost", port);
            if (socket == null) {
                Log.e(Constants.TAG, "[CLIENT THREAD] Could not create socket!");
                return;
            }
            BufferedReader bufferedReader = Utilities.getReader(socket);
            PrintWriter printWriter = Utilities.getWriter(socket);
            if (bufferedReader == null || printWriter == null) {
                Log.e(Constants.TAG, "[CLIENT THREAD] Buffered Reader / Print Writer are null!");
                return;
            }
            printWriter.println(minute);
            printWriter.flush();
            printWriter.println(second);
            printWriter.flush();
            String TimeInformation;
            while ((TimeInformation = bufferedReader.readLine()) != null) {
                final String finalTime = TimeInformation;
                time.post(new Runnable() {
                    @Override
                    public void run() {
                        time.append(finalTime);
                        Log.i(Constants.TAG, "[CLIENT THREAD] Received information from server:\n" + finalTime);
                    }
                });
            }
        } catch (IOException ioException) {
            Log.e(Constants.TAG, "[CLIENT THREAD] An exception has occurred: " + ioException.getMessage());
            if (Constants.DEBUG) {
                ioException.printStackTrace();
            }
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException ioException) {
                    Log.e(Constants.TAG, "[CLIENT THREAD] An exception has occurred: " + ioException.getMessage());
                    if (Constants.DEBUG) {
                        ioException.printStackTrace();
                    }
                }
            }
        }
    }

}
