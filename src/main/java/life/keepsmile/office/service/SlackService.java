package life.keepsmile.office.service;

import java.util.List;

import com.slack.api.model.Attachment;

public interface SlackService {

    public void sendMessage(String channelId, List<Attachment> attachments);
}
