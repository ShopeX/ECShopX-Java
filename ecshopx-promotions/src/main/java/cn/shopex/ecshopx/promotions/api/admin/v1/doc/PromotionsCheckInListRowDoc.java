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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；签到记录行（CheckInAdminListService.getCheckInList:152-159 + user_name 合并，6 键基础 + 条件 user_name）。
 * 类型证据 CheckInLog 域。user_name：会员 username 非空白 → 原值，否则「匿名用户」（本地化）；
 * **仅在 user_id 非 null 且会员摘要查有时写入**（匿名/查无行不含该键）。
 */
@Schema(name = "PromotionsCheckInListRow")
public class PromotionsCheckInListRowDoc {

	@Schema(description = "签到记录 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员用户 ID（可 null=匿名签到）", example = "2")
	public Long user_id;

	@Schema(description = "签到日期（**yyyyMMdd 整数**，如 20261204）", example = "20261204")
	public Integer create_time;

	@Schema(description = "签到标记（可 null）", example = "null")
	public String tag;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "【条件键：user_id 非 null 且会员查有】会员用户名（空白 → 匿名用户）", example = "user2")
	public String user_name;

}
