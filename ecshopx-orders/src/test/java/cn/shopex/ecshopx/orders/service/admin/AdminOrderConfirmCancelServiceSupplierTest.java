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

package cn.shopex.ecshopx.orders.service.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.domain.AftersalesRefund;
import cn.shopex.ecshopx.aftersales.service.AftersalesRefundService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;

@ExtendWith(MockitoExtension.class)
class AdminOrderConfirmCancelServiceSupplierTest {

	@Mock
	ApplicationContext applicationContext;

	@Mock
	AftersalesRefundService aftersalesRefundService;

	@Mock
	AdminOrderPassRefundService adminOrderPassRefundService;

	AdminOrderConfirmCancelService service;

	@BeforeEach
	void setUp() {
		service =
				new AdminOrderConfirmCancelService(
						applicationContext, aftersalesRefundService, adminOrderPassRefundService);
	}

	@Test
	void supplierSession_confirmCancel_normalOrder_scopedBySupplierId() {
		AftersalesRefund refund = new AftersalesRefund();
		refund.setRefundBn(101L);
		refund.setRefundStatus("READY");
		when(aftersalesRefundService.listReadyCancelRefundsAsc(1L, 200L, 9L)).thenReturn(List.of(refund));
		when(adminOrderPassRefundService.passRefund(anyMap(), eq(refund), anyMap()))
				.thenReturn(Map.of("ok", true));

		Map<String, Object> params = new LinkedHashMap<>();
		params.put("check_cancel", "1");
		params.put("order_type", "normal");

		Map<String, Object> out = service.confirmOrderCancel(1L, "supplier", 9L, "200", params);

		assertThat(out).containsEntry("ok", true);
		ArgumentCaptor<Map<String, Object>> filterCaptor = ArgumentCaptor.forClass(Map.class);
		verify(adminOrderPassRefundService, times(1))
				.passRefund(filterCaptor.capture(), eq(refund), anyMap());
		assertThat(filterCaptor.getValue()).containsEntry("supplier_id", 9L);
		verify(aftersalesRefundService).listReadyCancelRefundsAsc(1L, 200L, 9L);
	}
}