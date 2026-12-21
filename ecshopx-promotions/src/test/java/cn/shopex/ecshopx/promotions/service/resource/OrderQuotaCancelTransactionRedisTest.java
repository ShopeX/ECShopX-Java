package cn.shopex.ecshopx.promotions.service.resource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.promotions.mapper.LimitPersonPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitPromotionsMapper;
import cn.shopex.ecshopx.promotions.service.LimitPersonBuyService;
import cn.shopex.ecshopx.promotions.service.SeckillUserBuysStoreService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

@SpringJUnitConfig(OrderQuotaCancelTransactionRedisTest.TxConfig.class)
class OrderQuotaCancelTransactionRedisTest {

	@Autowired private OrderQuotaResourcePort port;
	@Autowired private StringRedisTemplate companysRedisTemplate;
	@Autowired private PlatformTransactionManager transactionManager;

	@BeforeEach
	void stubRedisRelease() {
		reset(companysRedisTemplate);
		when(companysRedisTemplate.execute(
						any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any()))
				.thenReturn(1L);
	}

	@Test
	void laterCancelTransactionFailureDoesNotReleaseRedisSeckillQuota() {
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

		assertThrows(
				RuntimeException.class,
				() ->
						tx.executeWithoutResult(
								status -> {
									port.releaseQuota(1L, 9L, 100L, List.of(seckillQuota()));
									throw new RuntimeException("invoice cancel failed");
								}));

		verify(companysRedisTemplate, never())
				.execute(any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any());
	}

	@Test
	void committedCancelTransactionReleasesRedisSeckillQuotaAfterCommit() {
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

		tx.executeWithoutResult(status -> port.releaseQuota(1L, 9L, 100L, List.of(seckillQuota())));

		verify(companysRedisTemplate)
				.execute(any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any());
	}

	private static OrderResourceLine seckillQuota() {
		return new OrderResourceLine(
				2L, 16L, 1, "SECKILL_QUOTA", 0L, 501L, 500, "logistics", "seckill", false, false);
	}

	@Configuration
	@EnableTransactionManagement
	static class TxConfig {

		@Bean
		PlatformTransactionManager transactionManager() {
			return new AbstractPlatformTransactionManager() {
				private final ThreadLocal<Object> current = new ThreadLocal<>();

				@Override
				protected Object doGetTransaction() {
					TxObject txObject = new TxObject();
					txObject.state = current.get();
					return txObject;
				}

				@Override
				protected boolean isExistingTransaction(Object transaction) {
					return ((TxObject) transaction).state != null;
				}

				@Override
				protected void doBegin(Object transaction, TransactionDefinition definition) {
					Object state = new Object();
					((TxObject) transaction).state = state;
					current.set(state);
				}

				@Override
				protected void doCommit(DefaultTransactionStatus status) {
					current.remove();
				}

				@Override
				protected void doRollback(DefaultTransactionStatus status) {
					current.remove();
				}
			};
		}

		private static final class TxObject {
			Object state;
		}

		@Bean
		StringRedisTemplate companysRedisTemplate() {
			return mock(StringRedisTemplate.class);
		}

		@Bean
		OrderQuotaResourcePort orderQuotaResourcePort(StringRedisTemplate companysRedisTemplate) {
			LimitPersonBuyService limitPersonBuyService =
					new LimitPersonBuyService(
							mock(LimitPersonPromotionsMapper.class), mock(LimitPromotionsMapper.class));
			return new OrderQuotaResourcePortImpl(
					limitPersonBuyService, new SeckillUserBuysStoreService(companysRedisTemplate));
		}
	}
}
