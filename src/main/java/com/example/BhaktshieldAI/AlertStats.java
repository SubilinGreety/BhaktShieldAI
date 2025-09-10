package com.example.BhaktshieldAI;

public class AlertStats {
    private long total;
    private long crowdSurge;
    private long suspicious;
    private long missing;

    private long lastHour;
    private long last24h;

    public AlertStats(long total, long crowdSurge, long suspicious, long missing,
                      long lastHour, long last24h) {
        this.total = total;
        this.crowdSurge = crowdSurge;
        this.suspicious = suspicious;
        this.missing = missing;
        this.lastHour = lastHour;
        this.last24h = last24h;
    }

    public long getTotal() { return total; }
    public long getCrowdSurge() { return crowdSurge; }
    public long getSuspicious() { return suspicious; }
    public long getMissing() { return missing; }
    public long getLastHour() { return lastHour; }
    public long getLast24h() { return last24h; }
}
