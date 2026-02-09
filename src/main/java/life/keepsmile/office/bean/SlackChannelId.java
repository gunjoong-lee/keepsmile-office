package life.keepsmile.office.bean;

public enum SlackChannelId {
	
    RESERVATION("C0A3QRS2DAL","예약");
    
    private final String id;
    private final String name;

    SlackChannelId(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "SlackChannelId{id='" + id + "', name='" + name + "'}";
    }
}
