package life.keepsmile.office.serviceImpl;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.slack.api.Slack;
import com.slack.api.methods.SlackApiException;
import com.slack.api.methods.response.chat.ChatPostMessageResponse;
import com.slack.api.model.Attachment;

import life.keepsmile.office.service.SlackService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SlackServiceImpl implements SlackService {

    @Value("${slack.bot.token}")
    private String token;
    
	@Override
	public void sendMessage(String channelId, List<Attachment> attachments) {
		
		Slack slack = Slack.getInstance();
        try {
            ChatPostMessageResponse response = slack.methods(token).chatPostMessage(r -> r
                    .channel(channelId)
                    .attachments(attachments));
            
            if (!response.isOk()) {
                log.error("Slack Send Error: {}", response.getError());
            }
            
        } catch (IOException | SlackApiException e) {
        	
            log.error("Slack Send Error: {}", e.getMessage(), e);
        }
		
	}
	
}
