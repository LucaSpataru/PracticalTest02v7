package ro.pub.cs.systems.eim.practicaltest02v7;

public class TimeInfo {
    private String minute;
    private String second;
    public TimeInfo(String minute, String second) {
        this.minute = minute;
        this.second = second;
    }
    public String getMinute() {
        return minute;
    }
    public String getSecond() {
        return second;
    }
    public String toString() {
        return minute + ":" + second;
    }
}
