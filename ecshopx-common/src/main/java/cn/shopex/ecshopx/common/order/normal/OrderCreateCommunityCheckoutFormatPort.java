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

package cn.shopex.ecshopx.common.order.normal;

public interface OrderCreateCommunityCheckoutFormatPort {

	/**
	 * 社区团购结算/创单：用 {@code community_activity_item} 快照回填订单行名称、图、价并重算金额。
	 *
	 * @param isCheck true 时校验失败抛错；false 时结算预览可软提示
	 */
	void applyCommunityCheckoutFormat(NormalOrderCreateParams p, boolean isCheck);
}