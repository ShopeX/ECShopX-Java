/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.wsugc.service.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import cn.shopex.ecshopx.wsugc.mapper.SettingMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class UgcWxContentCheckAccessTokenServiceSecretLogTest {

	private static final String SECRET = "super-secret-app-secret-value";
	private static final String APPID = "wx-test-appid";

	@Mock
	private SettingMapper settingMapper;

	@Mock
	private StringRedisTemplate redis;

	@Mock
	private HashOperations<String, Object, Object> hashOps;

	@Mock
	private RestTemplate restTemplate;

	private ListAppender<ILoggingEvent> listAppender;
	private Logger serviceLogger;
	private UgcWxContentCheckAccessTokenService service;

	@BeforeEach
	void setUp() {
		when(redis.opsForHash()).thenReturn(hashOps);
		service =
				new UgcWxContentCheckAccessTokenService(
						settingMapper, redis, new ObjectMapper(), restTemplate);

		listAppender = new ListAppender<>();
		listAppender.start();
		serviceLogger = (Logger) LoggerFactory.getLogger(UgcWxContentCheckAccessTokenService.class);
		serviceLogger.setLevel(Level.DEBUG);
		serviceLogger.addAppender(listAppender);
	}

	@AfterEach
	void tearDown() {
		serviceLogger.detachAppender(listAppender);
		listAppender.stop();
	}

	@Test
	void getAccessToken_debugLogsOmitSecretAndFullCredentialUrl() {
		when(hashOps.get(eq("ugc_setting:9"), eq("wx.access_token"))).thenReturn(null);
		when(hashOps.get(eq("ugc_setting:9"), eq("wx.expires_time"))).thenReturn(null);
		when(hashOps.get(eq("ugc_setting:9"), eq("contentCheck_appid"))).thenReturn(APPID);
		when(hashOps.get(eq("ugc_setting:9"), eq("contentCheck_appsecret"))).thenReturn(SECRET);
		when(hashOps.get(eq("ugc_setting:9"), eq("contentCheck_url")))
				.thenReturn("https://api.weixin.qq.com");
		when(restTemplate.getForObject(anyString(), eq(String.class)))
				.thenReturn("{\"access_token\":\"tok-xyz\",\"expires_in\":7200}");

		String token = service.getAccessToken(9L);

		assertThat(token).isEqualTo("tok-xyz");
		ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
		verify(restTemplate).getForObject(urlCaptor.capture(), eq(String.class));
		assertThat(urlCaptor.getValue()).contains("secret=" + SECRET);

		assertThat(listAppender.list).isNotEmpty();
		for (ILoggingEvent event : listAppender.list) {
			String msg = event.getFormattedMessage();
			assertThat(msg).doesNotContain(SECRET);
			assertThat(msg).doesNotContain("secret=");
			assertThat(msg).doesNotContain("tok-xyz");
			assertThat(msg).doesNotContain("access_token=");
		}
		assertThat(listAppender.list.stream().map(ILoggingEvent::getFormattedMessage))
				.anyMatch(m -> m.contains("companyId=9") && m.contains("https://api.weixin.qq.com/cgi-bin/token"));
	}
}
