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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；活动详情 orders 元素（最新 20 条关联单；首行商品名/数量；会员名 username 兜底 name）。
 */
@Schema(name = "CommunityActivityDetailOrderRow")
public class CommunityActivityDetailOrderRowDoc {

	@Schema(description = "活动交易号", example = "AT202601010001")
	public String activity_trade_no;

	@Schema(description = "订单 id", example = "202601010001")
	public Long order_id;

	@Schema(description = "会员名（username 兜底 name；无 → 空串）", example = "用户A")
	public String username;

	@Schema(description = "头像（无 → 空串）", example = "")
	public String avatar;

	@Schema(description = "关联创建时间秒（可 null）", nullable = true, example = "1767225600")
	public Integer created;

	@Schema(description = "首行商品名（无 → 空串）", example = "示例商品")
	public String item_name;

	@Schema(description = "首行数量（无 → 0）", example = "1")
	public Integer num;

	@Schema(description = "相对时间（≤24h n小时前；>24h n天前；created≤0 → 0小时前）", example = "1小时前")
	public String save_time;
}
