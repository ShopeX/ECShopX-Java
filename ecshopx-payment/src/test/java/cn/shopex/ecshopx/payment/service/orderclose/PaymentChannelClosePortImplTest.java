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

package cn.shopex.ecshopx.payment.service.orderclose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentChannelClosePortImplTest {

	@Mock private WxpayChannelCloseClient wxpayClient;
	@Mock private AlipayChannelCloseClient alipayClient;
	@Mock private AdapayChannelCloseClient adapayClient;
	@Mock private BspayChannelCloseClient bspayClient;
	@InjectMocks private PaymentChannelClosePortImpl port;

	@Test
	void localPayTypeVoidsWithoutChannelClose() {
		assertEquals(CloseOutcome.CLOSED, port.closeUnpaidTrade(1L, "deposit", "T1"));
		assertEquals(CloseOutcome.CLOSED, port.closeUnpaidTrade(1L, "point", "T2"));
	}

	@Test
	void wechatAlreadyPaidReturnsAlreadyPaid() {
		when(wxpayClient.closeOrQuery(1L, "T3")).thenReturn(CloseOutcome.ALREADY_PAID);
		assertEquals(CloseOutcome.ALREADY_PAID, port.closeUnpaidTrade(1L, "wxpayjs", "T3"));
	}

	@Test
	void adapayUnpaidCloseReturnsClosed() {
		when(adapayClient.closeOrQuery(1L, "T4")).thenReturn(CloseOutcome.CLOSED);
		assertEquals(CloseOutcome.CLOSED, port.closeUnpaidTrade(1L, "adapay", "T4"));
	}

	@Test
	void adapayAlreadyPaidReturnsAlreadyPaid() {
		when(adapayClient.closeOrQuery(1L, "T5")).thenReturn(CloseOutcome.ALREADY_PAID);
		assertEquals(CloseOutcome.ALREADY_PAID, port.closeUnpaidTrade(1L, "adapay", "T5"));
	}

	@Test
	void bspayDelegatesToClient() {
		when(bspayClient.closeOrQuery(1L, "T6")).thenReturn(CloseOutcome.STILL_UNPAID);
		assertEquals(CloseOutcome.STILL_UNPAID, port.closeUnpaidTrade(1L, "bspay", "T6"));
	}

	@Test
	void hfpayStaysFailClosedWithoutCloseApi() {
		assertEquals(CloseOutcome.STILL_UNPAID, port.closeUnpaidTrade(1L, "hfpay", "T7"));
	}
}