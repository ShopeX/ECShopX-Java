package cn.shopex.ecshopx.wechat.api.open;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.core.env.Environment;

class WechatOpenPlatformMessageCallbackTokenStartupValidatorTest {

	@Test
	void run_whenProdAndTokenEmpty_throws() {
		Environment env = mock(Environment.class);
		when(env.getActiveProfiles()).thenReturn(new String[] {"prod"});
		WechatOpenPlatformMessageCallbackTokenStartupValidator validator =
				new WechatOpenPlatformMessageCallbackTokenStartupValidator(env, "");

		assertThrows(
				IllegalStateException.class, () -> validator.run(new DefaultApplicationArguments()));
	}

	@Test
	void run_whenProdAndTokenPresent_ok() {
		Environment env = mock(Environment.class);
		when(env.getActiveProfiles()).thenReturn(new String[] {"production"});
		WechatOpenPlatformMessageCallbackTokenStartupValidator validator =
				new WechatOpenPlatformMessageCallbackTokenStartupValidator(env, "tok");

		assertDoesNotThrow(() -> validator.run(new DefaultApplicationArguments()));
	}

	@Test
	void run_whenNonProdAndTokenEmpty_ok() {
		Environment env = mock(Environment.class);
		when(env.getActiveProfiles()).thenReturn(new String[] {"local"});
		WechatOpenPlatformMessageCallbackTokenStartupValidator validator =
				new WechatOpenPlatformMessageCallbackTokenStartupValidator(env, "");

		assertDoesNotThrow(() -> validator.run(new DefaultApplicationArguments()));
	}
}
