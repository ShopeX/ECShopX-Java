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

package cn.shopex.ecshopx.common.port.order;

/**
 * 预售订单关闭时回补预售库存（ECX-10797 下单单扣口径：预售额度只在预售库存池扣减，
 * 普通库存未参与，故释放也必须只碰预售库存）。
 */
public interface OrderPresaleStockReleasePort {

	/** 回补指定 SKU 的预售库存，qty 为正数。 */
	void release(long itemId, int qty);
}
