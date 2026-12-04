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


package cn.shopex.ecshopx.shuyun.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；等级手动同步 data（**双形态均 HTTP 200 且外层 code=200**）：
 * 成功恒 2 键 {ok:true, synced_count}；行级校验失败恒 4 键 {ok:false, error_code, message, failures}。
 * 上游：数云网关 shuyun.loyalty.card.grade.query（shopId=自营虚拟店铺ID+后缀（默认 -off）、platCode=OFFLINE）；
 * 行映射 gradeId→grade_id（字符串）/name→grade_name（trim）/id→grade_level，三者须>0/非空；
 * 全部合法才调会员卡等级批量保存（按 external_id UPSERT 非默认等级，按 grade_level 排序）。
 */
@Schema(name = "ShuyunLoyaltyGradeSyncReport")
public class ShuyunLoyaltyGradeSyncReportDoc {

	@Schema(description = "同步是否成功（校验失败 false 仍 HTTP 200/code=200）", example = "true")
	public Boolean ok;

	@Schema(description = "成功同步等级数（**条件键：仅 ok=true**）", example = "3")
	public Integer synced_count;

	@Schema(description = "错误码（**条件键：仅 ok=false**，固定 LOYALTY_GRADE_SYNC_VALIDATION_FAILED）",
			example = "LOYALTY_GRADE_SYNC_VALIDATION_FAILED")
	public String error_code;

	@Schema(description = "失败说明（条件键：仅 ok=false，固定英文句 Loyalty grade sync failed with row-level validation errors.）",
			example = "Loyalty grade sync failed with row-level validation errors.")
	public String message;

	@Schema(description = "行级失败明细（条件键：仅 ok=false）")
	public java.util.List<ShuyunLoyaltyGradeSyncFailureRowDoc> failures;
}
