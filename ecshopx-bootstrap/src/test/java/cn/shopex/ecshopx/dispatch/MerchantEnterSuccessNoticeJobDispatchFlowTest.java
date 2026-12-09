package cn.shopex.ecshopx.dispatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.common.dispatch.InMemoryMerchantPasswordNoticeCredentialStore;
import cn.shopex.ecshopx.common.dispatch.MerchantDispatchJobNames;
import cn.shopex.ecshopx.common.dispatch.MerchantPasswordNoticeCredentialStore;
import cn.shopex.ecshopx.companys.service.operator.sms.CompanySceneSmsSendPort;
import cn.shopex.ecshopx.config.MerchantEnterSuccessNoticeDispatchPublisherImpl;
import cn.shopex.ecshopx.promotions.dispatch.MerchantEnterSuccessNoticeJobHandler;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MerchantEnterSuccessNoticeJobDispatchFlowTest {

	@Test
	void publisher_putsTokenNotPassword_andHandlerRedeemsForSms() {
		CompanySceneSmsSendPort sms = mock(CompanySceneSmsSendPort.class);
		MerchantPasswordNoticeCredentialStore store =
				new InMemoryMerchantPasswordNoticeCredentialStore(Duration.ofMinutes(10));
		MerchantEnterSuccessNoticeJobHandler handler = new MerchantEnterSuccessNoticeJobHandler(sms, store);

		InMemoryDispatchRegistry registry = new InMemoryDispatchRegistry();
		registry.registerJob(MerchantDispatchJobNames.MERCHANT_ENTER_SUCCESS_NOTICE, handler);

		List<DispatchMessage> captured = new ArrayList<>();
		DispatchCore core = DispatchCore.asyncReady(
				registry, new SyncDispatchDriver(registry), Map.of(DispatchDriverType.REDIS, captured::add));
		DispatchFacade facade = new DispatchFacade(core, new DispatchFanOutPlanner(registry));
		new MerchantEnterSuccessNoticeDispatchPublisherImpl(facade, store)
				.publish(1L, "13800138000", "SecretPass1!");

		assertEquals(1, captured.size());
		DispatchMessage msg = captured.get(0);
		assertEquals("sms", msg.queue());
		assertEquals(MerchantDispatchJobNames.MERCHANT_ENTER_SUCCESS_NOTICE, msg.messageName());
		assertEquals(1L, msg.payload().get("company_id"));
		assertEquals("13800138000", msg.payload().get("mobile"));
		assertNull(msg.payload().get("password"));
		assertFalse(String.valueOf(msg.payload().get("token")).isBlank());

		DispatchConsumerRuntime runtime = new DispatchConsumerRuntime(
				registry,
				new DispatchRetryDecider(),
				mock(FailedJobRecorder.class),
				mock(DispatchStructuredLogger.class),
				new InMemoryDispatchConsumerStateRecorder());
		runtime.consume(msg, 1);

		verify(sms)
				.sendSceneTemplatedSms(
						eq(1L),
						eq("13800138000"),
						eq("merchant_enter_success_notice"),
						argThat(
								m ->
										m != null
												&& "SecretPass1!".equals(m.get("password"))
												&& "13800138000".equals(m.get("phone"))));
	}

	@Test
	void handler_logsSmsFailureWithoutRethrowing_soConsumeAcks() {
		CompanySceneSmsSendPort sms = mock(CompanySceneSmsSendPort.class);
		doThrow(new RuntimeException("gateway down"))
				.when(sms)
				.sendSceneTemplatedSms(anyLong(), anyString(), anyString(), any());
		MerchantPasswordNoticeCredentialStore store =
				new InMemoryMerchantPasswordNoticeCredentialStore(Duration.ofMinutes(10));
		String token = store.store("654321Ab!xyz");
		MerchantEnterSuccessNoticeJobHandler handler = new MerchantEnterSuccessNoticeJobHandler(sms, store);

		InMemoryDispatchRegistry registry = new InMemoryDispatchRegistry();
		registry.registerJob(MerchantDispatchJobNames.MERCHANT_ENTER_SUCCESS_NOTICE, handler);

		DispatchMessage msg =
				new DispatchMessage(
						DispatchMessageType.JOB,
						DispatchMode.ASYNC,
						DispatchDriverType.REDIS,
						MerchantDispatchJobNames.MERCHANT_ENTER_SUCCESS_NOTICE,
						Map.of("company_id", 9L, "mobile", "13900000000", "token", token),
						"sms",
						null,
						RetryPolicy.platformDefault(),
						Instant.now(),
						"trace-test",
						null);

		DispatchConsumerRuntime runtime = new DispatchConsumerRuntime(
				registry,
				new DispatchRetryDecider(),
				mock(FailedJobRecorder.class),
				mock(DispatchStructuredLogger.class),
				new InMemoryDispatchConsumerStateRecorder());
		runtime.consume(msg, 1);

		verify(sms).sendSceneTemplatedSms(anyLong(), anyString(), anyString(), any());
	}

	@Test
	void handler_skipsSmsWhenCredentialMissing() {
		CompanySceneSmsSendPort sms = mock(CompanySceneSmsSendPort.class);
		MerchantPasswordNoticeCredentialStore store =
				new InMemoryMerchantPasswordNoticeCredentialStore(Duration.ofMinutes(10));
		MerchantEnterSuccessNoticeJobHandler handler = new MerchantEnterSuccessNoticeJobHandler(sms, store);

		handler.handle(Map.of("company_id", 1L, "mobile", "13800138000", "token", "missing"));

		verify(sms, never()).sendSceneTemplatedSms(anyLong(), anyString(), anyString(), any());
	}
}
