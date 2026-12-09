package cn.shopex.ecshopx.orders.service.companyreldada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.DadaMerchantRegisterBody;
import cn.shopex.ecshopx.common.port.DadaMerchantRegisterPort;
import cn.shopex.ecshopx.orders.domain.CompanyRelDada;
import cn.shopex.ecshopx.orders.mapper.CompanyRelDadaMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class CompanyRelDadaAdminCreateServiceRegisterOutsideTxTest {

	@AfterEach
	void clearTxSync() {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.clear();
		}
	}

	@Test
	void create_whenNeedRegister_callsRegisterOutsideTransaction_afterConfigInsert() {
		CompanyRelDadaMapper mapper = mock(CompanyRelDadaMapper.class);
		when(mapper.selectOne(any(Wrapper.class))).thenReturn(null);
		AtomicReference<String> sourceIdAtInsert = new AtomicReference<>("unset");
		doAnswer(
						inv -> {
							CompanyRelDada e = inv.getArgument(0);
							sourceIdAtInsert.set(e.getSourceId());
							e.setId(101L);
							return 1;
						})
				.when(mapper)
				.insert(any(CompanyRelDada.class));
		when(mapper.updateById(any(CompanyRelDada.class))).thenReturn(1);

		DadaMerchantRegisterPort port = mock(DadaMerchantRegisterPort.class);
		when(port.registerMerchant(anyLong(), any(), any(DadaMerchantRegisterBody.class)))
				.thenAnswer(
						inv -> {
							assertFalse(
									TransactionSynchronizationManager.isSynchronizationActive(),
									"registerMerchant must not run inside an active transaction");
							return "dada-sid-9";
						});

		CompanyRelDadaAdminCreateService svc =
				new CompanyRelDadaAdminCreateService(
						mapper, new CompanyRelDadaCreateParamValidator(), port, syncFiringTxManager());

		Map<String, Object> result = svc.createCompanyRelDada(88L, openRegisterParams());

		assertEquals("dada-sid-9", result.get("source_id"));
		InOrder order = inOrder(mapper, port);
		order.verify(mapper).insert(any(CompanyRelDada.class));
		order.verify(port).registerMerchant(eq(88L), eq(""), any(DadaMerchantRegisterBody.class));
		order.verify(mapper).updateById(any(CompanyRelDada.class));
		assertEquals(null, sourceIdAtInsert.get());
	}

	@Test
	void create_whenRegisterThrows_doesNotPersistSourceId_andPropagates() {
		CompanyRelDadaMapper mapper = mock(CompanyRelDadaMapper.class);
		when(mapper.selectOne(any(Wrapper.class))).thenReturn(null);
		doAnswer(
						inv -> {
							CompanyRelDada e = inv.getArgument(0);
							e.setId(202L);
							return 1;
						})
				.when(mapper)
				.insert(any(CompanyRelDada.class));

		DadaMerchantRegisterPort port = mock(DadaMerchantRegisterPort.class);
		when(port.registerMerchant(anyLong(), any(), any(DadaMerchantRegisterBody.class)))
				.thenThrow(new ResourceException("达达商户注册失败"));

		CompanyRelDadaAdminCreateService svc =
				new CompanyRelDadaAdminCreateService(
						mapper, new CompanyRelDadaCreateParamValidator(), port, syncFiringTxManager());

		assertThrows(ResourceException.class, () -> svc.createCompanyRelDada(88L, openRegisterParams()));
		verify(mapper, times(1)).insert(any(CompanyRelDada.class));
		verify(mapper, never()).updateById(any(CompanyRelDada.class));
	}

	@Test
	void create_whenSourceIdAlreadyPresent_skipsRegister() {
		CompanyRelDada existing = new CompanyRelDada();
		existing.setId(303L);
		existing.setCompanyId(88L);
		existing.setSourceId("already-1");
		existing.setMobile("13800000001");
		existing.setEmail("a@example.com");

		CompanyRelDadaMapper mapper = mock(CompanyRelDadaMapper.class);
		when(mapper.selectOne(any(Wrapper.class))).thenReturn(existing);
		when(mapper.updateById(any(CompanyRelDada.class))).thenReturn(1);

		DadaMerchantRegisterPort port = mock(DadaMerchantRegisterPort.class);

		CompanyRelDadaAdminCreateService svc =
				new CompanyRelDadaAdminCreateService(
						mapper, new CompanyRelDadaCreateParamValidator(), port, syncFiringTxManager());

		Map<String, Object> params = openRegisterParams();
		params.put("mobile", "13800000001");
		params.put("email", "a@example.com");
		Map<String, Object> result = svc.createCompanyRelDada(88L, params);

		assertEquals("already-1", result.get("source_id"));
		verify(port, never()).registerMerchant(anyLong(), any(), any(DadaMerchantRegisterBody.class));
		verify(mapper, times(1)).updateById(any(CompanyRelDada.class));
		verify(mapper, never()).insert(any(CompanyRelDada.class));
	}

	private static Map<String, Object> openRegisterParams() {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("status", false);
		m.put("is_open", true);
		m.put("mobile", "13800000000");
		m.put("city_name", "上海市");
		m.put("enterprise_name", "示例企业");
		m.put("enterprise_address", "示例路 1 号");
		m.put("contact_name", "张三");
		m.put("contact_phone", "13900000000");
		m.put("email", "shop@example.com");
		m.put("freight_type", false);
		return m;
	}

	private static PlatformTransactionManager syncFiringTxManager() {
		PlatformTransactionManager txMgr = mock(PlatformTransactionManager.class);
		AtomicReference<Boolean> active = new AtomicReference<>(false);
		when(txMgr.getTransaction(any()))
				.thenAnswer(
						inv -> {
							if (!TransactionSynchronizationManager.isSynchronizationActive()) {
								TransactionSynchronizationManager.initSynchronization();
							}
							active.set(true);
							return new SimpleTransactionStatus(true);
						});
		doAnswer(
						inv -> {
							if (TransactionSynchronizationManager.isSynchronizationActive()) {
								TransactionSynchronizationManager.clear();
							}
							active.set(false);
							return null;
						})
				.when(txMgr)
				.commit(any(TransactionStatus.class));
		doAnswer(
						inv -> {
							if (TransactionSynchronizationManager.isSynchronizationActive()) {
								TransactionSynchronizationManager.clear();
							}
							active.set(false);
							return null;
						})
				.when(txMgr)
				.rollback(any(TransactionStatus.class));
		return txMgr;
	}
}
