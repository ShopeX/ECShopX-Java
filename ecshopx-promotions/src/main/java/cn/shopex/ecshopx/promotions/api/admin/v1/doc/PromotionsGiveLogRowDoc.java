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
 * 仅 OpenAPI 文档；发券日志行（CouponGiveLogListService.toRow:63-73，恒 7 键）。类型证据 CouponGiveLog 域。
 */
@Schema(name = "PromotionsGiveLogRow")
public class PromotionsGiveLogRowDoc {

	@Schema(description = "发券批次 ID（give_log_id）", example = "1")
	public Long give_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（0=平台）", example = "0")
	public Long distributor_id;

	@Schema(description = "发放人（后台发放：staff → 员工-用户名-手机号；其他 → 用户名；自动化渠道另有值）", example = "admin")
	public String sender;

	@Schema(description = "发放数量", example = "10")
	public Long number;

	@Schema(description = "失败数量", example = "0")
	public Long error;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

}
