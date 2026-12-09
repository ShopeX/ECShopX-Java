package cn.shopex.ecshopx.wechat.api.open;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class WechatOpenPlatformCallbackReplayGuardTest {

	@Mock
	private StringRedisTemplate stringRedisTemplate;

	@Mock
	private ValueOperations<String, String> valueOperations;

	private WechatOpenPlatformCallbackReplayGuard guard;

	@BeforeEach
	void setUp() {
		lenient().when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
		guard = new WechatOpenPlatformCallbackReplayGuard(stringRedisTemplate);
	}

	@Test
	void assertFreshAndOnce_whenTimestampSkewTooLarge_rejects() {
		long nowMs = 1_710_000_000_000L;
		String oldTsSeconds = String.valueOf((nowMs - 301_000L) / 1000L);

		assertThat(guard.assertFreshAndOnce("nonce-1", oldTsSeconds, "sig", 300, 600, () -> nowMs))
				.isFalse();
	}

	@Test
	void assertFreshAndOnce_whenFirstAcquire_accepts() {
		long nowMs = 1_710_000_000_000L;
		String tsSeconds = String.valueOf(nowMs / 1000L);
		when(valueOperations.setIfAbsent(anyString(), eq("1"), any(Duration.class))).thenReturn(true);

		assertThat(guard.assertFreshAndOnce("nonce-1", tsSeconds, "sig", 300, 600, () -> nowMs)).isTrue();

		ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
		verify(valueOperations).setIfAbsent(keyCaptor.capture(), eq("1"), eq(Duration.ofSeconds(600)));
		assertThat(keyCaptor.getValue()).startsWith("wechat:op-msg:replay:");
	}

	@Test
	void assertFreshAndOnce_whenRedisAlreadySeen_rejects() {
		long nowMs = 1_710_000_000_000L;
		String tsSeconds = String.valueOf(nowMs / 1000L);
		when(valueOperations.setIfAbsent(anyString(), eq("1"), any(Duration.class))).thenReturn(false);

		assertThat(guard.assertFreshAndOnce("nonce-1", tsSeconds, "sig", 300, 600, () -> nowMs))
				.isFalse();
	}

	@Test
	void assertFreshAndOnce_whenNonceMissing_rejects() {
		assertThat(guard.assertFreshAndOnce("", "1710000000", "sig", 300, 600, System::currentTimeMillis))
				.isFalse();
		assertThat(guard.assertFreshAndOnce(null, "1710000000", "sig", 300, 600, System::currentTimeMillis))
				.isFalse();
	}
}
