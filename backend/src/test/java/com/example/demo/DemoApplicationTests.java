package com.example.demo;

import com.example.demo.dto.AIGroupDiscussion;
import com.example.demo.dto.IndividualMessage;
import com.example.demo.dto.User;
import com.example.demo.dto.UserType;
import com.example.demo.service.GroupChatService;
import com.example.demo.service.PerplexityChatService;
import com.example.demo.service.PerplexityService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
class DemoApplicationTests {

	@Autowired
	private PerplexityService perplexityService;

	@Autowired
	private PerplexityChatService perplexityChatService;

	@Autowired
	private GroupChatService groupChatService;

	@Test
	void chatPerplexity() {
		var response = perplexityService.chatWithPerplexity("Hello how are you?");
		log.info("Response chat : {}", response.toString());
	}

	@Test
	void generateWithPerplexity() {
		var response = perplexityService.generateWithPerplexity("Hello how are you?");
		log.info("Response generate : {}", response.toString());
	}

	@Test
	void chatContinuousQuestion() {
		var response = perplexityChatService.chatWithPerplexity(1, """
				Here is my family background. And at the end I would like to ask you a question. Please answer the same.
				My name is Ketan.
				I have a son and a daughter.
				My son's name is Arth and daughter's name is Sanvi.
				My wife's name is Disha.
				My parents, mom is Geetaben and father is Rasiklal.
				""");
		log.info("Response 1: {}", response);

		response = perplexityChatService.chatWithPerplexity(1, "Who is a father of Arth?");
		log.info("Response 2: {}", response);

		response = perplexityChatService.chatWithPerplexity(2, "Who is a father of Arth?");
		log.info("Response 3: {}", response);
	}

	@Test
	void groupChatDiscussion() {
		User humanUser = User.builder()
				.userId(1)
				.name("Human User")
				.userType(UserType.HUMAN)
				.build();

		AIGroupDiscussion discussion = groupChatService.startDiscussion("Discuss between Java vs Python's future in terms of after next 20 years what will be most used?", humanUser);

		for (int i = 0; i < 5; i++) {
			groupChatService.continueDiscussion(discussion.getDiscussionId());
			AIGroupDiscussion gd = groupChatService.getDiscussionByDiscussionId(discussion.getDiscussionId());

			System.out.println("---- Discussion after iteration " + (i + 1) + " ----");
			for (IndividualMessage msg : gd.getMessages()) {
				String userType = msg.getUser().getUserType().name();
				String userName = msg.getUser().getName();
				System.out.println(userType + " [" + userName + "]: " + msg.getMessage());
			}
		}
	}

}
