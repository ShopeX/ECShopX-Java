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

package cn.shopex.ecshopx.orders.service.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Constructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class CheckoutSpringConstructorWiringTest {

	@Test
	void paymentServiceDeclaresSingleAutowiredConstructor() {
		assertSingleAutowiredConstructor(OrdersPaymentDoPaymentService.class);
	}

	@Test
	void callbackServiceDeclaresSingleAutowiredConstructor() {
		assertSingleAutowiredConstructor(OrdersTradePaymentCallbackService.class);
	}

	private static void assertSingleAutowiredConstructor(Class<?> type) {
		Constructor<?>[] constructors = type.getConstructors();
		if (constructors.length <= 1) {
			return;
		}
		long autowired = 0;
		for (Constructor<?> constructor : constructors) {
			if (constructor.isAnnotationPresent(Autowired.class)) {
				autowired++;
			}
		}
		assertEquals(
				1,
				autowired,
				type.getSimpleName()
						+ " has "
						+ constructors.length
						+ " constructors; Spring needs exactly one @Autowired constructor");
	}
}
