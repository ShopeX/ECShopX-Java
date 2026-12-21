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

package cn.shopex.ecshopx.orders.cron;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScheduleOrderStockFreezeReconcileHandlerTest {

	@Mock
	private OrderStockFreezeReconcileService reconcileService;

	@InjectMocks
	private ScheduleOrderStockFreezeReconcileHandler handler;

	@Test
	void reconcileReportsWhenFrozenDoesNotMatchOpenOrders() {
		when(reconcileService.reconcile(1L)).thenReturn(List.of("item=16 expectedFrozen=3 actualFrozen=1"));
		assertEquals(List.of("item=16 expectedFrozen=3 actualFrozen=1"), handler.reconcile(1L));
	}
}